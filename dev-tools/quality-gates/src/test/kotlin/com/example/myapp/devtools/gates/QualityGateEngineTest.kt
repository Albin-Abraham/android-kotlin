package com.example.myapp.devtools.gates

import org.junit.Assert.assertEquals
import org.junit.Test

class QualityGateEngineTest {

    @Test
    fun evaluateAll_blocks_when_any_gate_fails() {
        val engine = QualityGateEngine()
        val status = engine.evaluateAll(
            listOf(
                QualityGateResult("ArchitectureGate", GateStatus.PASSED, "OK"),
                QualityGateResult("TestGate", GateStatus.FAILED, "1 test failed")
            )
        )
        assertEquals(GateStatus.FAILED, status)
    }

    @Test
    fun evaluateAll_passes_when_all_gates_pass() {
        val engine = QualityGateEngine()
        val status = engine.evaluateAll(
            listOf(
                QualityGateResult("ArchitectureGate", GateStatus.PASSED, "OK"),
                QualityGateResult("BuildGate", GateStatus.PASSED, "OK")
            )
        )
        assertEquals(GateStatus.PASSED, status)
    }
}
