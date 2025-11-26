package com.fnetrix.nandi.clickstream

import com.fnetrix.nandi.clickstream.model.ClickEvent
import com.github.benmanes.caffeine.cache.Caffeine
import org.springframework.stereotype.Service
import java.time.Instant
import java.util.ArrayDeque
import java.util.Deque
import java.util.UUID
import java.util.concurrent.TimeUnit

@Service
class ClickstreamService(
    private val logWriter: ParquetClickLogWriter
) {

    private val recentEventsCache = Caffeine.newBuilder()
        .expireAfterWrite(1, TimeUnit.DAYS)
        .maximumSize(10_000)
        .build<String, Deque<ClickEvent>>()

    fun recordEvent(
        userId: String,
        sessionId: String,
        pageUrl: String,
        referrer: String?,
        metadata: Map<String, String>,
        occurredAt: Instant = Instant.now()
    ): ClickEvent {
        val event = ClickEvent(
            eventId = UUID.randomUUID(),
            userId = userId,
            sessionId = sessionId,
            pageUrl = pageUrl,
            referrer = referrer,
            metadata = metadata,
            occurredAt = occurredAt
        )
        logWriter.append(event)
        cacheEvent(event)
        return event
    }

    fun fetchRecentEvents(userId: String, limit: Int = 50): List<ClickEvent> {
        val cached = recentEventsCache.getIfPresent(userId) ?: return emptyList()
        return cached.takeLast(limit)
    }

    private fun cacheEvent(event: ClickEvent) {
        val deque = recentEventsCache.get(event.userId) { ArrayDeque() }
        synchronized(deque) {
            deque.addLast(event)
            while (deque.size > 200) {
                deque.removeFirst()
            }
        }
    }

    private fun <T> Deque<T>.takeLast(limit: Int): List<T> {
        val result = ArrayList<T>(limit.coerceAtMost(this.size))
        val iterator = this.descendingIterator()
        var count = 0
        while (iterator.hasNext() && count < limit) {
            result.add(iterator.next())
            count++
        }
        return result.reversed()
    }
}
