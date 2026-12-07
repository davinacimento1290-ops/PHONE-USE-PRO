package com.phoneuse.service

import org.junit.Assert.assertEquals
import org.junit.Test

class WindowRefreshThrottleTest {
    @Test fun firstRefreshIsImmediate() {
        val throttle = WindowRefreshThrottle(180L)
        assertEquals(0L, throttle.delayUntilAllowed(1_000L))
    }

    @Test fun blocksRefreshUntilMinimumInterval() {
        val throttle = WindowRefreshThrottle(180L)
        throttle.markRefreshed(1_000L)
        assertEquals(180L, throttle.delayUntilAllowed(1_000L))
        assertEquals(1L, throttle.delayUntilAllowed(1_179L))
        assertEquals(0L, throttle.delayUntilAllowed(1_180L))
        assertEquals(0L, throttle.delayUntilAllowed(1_250L))
    }

    @Test fun resetAllowsImmediateRefresh() {
        val throttle = WindowRefreshThrottle(180L)
        throttle.markRefreshed(1_000L)
        throttle.reset()
        assertEquals(0L, throttle.delayUntilAllowed(1_001L))
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsNegativeInterval() {
        WindowRefreshThrottle(-1L)
    }
}
