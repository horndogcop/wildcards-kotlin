package com.hordeslop.wildcards.core.internal.data

import com.hordeslop.wildcards.core.WildcardFormat
import com.hordeslop.wildcards.core.WildcardResource

internal object FormatDetector {

    fun resolveFormat(resource: WildcardResource, rawContent: String): WildcardFormat {
        if (resource.format != WildcardFormat.AUTO) return resource.format

        val lowerId = resource.id.lowercase()
        when {
            lowerId.endsWith(".json") -> return WildcardFormat.JSON
            lowerId.endsWith(".yaml") || lowerId.endsWith(".yml") -> return WildcardFormat.YAML
            lowerId.endsWith(".txt") -> return WildcardFormat.TXT
        }

        val firstNonWhitespace = rawContent.firstOrNull { !it.isWhitespace() }
        return if (firstNonWhitespace == '{' || firstNonWhitespace == '[') {
            WildcardFormat.JSON
        } else {
            WildcardFormat.TXT
        }
    }
}
