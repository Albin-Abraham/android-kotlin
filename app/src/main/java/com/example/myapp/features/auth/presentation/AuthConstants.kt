package com.example.myapp.features.auth.presentation

/**
 * Centralized constants for the Authentication feature to eliminate inline magic strings.
 */
object AuthFieldKeys {
    const val USERNAME = "username"
    const val PASSWORD = "password"
    const val EMAIL = "email"
    const val TERMS = "terms"
}

object AuthRoutes {
    const val LOGIN = "login"
    const val SIGN_UP = "signup"
    const val FORGOT_PASSWORD = "forgot_password"
    const val HOME = "home"
}
