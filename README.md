# Nandi Clickstream Ingestion

This service ingests clickstream events via REST, writes them to columnar log files for offline Spark processing, and exposes a small cache for ad-hoc fetches.

## How storage works

* **Partitioning**: Each append is written under `date=YYYY-MM-DD/` based on the event's UTC occurrence time. Files are rotated on day changes and named `clicks-<epochMillis>.parquet`.
* **Format**: Parquet is used for the raw logs because it delivers compact columnar storage, strong schema evolution support, and wide ecosystem compatibility (Spark, Presto/Trino, BigQuery external tables, etc.) with minimal operational overhead.
* **Retention**: Older partitions are purged daily based on `clickstream.retention-days`.
* **Object storage**: The writer uses Hadoop's `FileSystem`, so the same code path works for local files and cloud buckets.

## Parquet vs Delta Lake vs Apache Iceberg

* **Parquet (current)**: Best for high-throughput append-only logging with low operational cost. Fits our ingestion use case where batch Spark jobs consume immutable partitions.
* **Delta Lake**: Adds ACID transactions, schema enforcement, and time travel on top of Parquet. Prefer Delta when you need upserts/merges, streaming-to-batch unification, or vacuum/OPTIMIZE semantics. It introduces an extra transaction log and coordination layer to manage.
* **Apache Iceberg**: Also builds on Parquet/ORC/Avro but focuses on table evolution (partition spec changes), hidden partitioning, and snapshot isolation at massive scale. Choose Iceberg when you expect large multi-writer tables, partition redesigns, or engine-agnostic table management.

Given today's requirements (append-only click logs consumed by batch jobs), Parquet is the leanest option. If we later need ACID upserts or multi-writer coordination, we can wrap the same files with a Delta or Iceberg table definition without changing the ingestion API.

## Writing to a bucket

1. Configure the destination using a URI in `application.properties` or environment variables. Examples:
   * Local dev: `clickstream.log-root-uri=file:${user.dir}/build/clickstream-logs`
   * S3 (preferred with the bundled Hadoop S3A client): `clickstream.log-root-uri=s3a://your-bucket/clickstream/`
   * GCS/Azure: use the corresponding Hadoop connector and URI (`gs://`, `abfs://`, etc.).
2. Provide cloud credentials through the standard provider chain (e.g., `AWS_ACCESS_KEY_ID`/`AWS_SECRET_ACCESS_KEY`, instance roles, or profiles for S3).
3. Ensure the Hadoop connector jar for your object store is on the classpath (the build already includes `hadoop-aws` for S3A). Add `fs.s3a.*` properties if you need to tune endpoints or encryption.
4. The service will create date-partitioned folders and Parquet files directly in the bucket via the Hadoop `FileSystem`; Spark can read these partitions natively.

## API quickstart

* **Ingest**: `POST /api/clickstream` with user/session/page metadata.
* **Fetch recent**: `GET /api/clickstream/{userId}?limit=50` (served from an in-memory cache for the last 24 hours).

Default configuration lives in `src/main/resources/application.properties`; override with environment variables or external config files to point at your bucket.
