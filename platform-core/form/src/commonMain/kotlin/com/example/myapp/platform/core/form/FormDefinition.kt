package com.example.myapp.platform.core.form

/**
 * Semantic data type of a form field, decoupled from visual components.
 */
enum class FieldType {
    TEXT,
    INTEGER,
    DECIMAL,
    BOOLEAN,
    DATE,
    SELECTION
}

/**
 * Platform-neutral validation rule contract for Form Core.
 */
fun interface FormValidationRule {
    fun validate(value: Any?, allValues: Map<String, Any?>): String?
}

/**
 * Optional presentation hints interpreted by UI presenters (not enforced by Form Core).
 */
data class FieldMetadata(
    val label: String = "",
    val placeholder: String = "",
    val description: String? = null,
    val isSecret: Boolean = false,
    val iconHint: String? = null,
    val options: List<String> = emptyList(),
    val maxLines: Int = 1
)

/**
 * Responsibility 1: Form Definition.
 */
data class FieldDefinition(
    val name: String,
    val type: FieldType,
    val required: Boolean = false,
    val constraints: List<FormValidationRule> = emptyList(),
    val metadata: FieldMetadata = FieldMetadata(),
    val visibleWhen: (Map<String, Any?>) -> Boolean = { true }
)

data class FormSchema(
    val schemaId: String,
    val fields: List<FieldDefinition>
)

/**
 * Standard pure-Kotlin validation rules for Form Core.
 */
object FormRules {
    private val EMAIL_REGEX = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}$".toRegex()

    fun required(message: String = "This field is required"): FormValidationRule = FormValidationRule { value, _ ->
        val invalid = when (value) {
            null -> true
            is String -> value.trim().isBlank()
            is Boolean -> !value
            else -> false
        }
        if (invalid) message else null
    }

    fun minLength(min: Int, message: String = "Must be at least $min characters"): FormValidationRule =
        FormValidationRule { value, _ ->
            val str = value as? String ?: return@FormValidationRule null
            if (str.length < min) message else null
        }

    fun email(message: String = "Please enter a valid email address"): FormValidationRule =
        FormValidationRule { value, _ ->
            val str = value as? String ?: return@FormValidationRule null
            if (str.isNotBlank() && !EMAIL_REGEX.matches(str.trim())) message else null
        }
}
