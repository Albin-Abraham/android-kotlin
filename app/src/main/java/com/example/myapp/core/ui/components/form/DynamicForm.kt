package com.example.myapp.core.ui.components.form

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.*
import androidx.compose.ui.unit.dp
import com.example.myapp.core.domain.form.FieldIconType
import com.example.myapp.core.domain.form.FormFieldDescriptor
import com.example.myapp.core.ui.theme.AppIcons
import com.example.myapp.core.ui.theme.spacing
import com.example.myapp.platform.core.form.*

/**
 * Premium Config-driven Material 3 Form Renderer.
 * Interprets pure domain [FormFieldDescriptor] schemas with modern container styling.
 */
@Composable
fun DynamicForm(
    fields: List<FormFieldDescriptor>,
    formValues: Map<String, Any?>,
    fieldErrors: Map<String, String?>,
    onFieldValueChange: (key: String, value: Any?) -> Unit,
    modifier: Modifier = Modifier,
    onImeSubmit: (() -> Unit)? = null
) {
    val focusManager = LocalFocusManager.current
    val spacing = MaterialTheme.spacing
    val inputShape = RoundedCornerShape(14.dp)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(spacing.medium)
    ) {
        fields.forEachIndexed { index, field ->
            val isLastField = index == fields.lastIndex

            when (field) {
                is FormFieldDescriptor.Text -> {
                    var passwordVisible by remember { mutableStateOf(false) }
                    val isPassword = field.isPassword
                    val error = fieldErrors[field.key]

                    OutlinedTextField(
                        value = (formValues[field.key] as? String).orEmpty(),
                        onValueChange = { onFieldValueChange(field.key, it) },
                        label = { Text(field.label) },
                        placeholder = { Text(field.placeholder) },
                        leadingIcon = getLeadingIcon(field.iconType),
                        isError = error != null,
                        supportingText = {
                            AnimatedVisibility(
                                visible = error != null,
                                enter = fadeIn() + expandVertically(),
                                exit = fadeOut() + shrinkVertically()
                            ) {
                                if (error != null) {
                                    Text(
                                        text = error,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        },
                        visualTransformation = if (isPassword && !passwordVisible) PasswordVisualTransformation() else VisualTransformation.None,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = when {
                                isPassword -> KeyboardType.Password
                                field.iconType == FieldIconType.EMAIL -> KeyboardType.Email
                                field.iconType == FieldIconType.PHONE -> KeyboardType.Phone
                                else -> KeyboardType.Text
                            },
                            imeAction = if (isLastField) ImeAction.Done else ImeAction.Next
                        ),
                        keyboardActions = KeyboardActions(
                            onNext = { focusManager.moveFocus(FocusDirection.Down) },
                            onDone = {
                                focusManager.clearFocus()
                                onImeSubmit?.invoke()
                            }
                        ),
                        trailingIcon = if (isPassword) {
                            {
                                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                    Icon(
                                        imageVector = if (passwordVisible) AppIcons.Visibility else AppIcons.VisibilityOff,
                                        contentDescription = if (passwordVisible) "Hide password" else "Show password",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        } else null,
                        singleLine = field.maxLines == 1,
                        maxLines = field.maxLines,
                        shape = inputShape,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f),
                            focusedLeadingIconColor = MaterialTheme.colorScheme.primary,
                            unfocusedLeadingIconColor = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                is FormFieldDescriptor.Number -> {
                    val error = fieldErrors[field.key]
                    OutlinedTextField(
                        value = (formValues[field.key] as? String).orEmpty(),
                        onValueChange = { onFieldValueChange(field.key, it) },
                        label = { Text(field.label) },
                        isError = error != null,
                        supportingText = {
                            if (error != null) {
                                Text(text = error, color = MaterialTheme.colorScheme.error)
                            }
                        },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = if (isLastField) ImeAction.Done else ImeAction.Next
                        ),
                        keyboardActions = KeyboardActions(
                            onNext = { focusManager.moveFocus(FocusDirection.Down) },
                            onDone = {
                                focusManager.clearFocus()
                                onImeSubmit?.invoke()
                            }
                        ),
                        singleLine = true,
                        shape = inputShape,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                is FormFieldDescriptor.Toggle -> {
                    val isChecked = (formValues[field.key] as? Boolean) ?: false
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = spacing.extraSmall),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = field.label,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            field.description?.let { desc ->
                                Text(
                                    text = desc,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = isChecked,
                            onCheckedChange = { onFieldValueChange(field.key, it) }
                        )
                    }
                }

                is FormFieldDescriptor.Checkbox -> {
                    val isChecked = (formValues[field.key] as? Boolean) ?: false
                    val error = fieldErrors[field.key]
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = spacing.extraSmall),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = isChecked,
                                onCheckedChange = { onFieldValueChange(field.key, it) },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = MaterialTheme.colorScheme.primary,
                                    uncheckedColor = MaterialTheme.colorScheme.outline
                                )
                            )
                            Spacer(modifier = Modifier.width(spacing.extraSmall))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = field.label,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                field.description?.let { desc ->
                                    Text(
                                        text = desc,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                        if (error != null) {
                            Text(
                                text = error,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.padding(start = 36.dp)
                            )
                        }
                    }
                }

                is FormFieldDescriptor.Selection -> {
                    var expanded by remember { mutableStateOf(false) }
                    val selectedOption = (formValues[field.key] as? String).orEmpty()
                    val error = fieldErrors[field.key]

                    OptInSelectionDropdown(
                        field = field,
                        selectedOption = selectedOption,
                        error = error,
                        expanded = expanded,
                        onExpandedChange = { expanded = it },
                        onOptionSelected = {
                            onFieldValueChange(field.key, it)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun getLeadingIcon(type: FieldIconType): (@Composable () -> Unit)? {
    return when (type) {
        FieldIconType.PERSON -> { { Icon(AppIcons.Person, contentDescription = null) } }
        FieldIconType.EMAIL -> { { Icon(AppIcons.Email, contentDescription = null) } }
        FieldIconType.LOCK -> { { Icon(AppIcons.Lock, contentDescription = null) } }
        FieldIconType.PHONE -> { { Icon(AppIcons.Phone, contentDescription = null) } }
        FieldIconType.NONE, FieldIconType.NUMBER -> null
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun OptInSelectionDropdown(
    field: FormFieldDescriptor.Selection,
    selectedOption: String,
    error: String?,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    onOptionSelected: (String) -> Unit
) {
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = onExpandedChange,
        modifier = Modifier.fillMaxWidth()
    ) {
        OutlinedTextField(
            value = selectedOption,
            onValueChange = {},
            readOnly = true,
            label = { Text(field.label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            isError = error != null,
            supportingText = {
                if (error != null) {
                    Text(text = error, color = MaterialTheme.colorScheme.error)
                }
            },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth()
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { onExpandedChange(false) }
        ) {
            field.options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = { onOptionSelected(option) }
                )
            }
        }
    }
}

/**
 * UI Platform Form Presenter consuming Platform Core [FormSchema] & [FormState].
 */
@Composable
fun PlatformFormPresenter(
    schema: FormSchema,
    formState: FormState,
    onFieldValueChange: (name: String, value: Any?) -> Unit,
    modifier: Modifier = Modifier,
    onImeSubmit: (() -> Unit)? = null
) {
    val visibleDescriptors = remember(schema, formState.fields) {
        schema.fields
            .filter { def -> formState.fields[def.name]?.isVisible ?: true }
            .map { def -> def.toDescriptor() }
    }

    DynamicForm(
        fields = visibleDescriptors,
        formValues = formState.values,
        fieldErrors = formState.errors,
        onFieldValueChange = onFieldValueChange,
        modifier = modifier,
        onImeSubmit = onImeSubmit
    )
}

private fun FieldDefinition.toDescriptor(): FormFieldDescriptor {
    val iconType = when (metadata.iconHint?.uppercase()) {
        "PERSON" -> FieldIconType.PERSON
        "EMAIL" -> FieldIconType.EMAIL
        "LOCK" -> FieldIconType.LOCK
        "PHONE" -> FieldIconType.PHONE
        "NUMBER" -> FieldIconType.NUMBER
        else -> FieldIconType.NONE
    }
    return when (type) {
        FieldType.TEXT, FieldType.DATE -> FormFieldDescriptor.Text(
            key = name,
            label = metadata.label,
            placeholder = metadata.placeholder,
            isPassword = metadata.isSecret,
            iconType = iconType,
            maxLines = metadata.maxLines,
            isRequired = required
        )
        FieldType.INTEGER, FieldType.DECIMAL -> FormFieldDescriptor.Number(
            key = name,
            label = metadata.label,
            iconType = iconType,
            isRequired = required
        )
        FieldType.BOOLEAN -> FormFieldDescriptor.Checkbox(
            key = name,
            label = metadata.label,
            description = metadata.description,
            isRequired = required
        )
        FieldType.SELECTION -> FormFieldDescriptor.Selection(
            key = name,
            label = metadata.label,
            options = metadata.options,
            isRequired = required
        )
    }
}
