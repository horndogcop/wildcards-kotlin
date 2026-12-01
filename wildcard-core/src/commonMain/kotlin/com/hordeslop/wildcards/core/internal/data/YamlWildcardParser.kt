package com.hordeslop.wildcards.core.internal.data

import com.hordeslop.wildcards.core.Diagnostic
import com.hordeslop.wildcards.core.WildcardResource
import com.hordeslop.wildcards.core.internal.parser.WeightedEntry
import com.hordeslop.wildcards.core.internal.profile.ProfileRules

internal object YamlWildcardParser {

    fun parse(
        resource: WildcardResource,
        rawContent: String,
        rules: ProfileRules,
        diagnostics: MutableList<Diagnostic>
    ): Map<String, List<WeightedEntry>> {
        TODO("Parse flat YAML sequences or flatten nested YAML mappings into virtual logicalPaths with strict string coercion")
    }
}
