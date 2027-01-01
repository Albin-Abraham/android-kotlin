package com.example.myapp.platform.core.navigation

import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class NavigationControllerTest {

    @Test
    fun dispatch_push_and_pop_updates_backstack() = runTest {
        val controller = NavigationController(NavigationEntry("login"))
        assertFalse(controller.state.value.canGoBack)

        controller.dispatch(NavigationCommand.Push(NavigationEntry("signup")))
        assertTrue(controller.state.value.canGoBack)
        assertEquals("signup", controller.state.value.current?.routePattern)

        controller.dispatch(NavigationCommand.Pop)
        assertEquals("login", controller.state.value.current?.routePattern)
        assertFalse(controller.state.value.canGoBack)
    }
}
