package com.example.myapp.platform.core.runtime

/**
 * Centralized capability identifiers and defaults for Platform Core engines.
 */
object PlatformCoreConstants {
    const val CAPABILITY_EVENT_BUS = "platform.core.event_bus"
    const val CAPABILITY_PERMISSION = "platform.core.permission"
    const val CAPABILITY_CONFIGURATION = "platform.core.configuration"
    const val CAPABILITY_ROUTING = "platform.core.routing"
    const val CAPABILITY_NAVIGATION = "platform.core.navigation"
    const val CAPABILITY_VIEWPORT = "platform.core.viewport"
    const val CAPABILITY_FORM = "platform.core.form"

    const val DEFAULT_MAX_REDIRECT_DEPTH = 5
}
