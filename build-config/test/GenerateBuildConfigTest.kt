package com.cihatakyol.learning.buildconfig

import kotlin.io.path.createTempDirectory
import kotlin.io.path.readText
import kotlin.io.path.writeText
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class GenerateBuildConfigTest {

    private fun generate(propertiesContent: String?): String {
        val root = createTempDirectory("build-config-test")
        try {
            val propertiesFile = root.resolve("local.properties")
            if (propertiesContent != null) {
                propertiesFile.writeText(propertiesContent)
            }
            val outputDirectory = root.resolve("generated")

            generateBuildConfig(propertiesFile, outputDirectory)

            return outputDirectory.resolve("BuildConfig.kt").readText()
        } finally {
            root.toFile().deleteRecursively()
        }
    }

    @Test
    fun usesCustomValuesFromProperties() {
        val generated = generate(
            """
            |base.url.android=http://192.168.1.10:3000/
            |base.url.ios=http://localhost:3001/
            |""".trimMargin(),
        )

        assertContains(generated, """ANDROID_BASE_URL: String = "http://192.168.1.10:3000/"""")
        assertContains(generated, """IOS_BASE_URL: String = "http://localhost:3001/"""")
    }

    @Test
    fun missingFileUsesDevelopmentDefaults() {
        val generated = generate(null)

        assertContains(generated, """ANDROID_BASE_URL: String = "$DEFAULT_ANDROID_BASE_URL"""")
        assertContains(generated, """IOS_BASE_URL: String = "$DEFAULT_IOS_BASE_URL"""")
    }

    @Test
    fun missingKeyUsesOnlyThatDefault() {
        val generated = generate("base.url.android=http://192.168.1.10:3000/")

        assertContains(generated, """ANDROID_BASE_URL: String = "http://192.168.1.10:3000/"""")
        assertContains(generated, """IOS_BASE_URL: String = "$DEFAULT_IOS_BASE_URL"""")
    }

    @Test
    fun unrelatedPropertiesAreIgnored() {
        val generated = generate(
            """
            |sdk.dir=/opt/android-sdk
            |base.url.android=http://192.168.1.10:3000/
            |""".trimMargin(),
        )

        assertFalse(generated.contains("sdk.dir"))
        assertFalse(generated.contains("/opt/android-sdk"))
        assertContains(generated, """ANDROID_BASE_URL: String = "http://192.168.1.10:3000/"""")
    }

    @Test
    fun escapesKotlinStringLiterals() {
        assertEquals("a\\\"b\\\\c\\\$d\\n", "a\"b\\c\$d\n".escapeForKotlin())
    }
}
