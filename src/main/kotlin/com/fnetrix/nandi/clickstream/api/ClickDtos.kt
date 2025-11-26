package com.fnetrix.nandi.clickstream.api

import com.fnetrix.nandi.clickstream.model.ClickEvent
import jakarta.validation.constraints.NotBlank
import java.time.Instant
import java.util.UUID

/**
 * Request payload for a click event.
 */
data class ClickIngestionRequest(
    @field:NotBlank
    val userId: String,
    @field:NotBlank
    val sessionId: String,
    @field:NotBlank
    val pageUrl: String,
    val referrer: String?,
    val metadata: Map<String, String>? = emptyMap(),
    val occurredAt: Instant? = null
)

data class ClickIngestionResponse(
    val eventId: UUID,
    val storedAt: Instant
)

data class ClickEventView(
    val eventId: UUID,
    val userId: String,
    val sessionId: String,
    val pageUrl: String,
    val referrer: String?,
    val metadata: Map<String, String>,
    val occurredAt: Instant
) {
    companion object {
        fun from(event: ClickEvent): ClickEventView = ClickEventView(
            eventId = event.eventId,
            userId = event.userId,
            sessionId = event.sessionId,
            pageUrl = event.pageUrl,
            referrer = event.referrer,
            metadata = event.metadata,
            occurredAt = event.occurredAt
        )
    }
}
