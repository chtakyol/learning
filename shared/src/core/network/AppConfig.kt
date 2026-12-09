package com.cihatakyol.learning.core.network

/** Runtime configuration, passed explicitly because the toolchain has no BuildConfig codegen. */
data class AppConfig(
    val baseUrl: String = "https://example.invalid/",
    val requestTimeoutMillis: Long = 15_000,
    val debugLogging: Boolean = true,
)
