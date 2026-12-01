package com.hordeslop.wildcards.core.internal.eval

import com.hordeslop.wildcards.core.ExpansionOptions
import com.hordeslop.wildcards.core.internal.ast.TemplateNode
import com.hordeslop.wildcards.core.internal.data.WildcardRepository

internal class RandomEvaluator(
    private val repository: WildcardRepository
) {
    suspend fun evaluateOnce(
        root: TemplateNode,
        options: ExpansionOptions,
        initialVariables: Map<String, String>,
        batchState: BatchSamplerState
    ): EvaluationContext {
        TODO("Recursively evaluate AST in RANDOM mode with local #seeds, ~/@ batch samplers, dynamic wildcards, case transforms, and scoped --neg routing")
    }
}
