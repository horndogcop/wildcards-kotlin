package com.hordeslop.wildcards.core.internal.parser

import com.hordeslop.wildcards.core.Diagnostic
import com.hordeslop.wildcards.core.ExpansionOptions
import com.hordeslop.wildcards.core.internal.ast.TemplateNode
import com.hordeslop.wildcards.core.internal.ast.Token
import com.hordeslop.wildcards.core.internal.profile.ProfileRules

internal data class ParsedTemplate(
    val root: TemplateNode,
    val diagnostics: List<Diagnostic>,
    val referencedWildcards: Set<String>
)

internal class TemplateParser(
    private val options: ExpansionOptions,
    private val rules: ProfileRules = ProfileRules.forProfile(options.profile)
) {
    fun parse(template: String): ParsedTemplate {
        val tokens = Lexer(template, options).tokenize()
        return parseTokens(tokens)
    }

    private fun parseTokens(tokens: List<Token>): ParsedTemplate {
        TODO("Recursive descent AST builder for choices, dynamic wildcards, variables, {a/an}, and branch-scoped --neg")
    }
}
