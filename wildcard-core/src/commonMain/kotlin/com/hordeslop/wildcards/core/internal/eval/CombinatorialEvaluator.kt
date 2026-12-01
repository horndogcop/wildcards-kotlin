package com.hordeslop.wildcards.core.internal.eval

import com.hordeslop.wildcards.core.ExpansionOptions
import com.hordeslop.wildcards.core.internal.ast.TemplateNode
import com.hordeslop.wildcards.core.internal.data.WildcardRepository

internal class CombinatorialEvaluator(
    private val repository: WildcardRepository,
    private val calculator: CombinatorialCalculator
) {
    suspend fun evaluateAt(
        root: TemplateNode,
        index: Long,
        options: ExpansionOptions,
        initialVariables: Map<String, String>
    ): EvaluationContext {
        TODO("Positional mixed-radix evaluation at index in COMBINATORIAL mode; throws PromptExpansionException on out-of-bounds or empty space")
    }
}
