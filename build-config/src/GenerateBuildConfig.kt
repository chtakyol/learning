package com.cihatakyol.learning.buildconfig

import java.nio.file.Path
import java.util.Properties
import kotlin.io.path.createParentDirectories
import kotlin.io.path.isRegularFile
import kotlin.io.path.reader
import kotlin.io.path.writeText
import org.jetbrains.amper.plugins.Input
import org.jetbrains.amper.plugins.Output
import org.jetbrains.amper.plugins.TaskAction

const val ANDROID_BASE_URL_KEY = "base.url.android"
const val IOS_BASE_URL_KEY = "base.url.ios"
const val DEFAULT_ANDROID_BASE_URL = "http://10.0.2.2:3000/"
const val DEFAULT_IOS_BASE_URL = "http://localhost:3000/"

/**
 * Generates `com.cihatakyol.learning.generated.BuildConfig` from the project's
 * `local.properties`. Missing files or keys fall back to development defaults so
 * a fresh clone builds without setup.
 */
@TaskAction
fun generateBuildConfig(
    @Input propertiesFile: Path,
    @Output generatedSourceDir: Path,
) {
    val properties = if (propertiesFile.isRegularFile()) {
        propertiesFile.reader().use { reader -> Properties().apply { load(reader) } }
    } else {
        Properties()
    }

    val androidBaseUrl = properties.valueOrDefault(ANDROID_BASE_URL_KEY, DEFAULT_ANDROID_BASE_URL)
    val iosBaseUrl = properties.valueOrDefault(IOS_BASE_URL_KEY, DEFAULT_IOS_BASE_URL)

    generatedSourceDir.toFile().deleteRecursively()
    val outputFile = generatedSourceDir.resolve("BuildConfig.kt")

    outputFile.createParentDirectories()
    outputFile.writeText(
        """
        |package com.cihatakyol.learning.generated
        |
        |public object BuildConfig {
        |    public const val ANDROID_BASE_URL: String = "${androidBaseUrl.escapeForKotlin()}"
        |    public const val IOS_BASE_URL: String = "${iosBaseUrl.escapeForKotlin()}"
        |}
        |""".trimMargin(),
    )
}

private fun Properties.valueOrDefault(key: String, default: String): String =
    getProperty(key)?.takeIf { it.isNotBlank() } ?: default

internal fun String.escapeForKotlin(): String = buildString {
    for (character in this@escapeForKotlin) {
        when (character) {
            '\\' -> append("\\\\")
            '"' -> append("\\\"")
            '$' -> append("\\\$")
            '\n' -> append("\\n")
            '\r' -> append("\\r")
            '\t' -> append("\\t")
            else -> append(character)
        }
    }
}
