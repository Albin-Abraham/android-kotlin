package com.example.myapp.devtools.policy

enum class GovernanceMaturityLevel {
    L1_DOCUMENTED,
    L2_AUTOMATED,
    L3_MANDATORY_GATES,
    L4_CONTINUOUS_COMPLIANCE
}

data class GovernancePolicy(
    val policyId: String,
    val title: String,
    val domain: String,
    val requiredMaturity: GovernanceMaturityLevel
)

data class PolicyEvaluationResult(
    val policyId: String,
    val compliant: Boolean,
    val summary: String,
    val violations: List<String> = emptyList()
)

class PolicyRegistry {
    private val policies = linkedMapOf<String, GovernancePolicy>()

    fun register(policy: GovernancePolicy) {
        policies[policy.policyId] = policy
    }

    fun all(): List<GovernancePolicy> = policies.values.toList()
}

class PolicyEvaluator(private val registry: PolicyRegistry) {
    fun evaluate(checks: Map<String, List<String>>): List<PolicyEvaluationResult> {
        return registry.all().map { policy ->
            val violations = checks[policy.policyId].orEmpty()
            PolicyEvaluationResult(
                policyId = policy.policyId,
                compliant = violations.isEmpty(),
                summary = if (violations.isEmpty()) "Compliant (${policy.requiredMaturity})" else "${violations.size} violation(s)",
                violations = violations
            )
        }
    }
}
