package com.fnetrix.nandi.clickstream

import org.springframework.boot.context.properties.ConfigurationProperties
import java.net.URI
import java.nio.file.Paths

@ConfigurationProperties(prefix = "clickstream")
data class ClickstreamProperties(
    val logRootUri: URI = Paths.get("build/clickstream-logs").toAbsolutePath().toUri(),
    val retentionDays: Long = 14
)
