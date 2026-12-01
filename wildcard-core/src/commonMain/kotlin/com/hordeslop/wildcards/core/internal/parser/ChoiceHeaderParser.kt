package com.hordeslop.wildcards.core.internal.parser

import com.hordeslop.wildcards.core.Diagnostic
import com.hordeslop.wildcards.core.SourceRange
import com.hordeslop.wildcards.core.internal.ast.LocalSeedSpec
import com.hordeslop.wildcards.core.internal.ast.MultiSelectSpec
import com.hordeslop.wildcards.core.internal.ast.SamplerMode

internal data class ParsedChoiceHeader(
    val samplerMode: SamplerMode,
    val multiSelect: MultiSelectSpec?,
    val bodyStartOffset: Int
)

internal object ChoiceHeaderParser {

    fun parseHeader(
        rawBody: String,
        baseOffset: Int,
        allowBatchModifiers: Boolean,
        diagnostics: MutableList<Diagnostic>
    ): ParsedChoiceHeader {
        TODO("Parse optional ~/@ sampler prefix and {min-max$$sep$$} header")
    }

    fun parseLocalSeedSuffix(
        rawSuffix: String,
        range: SourceRange,
        allowLocalSeeds: Boolean,
        diagnostics: MutableList<Diagnostic>
    ): LocalSeedSpec? {
        TODO("Parse #42 (Fixed) or #+1 (Relative) seed modifiers after choice/wildcard")
    }
}
