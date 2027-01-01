package com.example.myapp.devtools.gates

enum class GateStatus {
    PASSED,
    FAILED,
    WARNING,
    SKIPPED
}

data class QualityGateResult(
    val gateName: String,
    val status: GateStatus,
    val message: String,
    val details: List<String> = emptyList()
)

/**
 * Aggregates tool outputs (Detekt, ktlint, Architecture tests, unit tests, security, build)
 * and decides whether a change can proceed.
 */
class QualityGateEngine {
    fun evaluateAll(results: List<QualityGateResult>): GateStatus {
        return when {
            results.any { it.status == GateStatus.FAILED } -> GateStatus.FAILED
            results.any { it.status == GateStatus.WARNING } -> GateStatus.WARNING
            results.isEmpty() || results.all { it.status == GateStatus.SKIPPED } -> GateStatus.SKIPPED
            else -> GateStatus.PASSED
        }
    }
}
