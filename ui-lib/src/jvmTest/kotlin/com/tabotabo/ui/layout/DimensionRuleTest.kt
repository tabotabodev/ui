package com.tabotabo.ui.layout

import androidx.compose.ui.unit.dp
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** A literal size in Kotlin source, such as `24.dp` or `1.5f.dp`. */
private val DpLiteral = Regex("""(?<![\w.])(\d+(?:\.\d+)?)f?\.dp\b""")

/** Declarations that may be off the scale. The tablet breakpoint follows Android's 600dp instead. */
private val ExemptDeclarations = listOf("val ExpandedThreshold")

/** Keeps every module of this repo, not just the library's tokens, on the [DimensionScale]. Font sizes are exempt. */
class DimensionRuleTest {

    @Test
    fun everyDpLiteralInTheRepoIsOnTheScale() {
        // Gradle runs tests in the module's folder, so the repo root is its parent.
        val sources = File("..").listFiles().orEmpty()
            .flatMap { module -> File(module, "src").listFiles().orEmpty().filterNot { it.name.endsWith("Test") } }
            .flatMap { sourceSet -> sourceSet.walk().filter { it.extension == "kt" } }
        assertTrue(sources.any { it.name == "Dimensions.kt" }, "No sources found from ${File("..").canonicalPath}")

        val offScale = sources.flatMap { file ->
            file.readLines().flatMapIndexed { index, line ->
                if (ExemptDeclarations.any { it in line }) return@flatMapIndexed emptyList()
                DpLiteral.findAll(line)
                    .filter { it.groupValues[1].toFloat().dp !in DimensionScale }
                    .map { "${file.path}:${index + 1} uses ${it.value}, try ${DimensionScale.nearest(it.groupValues[1].toFloat().dp)}" }
                    .toList()
            }
        }
        assertEquals(emptyList(), offScale, "Sizes must be a power of two or an anti-prime:\n${offScale.joinToString("\n")}\n")
    }
}
