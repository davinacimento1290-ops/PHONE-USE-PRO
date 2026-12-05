package com.phoneuse.service

/**
 * Rate-limits expensive accessibility-window snapshots while allowing every AccessibilityEvent
 * to continue through the service's normal event pipeline.
 */
internal class WindowRefreshThrottle(private val minimumIntervalMs: Long) {
    init {
        require(minimumIntervalMs >= 0L) { "minimumIntervalMs must not be negative" }
    }

    private var lastRefreshAt: Long? = null

    /** Milliseconds until another refresh is allowed; zero means it can run now. */
    fun delayUntilAllowed(nowMs: Long): Long {
        val previous = lastRefreshAt ?: return 0L
        return (minimumIntervalMs - (nowMs - previous)).coerceAtLeast(0L)
    }

    fun markRefreshed(nowMs: Long) {
        lastRefreshAt = nowMs
    }

    fun reset() {
        lastRefreshAt = null
    }
}
