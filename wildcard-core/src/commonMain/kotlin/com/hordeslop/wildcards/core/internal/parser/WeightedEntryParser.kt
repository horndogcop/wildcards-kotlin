package com.hordeslop.wildcards.core.internal.parser

import com.hordeslop.wildcards.core.Diagnostic
import com.hordeslop.wildcards.core.DiagnosticCode
import com.hordeslop.wildcards.core.DiagnosticSeverity
import com.hordeslop.wildcards.core.SourceRange

internal data class WeightedEntry(
    val weight: Double,
    val rawValue: String
)

internal object WeightedEntryParser {

    fun parse(rawEntry: String, range: SourceRange? = null): Result<WeightedEntry> {
        val delimIdx = rawEntry.indexOf("::")
        if (delimIdx == -1) {
            return Result.success(WeightedEntry(weight = 1.0, rawValue = rawEntry))
        }
        val weightStr = rawEntry.substring(0, delimIdx).trim()
        val valueStr = rawEntry.substring(delimIdx + 2)
        val weight = weightStr.toDoubleOrNull()
        if (weight == null || !weight.isFinite() || weight <= 0.0) {
            return Result.failure(
                IllegalArgumentException("Invalid weight '$weightStr'")
            )
        }
        return Result.success(WeightedEntry(weight = weight, rawValue = valueStr))
    }

    fun toDiagnostic(weightText: String, range: SourceRange?): Diagnostic =
        Diagnostic(
            severity = DiagnosticSeverity.ERROR,
            code = DiagnosticCode.INVALID_WEIGHT,
            message = "Weight must be a positive finite number, got '$weightText'",
            range = range
        )
}
