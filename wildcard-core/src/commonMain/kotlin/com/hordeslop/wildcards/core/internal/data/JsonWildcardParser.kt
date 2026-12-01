package com.hordeslop.wildcards.core.internal.data

import com.hordeslop.wildcards.core.Diagnostic
import com.hordeslop.wildcards.core.WildcardResource
import com.hordeslop.wildcards.core.internal.parser.WeightedEntry
import com.hordeslop.wildcards.core.internal.profile.ProfileRules

internal object JsonWildcardParser {

    fun parse(
        resource: WildcardResource,
        rawContent: String,
        rules: ProfileRules,
        diagnostics: MutableList<Diagnostic>
    ): Map<String, List<WeightedEntry>> {
        TODO("Parse flat JSON arrays or flatten nested JSON objects into virtual logicalPaths with strict string coercion")
    }
}
