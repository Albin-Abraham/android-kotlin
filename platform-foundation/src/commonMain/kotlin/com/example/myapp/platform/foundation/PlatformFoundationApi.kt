package com.example.myapp.platform.foundation

/**
 * Public API re-export aliases for Platform Foundation.
 * Allows consumers to import `com.example.myapp.platform.foundation.*` instead of 4+ subpackages.
 */
typealias Version = com.example.myapp.platform.foundation.api.PlatformVersion
typealias Error = com.example.myapp.platform.foundation.api.PlatformError
typealias Result<T> = com.example.myapp.platform.foundation.api.PlatformResult<T>
typealias Capability = com.example.myapp.platform.foundation.contracts.PlatformCapability
typealias Provider<T> = com.example.myapp.platform.foundation.contracts.CapabilityProvider<T>
typealias PlatformPlugin = com.example.myapp.platform.foundation.contracts.Plugin
typealias Extension<C> = com.example.myapp.platform.foundation.contracts.EngineExtension<C>
typealias Domain = com.example.myapp.platform.foundation.contracts.EngineeringDomain
typealias Lifecycle = com.example.myapp.platform.foundation.lifecycle.PlatformLifecycle
typealias LifecycleStatus = com.example.myapp.platform.foundation.lifecycle.LifecycleState
typealias Registry = com.example.myapp.platform.foundation.lifecycle.ExtensionRegistry
