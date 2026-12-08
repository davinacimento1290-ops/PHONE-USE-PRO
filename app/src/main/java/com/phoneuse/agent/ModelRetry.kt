package com.phoneuse.agent

import com.phoneuse.i18n.tr
import com.phoneuse.model.ModelException
import com.phoneuse.model.ModelFailure
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.random.Random

/**
 * Shared retry and request admission policy for the main agent and its delegate helper.
 * Calls are serialized in-process to avoid wasting a limited provider credit pool with overlapping requests.
 */
internal object ModelRetry {
    const val NETWORK_RETRIES = 2
    const val RATE_RETRIES = 4
    const val IN_FLIGHT_RETRIES = 4
    const val BASE_MS = 1000L
    const val MAX_WAIT_MS = 30_000L

    private val requestMutex = Mutex()

    /** Provider says the request cannot fit while other requests are still reserving credits. This is temporary. */
    fun inFlightCreditConflict(e: ModelException): Boolean {
        val m = e.message.orEmpty()
        return listOf(
            "current in-flight requests",
            "in-flight requests settle",
            "in flight requests",
            "available credits given your",
            "requests are still in flight",
        ).any { m.contains(it, ignoreCase = true) }
    }

    fun usageLimit(e: ModelException): Boolean {
        if (inFlightCreditConflict(e)) return false
        if (e.code in USAGE_CODES) return true
        val m = e.message.orEmpty()
        val creditExhausted = listOf("more credits", "insufficient credits", "not enough credits", "no credits available")
            .any { m.contains(it, ignoreCase = true) }
        return creditExhausted || (e.status == 429 &&
            (USAGE_CODES.any { m.contains(it, ignoreCase = true) } || m.contains("usage limit", ignoreCase = true)))
    }

    fun contextOverflow(e: ModelException): Boolean {
        val m = e.message.orEmpty()
        return e.code == "context_length_exceeded" || m.contains("context_length_exceeded", ignoreCase = true) ||
            m.contains("maximum context length", ignoreCase = true) ||
            m.contains("exceeds the context window", ignoreCase = true) ||
            m.contains("prompt tokens limit exceeded", ignoreCase = true) ||
            m.contains("maximum prompt tokens", ignoreCase = true) ||
            m.contains("input token limit", ignoreCase = true)
    }

    /** Whether attempt number [attempt] (0 = first retry) may go after [e]. */
    fun shouldRetry(e: ModelException, attempt: Int): Boolean {
        // This provider error explicitly instructs us to retry after other requests settle, even if it uses HTTP 402.
        if (inFlightCreditConflict(e)) return attempt < IN_FLIGHT_RETRIES
        if (!e.retryable || usageLimit(e) || contextOverflow(e)) return false
        val status = e.status
        return when {
            status == null -> attempt < (if (e.afterOutput) 1 else NETWORK_RETRIES)
            status == 429 || status >= 500 -> attempt < RATE_RETRIES
            else -> false
        }
    }

    /** Exponential backoff with jitter, honoring Retry-After and bounding each wait. */
    fun delayMs(e: ModelException, attempt: Int, random: Random = Random.Default): Long {
        val base = if (inFlightCreditConflict(e)) 2_000L else BASE_MS
        val backoff = base * (1L shl attempt.coerceAtMost(5))
        val jittered = backoff + (backoff * 0.25 * random.nextDouble()).toLong()
        return maxOf(jittered, e.retryAfterMs ?: 0L).coerceAtMost(MAX_WAIT_MS)
    }

    /**
     * All agent model requests pass through one process-wide mutex. The lock is released before backoff, so a
     * failed request never blocks another queued call while it is waiting to retry.
     */
    suspend fun <T> call(onRetry: () -> Unit = {}, random: Random = Random.Default, block: suspend () -> T): T {
        var attempt = 0
        while (true) {
            try {
                return requestMutex.withLock { block() }
            } catch (e: ModelException) {
                if (!shouldRetry(e, attempt)) throw e
                onRetry()
                delay(delayMs(e, attempt, random))
                attempt++
            }
        }
    }

    fun message(e: ModelException): String = when {
        e.code == ModelException.PLAN_USAGE_LIMIT -> e.message.orEmpty()
        inFlightCreditConflict(e) -> tr(
            "The AI provider is temporarily reserving your available credits for other requests. KELTA tried again; wait for the other requests to finish and retry.",
            "O provedor está reservando seus créditos disponíveis para outras solicitações. O KELTA tentou novamente; aguarde as outras solicitações terminarem e tente mais uma vez.",
        )
        usageLimit(e) -> tr(
            "You've reached your model usage limit. Try again after it resets, or switch the model or sign-in in Settings.",
            "모델 사용 한도에 도달했어요. 한도가 초기화된 뒤 다시 시도하거나 설정에서 모델이나 로그인 방식을 바꿔 주세요.",
        )
        e.status == 429 -> tr("The model is busy (rate limited). Please try again in a moment.", "모델 요청이 너무 많아요(속도 제한). 잠시 후 다시 시도해 주세요.")
        contextOverflow(e) -> tr("This conversation got too long for the model. Please start a new chat.", "대화가 너무 길어져 모델이 처리할 수 없어요. 새 대화에서 다시 시도해 주세요.")
        e.failure == ModelFailure.NETWORK -> tr("Couldn't reach the model. Check your internet connection and try again.", "모델에 연결하지 못했어요. 인터넷 연결을 확인하고 다시 시도해 주세요.")
        e.failure == ModelFailure.STREAM_ENDED -> tr("The model's answer was cut off. Please try again.", "모델 응답이 중간에 끊겼어요. 다시 시도해 주세요.")
        e.failure == ModelFailure.STOPPED_EARLY -> {
            val why = e.code?.removePrefix("incomplete:")?.let { " ($it)" }.orEmpty()
            tr("The model stopped before finishing its answer$why. Please try again.", "모델이 답을 끝내기 전에 멈췄어요$why. 다시 시도해 주세요.")
        }
        e.failure == ModelFailure.BAD_RESPONSE -> tr("The model's answer couldn't be read. Please try again.", "모델 응답을 읽지 못했어요. 다시 시도해 주세요.")
        else -> tr("Model call failed: ${e.message}", "모델 호출 실패: ${e.message}")
    }

    private val USAGE_CODES = setOf("usage_limit_reached", "usage_not_included", "insufficient_quota")
}
