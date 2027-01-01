package com.example.myapp.devtools.policy

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PolicyEngineTest {

    @Test
    fun evaluator_reports_violations_and_compliance() {
        val registry = PolicyRegistry().apply {
            register(
                GovernancePolicy(
                    policyId = "ARCH_PURE_COMMON",
                    title = "Zero Android imports in commonMain",
                    domain = "Platform Core",
                    requiredMaturity = GovernanceMaturityLevel.L3_MANDATORY_GATES
                )
            )
            register(
                GovernancePolicy(
                    policyId = "NO_MAGIC_SDK",
                    title = "Centralized SDK versions",
                    domain = "Build Engineering",
                    requiredMaturity = GovernanceMaturityLevel.L2_AUTOMATED
                )
            )
        }

        val results = PolicyEvaluator(registry).evaluate(
            mapOf(
                "ARCH_PURE_COMMON" to emptyList(),
                "NO_MAGIC_SDK" to listOf("app/build.gradle.kts: hardcoded compileSdk")
            )
        )

        assertTrue(results.first { it.policyId == "ARCH_PURE_COMMON" }.compliant)
        assertFalse(results.first { it.policyId == "NO_MAGIC_SDK" }.compliant)
    }
}
