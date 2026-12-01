package com.hordeslop.wildcards.cli

import com.hordeslop.wildcards.core.Diagnostic
import com.hordeslop.wildcards.core.ExpansionResult
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class OutputFormatter(
    private val format: OutputFormat
) {
    private val json = Json { encodeDefaults = true }

    fun formatResult(inputId: String, result: ExpansionResult): String = when (format) {
        OutputFormat.PLAIN -> buildString {
            append(result.resolvedText)
            if (result.resolvedNegativeText != null) {
                append("\n--neg ")
                append(result.resolvedNegativeText)
            }
        }
        OutputFormat.JSONL -> json.encodeToString(ExpansionRecordDto.fromResult(inputId, result))
    }

    fun formatDiagnostic(inputId: String, diagnostic: Diagnostic): String {
        val loc = diagnostic.range?.let { " [${it.startOffset}..${it.endOffset}]" } ?: ""
        return "[$inputId] ${diagnostic.severity} (${diagnostic.code})$loc: ${diagnostic.message}"
    }
}
