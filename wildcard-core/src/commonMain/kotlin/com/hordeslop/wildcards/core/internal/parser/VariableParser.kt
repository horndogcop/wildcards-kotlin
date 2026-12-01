package com.hordeslop.wildcards.core.internal.parser

import com.hordeslop.wildcards.core.Diagnostic
import com.hordeslop.wildcards.core.ExpansionOptions
import com.hordeslop.wildcards.core.SourceRange
import com.hordeslop.wildcards.core.internal.ast.TemplateNode

internal object VariableParser {

    fun parseVariableOrNegative(
        rawContent: String,
        range: SourceRange,
        options: ExpansionOptions,
        parseSubTemplate: (String, Int) -> TemplateNode,
        diagnostics: MutableList<Diagnostic>
    ): TemplateNode {
        TODO("Parse \${var=expr}, \${!var=expr}, \${var}, \${var:default}, and \${neg:...} into AST nodes")
    }
}
