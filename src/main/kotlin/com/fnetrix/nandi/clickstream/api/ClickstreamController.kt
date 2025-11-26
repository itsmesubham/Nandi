package com.fnetrix.nandi.clickstream.api

import com.fnetrix.nandi.clickstream.ClickstreamService
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import java.time.Instant

@RestController
@RequestMapping("/clicks")
@Validated
class ClickstreamController(
    private val clickstreamService: ClickstreamService
) {

    @PostMapping
    fun ingest(@Valid @RequestBody request: ClickIngestionRequest): ResponseEntity<ClickIngestionResponse> {
        val occurredAt = request.occurredAt ?: Instant.now()
        val event = clickstreamService.recordEvent(
            userId = request.userId,
            sessionId = request.sessionId,
            pageUrl = request.pageUrl,
            referrer = request.referrer,
            metadata = request.metadata ?: emptyMap(),
            occurredAt = occurredAt
        )
        return ResponseEntity.ok(
            ClickIngestionResponse(
                eventId = event.eventId,
                storedAt = occurredAt
            )
        )
    }

    @GetMapping("/{userId}/recent")
    fun recentClicks(
        @PathVariable userId: String,
        @RequestParam(defaultValue = "50") limit: Int
    ): ResponseEntity<List<ClickEventView>> {
        val events = clickstreamService.fetchRecentEvents(userId, limit)
        return ResponseEntity.ok(events.map { ClickEventView.from(it) })
    }
}
