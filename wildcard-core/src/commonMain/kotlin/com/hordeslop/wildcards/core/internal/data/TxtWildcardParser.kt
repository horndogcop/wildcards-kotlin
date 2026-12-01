package com.hordeslop.wildcards.core.internal.data

import com.hordeslop.wildcards.core.Diagnostic
import com.hordeslop.wildcards.core.ExpansionOptions
import com.hordeslop.wildcards.core.WildcardResource
import com.hordeslop.wildcards.core.internal.parser.WeightedEntry
import com.hordeslop.wildcards.core.internal.profile.ProfileRules

internal object TxtWildcardParser {

    fun parse(
        resource: WildcardResource,
        rawContent: String,
        options: ExpansionOptions,
        rules: ProfileRules,
        diagnostics: MutableList<Diagnostic>
    ): Map<String, List<WeightedEntry>> {
        TODO("Parse line-by-line .txt entries, stripping # comments only outside active delimiters and parsing weights")
    }

    internal fun stripLineComment(
        line: String,
        options: ExpansionOptions,
        commentPrefixes: List<String>
    ): String {
        TODO("Strip comment prefix at col 0 or preceded by whitespace outside choiceOpen/choiceClose and wildcardDelimiter")
    }
}
