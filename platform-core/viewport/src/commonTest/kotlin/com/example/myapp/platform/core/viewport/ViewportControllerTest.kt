package com.example.myapp.platform.core.viewport

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ViewportControllerTest {

    @Test
    fun viewportController_manages_drawer_modal_and_overlay_state() {
        val controller = ViewportController()
        assertFalse(controller.state.value.isDrawerOpen)

        controller.setDrawerOpen(true)
        assertTrue(controller.state.value.isDrawerOpen)

        controller.showModal("confirm_logout")
        assertEquals("confirm_logout", controller.state.value.activeModalId)
        controller.dismissModal()
        assertNull(controller.state.value.activeModalId)

        controller.showOverlay("offline_hud")
        assertEquals("offline_hud", controller.state.value.activeOverlayId)
        controller.dismissOverlay()
        assertNull(controller.state.value.activeOverlayId)
    }
}
