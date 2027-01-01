package io.github.jqssun.airplay.renderer

/** GL-thread timer. A quiet stream must also get another chance to present its last frame. */
internal class DisplayRecovery {
    private var retryAtMs: Long? = null
    private var delayMs = INITIAL_DELAY_MS
    @Volatile var showNotice = false
        private set

    fun failed(nowMs: Long) {
        retryAtMs = nowMs + delayMs
        if (delayMs >= 800L) showNotice = true
        delayMs = (delayMs * 2).coerceAtMost(MAX_DELAY_MS)
    }

    fun remainingMs(nowMs: Long): Long? = retryAtMs?.let { (it - nowMs).coerceAtLeast(0L) }

    fun reset() {
        retryAtMs = null
        delayMs = INITIAL_DELAY_MS
        showNotice = false
    }

    private companion object {
        const val INITIAL_DELAY_MS = 100L
        const val MAX_DELAY_MS = 3_200L
    }
}
