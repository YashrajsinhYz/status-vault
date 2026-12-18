package com.status.saver.core.common

import org.junit.Assert.assertEquals
import org.junit.Test

class FormatUtilsTest {

    @Test
    fun formatFileSize_formatsUnitsCorrectly() {
        assertEquals("0 B", FormatUtils.formatFileSize(0L))
        assertEquals("512 B", FormatUtils.formatFileSize(512L))
        assertEquals("2 KB", FormatUtils.formatFileSize(2048L))
        assertEquals("1.5 MB", FormatUtils.formatFileSize((1.5 * 1024 * 1024).toLong()))
        assertEquals("2.0 GB", FormatUtils.formatFileSize(2L * 1024 * 1024 * 1024))
    }

    @Test
    fun formatDuration_formatsMinutesAndSeconds() {
        assertEquals("0:00", FormatUtils.formatDuration(0L))
        assertEquals("0:09", FormatUtils.formatDuration(9_000L))
        assertEquals("1:05", FormatUtils.formatDuration(65_000L))
        assertEquals("10:00", FormatUtils.formatDuration(600_000L))
    }

    @Test
    fun formatRelativeTime_formatsRecentTimestamps() {
        val now = 1_700_000_000_000L
        assertEquals("Just now", FormatUtils.formatRelativeTime(now - 20_000L, now))
        assertEquals("5m ago", FormatUtils.formatRelativeTime(now - 5 * 60_000L, now))
        assertEquals("3h ago", FormatUtils.formatRelativeTime(now - 3 * 3_600_000L, now))
        assertEquals("2d ago", FormatUtils.formatRelativeTime(now - 2 * 86_400_000L, now))
    }
}
