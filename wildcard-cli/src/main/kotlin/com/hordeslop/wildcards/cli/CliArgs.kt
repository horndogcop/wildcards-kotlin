package com.hordeslop.wildcards.cli

import com.hordeslop.wildcards.core.CompatibilityProfile
import com.hordeslop.wildcards.core.ExpansionMode
import java.nio.file.Path

enum class FileInputMode {
    SINGLE,
    LINES,
    MANIFEST
}

enum class OutputFormat {
    PLAIN,
    JSONL
}

data class CliArgs(
    val wildcardRoots: List<Path> = emptyList(),
    val inputFiles: List<Path> = emptyList(),
    val fileInputMode: FileInputMode = FileInputMode.SINGLE,
    val stdinLinesMode: Boolean = false,
    val repl: Boolean = false,
    val mode: ExpansionMode = ExpansionMode.RANDOM,
    val profile: CompatibilityProfile = CompatibilityProfile.EXTENDED,
    val count: Int? = 1,
    val seed: Long? = null,
    val outputFormat: OutputFormat = OutputFormat.PLAIN,
    val strict: Boolean = true
)

object CliArgParser {
    fun parse(args: Array<String>): CliArgs {
        TODO("Parse CLI flags and throw IllegalArgumentException on invalid arguments (exit code 2)")
    }
}
