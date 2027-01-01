package com.example.myapp.platform.core.form

import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class FormRuntimeTest {

    @Test
    fun formRuntime_validates_tracks_dirty_and_submits_when_valid() = runTest {
        val schema = FormSchema(
            schemaId = "test_login",
            fields = listOf(
                FieldDefinition(
                    name = "username",
                    type = FieldType.TEXT,
                    required = true
                ),
                FieldDefinition(
                    name = "password",
                    type = FieldType.TEXT,
                    required = true,
                    constraints = listOf(FormRules.minLength(4))
                )
            )
        )
        val runtime = FormRuntime(schema)

        assertFalse(runtime.validateAll())
        assertNotNull(runtime.state.value.errors["username"])

        runtime.updateField("username", "alice")
        runtime.updateField("password", "secret")
        assertTrue(runtime.state.value.fields["username"]?.isDirty == true)

        var submittedValues: Map<String, Any?>? = null
        runtime.submit { submittedValues = it }

        assertEquals("alice", submittedValues?.get("username"))
        assertNull(runtime.state.value.errors["username"])
    }
}
