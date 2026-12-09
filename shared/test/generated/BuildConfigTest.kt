package com.cihatakyol.learning.generated

import kotlin.test.Test
import kotlin.test.assertTrue

class BuildConfigTest {

    @Test
    fun generatedBaseUrlsAreAbsoluteHttpUrls() {
        listOf(BuildConfig.ANDROID_BASE_URL, BuildConfig.IOS_BASE_URL).forEach { url ->
            assertTrue(
                url.startsWith("http://") || url.startsWith("https://"),
                "Expected an absolute HTTP URL, got '$url'",
            )
        }
    }
}
