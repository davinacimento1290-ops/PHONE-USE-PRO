package com.phoneuse.phone

import com.phoneuse.understand.NoticeFact
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.ZonedDateTime

class NotificationToolTest {
    private class Source : NotificationSource {
        override fun accessEnabled() = true
        override suspend fun recent(hours: Int) = listOf(
            StoredNotification("unread", "app.chat", "Chat", "New message", "Hello", 1_800_000_000_000L),
            StoredNotification("read", "app.mail", "Mail", "Old message", "Already opened", 1_799_999_000_000L, removedAt = 1_799_999_500_000L),
        )
        override suspend fun dismiss(keys: List<String>) = Unit
        override suspend fun facts(keys: Collection<String>): Map<String, NoticeFact> = emptyMap()
    }

    @Test fun unreadOnlySummaryExcludesNotificationsAlreadyRemovedFromShade() = runBlocking {
        val tool = NotificationTool(Source()) { ZonedDateTime.parse("2026-12-08T10:00:00Z") }
        val result = tool.recent(24, unreadOnly = true)
        assertTrue(result is MessagingReply.Ok)
        val text = (result as MessagingReply.Ok).text
        assertTrue(text.contains("\"key\":\"unread\""))
        assertFalse(text.contains("\"key\":\"read\""))
    }
}
