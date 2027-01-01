package com.example.myapp.platform.foundation.api

/**
 * Semantic versioning contract for Platform Core engines, extensions, and integrations.
 */
data class PlatformVersion(
    val major: Int,
    val minor: Int,
    val patch: Int
) : Comparable<PlatformVersion> {

    init {
        require(major >= 0 && minor >= 0 && patch >= 0) {
            "PlatformVersion components must be non-negative: $major.$minor.$patch"
        }
    }

    /**
     * Backward-compatible if major matches and current >= required.
     */
    fun isCompatibleWith(required: PlatformVersion): Boolean =
        major == required.major && this >= required

    override fun compareTo(other: PlatformVersion): Int =
        compareValuesBy(this, other, { it.major }, { it.minor }, { it.patch })

    override fun toString(): String = "$major.$minor.$patch"

    companion object {
        val CURRENT = PlatformVersion(major = 1, minor = 0, patch = 0)
    }
}
