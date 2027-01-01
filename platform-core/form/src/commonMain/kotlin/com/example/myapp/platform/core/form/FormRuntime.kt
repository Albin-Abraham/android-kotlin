package com.example.myapp.platform.core.form

import com.example.myapp.platform.core.runtime.PlatformCoreConstants
import com.example.myapp.platform.foundation.api.PlatformVersion
import com.example.myapp.platform.foundation.contracts.EngineeringDomain
import com.example.myapp.platform.foundation.contracts.PlatformCapability
import com.example.myapp.platform.foundation.lifecycle.BasePlatformLifecycle
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class FieldState(
    val value: Any? = null,
    val error: String? = null,
    val isDirty: Boolean = false,
    val isTouched: Boolean = false,
    val isVisible: Boolean = true
)

data class FormState(
    val schemaId: String = "",
    val fields: Map<String, FieldState> = emptyMap(),
    val isSubmitting: Boolean = false
) {
    val values: Map<String, Any?> get() = fields.mapValues { it.value.value }
    val errors: Map<String, String?> get() = fields.mapValues { it.value.error }
    val isValid: Boolean get() = fields.values.filter { it.isVisible }.all { it.error == null }
}

/**
 * Responsibilities 2–4: Form Runtime, Validation Engine, and Form Orchestration.
 * Pure Kotlin KMP engine with zero UI framework dependencies.
 */
class FormRuntime(
    private val schema: FormSchema
) : BasePlatformLifecycle(), PlatformCapability {
    override val capabilityId: String = PlatformCoreConstants.CAPABILITY_FORM
    override val version: PlatformVersion = PlatformVersion.CURRENT
    override val ownerDomain: EngineeringDomain = EngineeringDomain.PLATFORM_CORE

    private val _state = MutableStateFlow(
        FormState(
            schemaId = schema.schemaId,
            fields = schema.fields.associate { def ->
                def.name to FieldState(isVisible = def.visibleWhen(emptyMap()))
            }
        )
    )
    val state: StateFlow<FormState> = _state.asStateFlow()

    fun updateField(name: String, value: Any?) {
        _state.update { current ->
            val updatedFields = current.fields.toMutableMap()
            val existing = updatedFields[name] ?: FieldState()
            updatedFields[name] = existing.copy(
                value = value,
                error = null,
                isDirty = true,
                isTouched = true
            )
            val allValues = updatedFields.mapValues { it.value.value }
            schema.fields.forEach { def ->
                val stateForField = updatedFields[def.name] ?: FieldState()
                updatedFields[def.name] = stateForField.copy(isVisible = def.visibleWhen(allValues))
            }
            current.copy(fields = updatedFields)
        }
    }

    fun validateAll(): Boolean {
        var allValid = true
        _state.update { current ->
            val allValues = current.values
            val updatedFields = current.fields.toMutableMap()
            for (def in schema.fields) {
                val fieldState = updatedFields[def.name] ?: FieldState()
                if (!def.visibleWhen(allValues)) {
                    updatedFields[def.name] = fieldState.copy(error = null, isVisible = false)
                    continue
                }
                val value = allValues[def.name]
                var firstError: String? = null
                if (def.required) {
                    firstError = FormRules.required().validate(value, allValues)
                }
                if (firstError == null) {
                    for (rule in def.constraints) {
                        firstError = rule.validate(value, allValues)
                        if (firstError != null) break
                    }
                }
                if (firstError != null) allValid = false
                updatedFields[def.name] = fieldState.copy(error = firstError, isVisible = true)
            }
            current.copy(fields = updatedFields)
        }
        return allValid
    }

    suspend fun submit(onValid: suspend (Map<String, Any?>) -> Unit) {
        if (!validateAll()) return
        _state.update { it.copy(isSubmitting = true) }
        try {
            onValid(_state.value.values)
        } finally {
            _state.update { it.copy(isSubmitting = false) }
        }
    }

    fun reset() {
        _state.value = FormState(
            schemaId = schema.schemaId,
            fields = schema.fields.associate { def ->
                def.name to FieldState(isVisible = def.visibleWhen(emptyMap()))
            }
        )
    }
}
