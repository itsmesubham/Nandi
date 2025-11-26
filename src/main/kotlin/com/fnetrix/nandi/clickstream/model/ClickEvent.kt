package com.fnetrix.nandi.clickstream.model

import java.time.Instant
import java.util.UUID

data class ClickEvent(
    val eventId: UUID,
    val userId: String,
    val sessionId: String,
    val pageUrl: String,
    val referrer: String?,
    val metadata: Map<String, String>,
    val occurredAt: Instant
)
