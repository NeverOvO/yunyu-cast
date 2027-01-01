package io.github.jqssun.airplay.renderer

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DisplayRecoveryTest {
    @Test fun windowRetryIsTimedEvenWithoutAnIncomingFrame() {
        val recovery = DisplayRecovery()
        assertNull(recovery.remainingMs(0))
        recovery.failed(1000)
        assertEquals(1L, recovery.remainingMs(1099))
        assertEquals(0L, recovery.remainingMs(1100))
        assertEquals(0L, recovery.remainingMs(1200))
        assertFalse(recovery.showNotice)
        recovery.reset()
        assertNull(recovery.remainingMs(1200))
    }

    @Test fun prolongedFailureBacksOffAndSuccessfulDisplayRestartsAtFirstDelay() {
        val recovery = DisplayRecovery()
        var now = 0L
        for (delay in listOf(100L, 200L, 400L, 800L, 1600L, 3200L, 3200L)) {
            recovery.failed(now)
            assertEquals(delay, recovery.remainingMs(now))
            now += delay
        }
        assertTrue(recovery.showNotice)
        recovery.reset()
        assertFalse(recovery.showNotice)
        recovery.failed(now)
        assertEquals(100L, recovery.remainingMs(now))
    }

    @Test fun failedPlayerCreationIsReportedOnlyOnceAndDoesNotAcknowledgeSuccess() {
        var failures = 0
        assertFalse(runPlayerCommand({ error("builder unavailable") }) { failures++ })
        assertEquals(1, failures)
        assertTrue(runPlayerCommand({ Unit }) { failures++ })
        assertEquals(1, failures)
    }
}
