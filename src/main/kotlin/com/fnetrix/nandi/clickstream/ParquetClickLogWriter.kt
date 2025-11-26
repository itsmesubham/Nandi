package com.fnetrix.nandi.clickstream

import com.fnetrix.nandi.clickstream.model.ClickEvent
import org.apache.avro.Schema
import org.apache.avro.SchemaBuilder
import org.apache.avro.generic.GenericData
import org.apache.avro.generic.GenericRecord
import org.apache.hadoop.conf.Configuration
import org.apache.hadoop.fs.FileSystem
import org.apache.hadoop.fs.Path
import org.apache.parquet.avro.AvroParquetWriter
import org.apache.parquet.hadoop.ParquetFileWriter
import org.apache.parquet.hadoop.ParquetWriter
import org.apache.parquet.hadoop.metadata.CompressionCodecName
import org.apache.parquet.hadoop.util.HadoopOutputFile
import org.springframework.stereotype.Component
import java.io.Closeable
import java.time.LocalDate
import java.time.ZoneOffset
import java.util.concurrent.locks.ReentrantLock
import jakarta.annotation.PreDestroy
import kotlin.concurrent.withLock

@Component
class ParquetClickLogWriter(
    private val properties: ClickstreamProperties
) : Closeable {

    private val schema: Schema = SchemaBuilder.record("ClickEvent")
        .namespace("com.fnetrix.nandi.clickstream")
        .fields()
        .requiredString("eventId")
        .requiredString("userId")
        .requiredString("sessionId")
        .requiredString("pageUrl")
        .optionalString("referrer")
        .name("metadata").type().map().values().stringType().noDefault()
        .name("occurredAt").type().longType().noDefault()
        .endRecord()

    private val conf: Configuration = Configuration()
    private val rootPath: Path = Path(properties.logRootUri)
    private val fs: FileSystem = FileSystem.get(rootPath.toUri(), conf)
    private val lock = ReentrantLock()

    private var activeDate: LocalDate? = null
    private var writer: ParquetWriter<GenericRecord>? = null

    fun append(event: ClickEvent) {
        lock.withLock {
            val eventDate = LocalDate.ofInstant(event.occurredAt, ZoneOffset.UTC)
            rotateIfNeeded(eventDate)
            writer?.write(toRecord(event))
        }
    }

    private fun rotateIfNeeded(eventDate: LocalDate) {
        if (activeDate == eventDate && writer != null) return

        writer?.close()
        activeDate = eventDate

        ensureDirectory(rootPath)

        val dayDirectory = Path(rootPath, "date=$eventDate")
        ensureDirectory(dayDirectory)
        purgeExpiredDirectories(eventDate)

        val hadoopPath = Path(dayDirectory, "clicks-${System.currentTimeMillis()}.parquet")
        val outputFile = HadoopOutputFile.fromPath(hadoopPath, conf)
        val writeMode = ParquetFileWriter.Mode.CREATE

        writer = AvroParquetWriter.builder<GenericRecord>(outputFile)
            .withSchema(schema)
            .withConf(conf)
            .withCompressionCodec(CompressionCodecName.SNAPPY)
            .withWriteMode(writeMode)
            .build()
    }

    private fun purgeExpiredDirectories(currentDate: LocalDate) {
        if (!fs.exists(rootPath)) return
        val cutoff = currentDate.minusDays(properties.retentionDays)
        fs.listStatus(rootPath)
            .filter { it.isDirectory }
            .filter { status ->
                val name = status.path.name
                name.startsWith("date=") && parseDateFolder(name)?.isBefore(cutoff) == true
            }
            .forEach { obsolete -> fs.delete(obsolete.path, true) }
    }

    private fun parseDateFolder(name: String): LocalDate? = runCatching {
        LocalDate.parse(name.removePrefix("date="))
    }.getOrNull()

    private fun ensureDirectory(path: Path) {
        if (!fs.exists(path)) {
            fs.mkdirs(path)
        }
    }

    private fun toRecord(event: ClickEvent): GenericRecord {
        val record = GenericData.Record(schema)
        record.put("eventId", event.eventId.toString())
        record.put("userId", event.userId)
        record.put("sessionId", event.sessionId)
        record.put("pageUrl", event.pageUrl)
        record.put("referrer", event.referrer)
        record.put("metadata", event.metadata)
        record.put("occurredAt", event.occurredAt.toEpochMilli())
        return record
    }

    override fun close() {
        lock.withLock {
            writer?.close()
            writer = null
        }
    }

    @PreDestroy
    fun destroy() {
        close()
    }
}
