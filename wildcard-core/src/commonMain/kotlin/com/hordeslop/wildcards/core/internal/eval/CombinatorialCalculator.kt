package com.hordeslop.wildcards.core.internal.eval

import com.hordeslop.wildcards.core.EstimateResult
import com.hordeslop.wildcards.core.ExpansionOptions
import com.hordeslop.wildcards.core.internal.ast.TemplateNode
import com.hordeslop.wildcards.core.internal.data.WildcardRepository

internal class CombinatorialCalculator(
    private val repository: WildcardRepository
) {
    suspend fun estimate(
        root: TemplateNode,
        options: ExpansionOptions,
        initialVariables: Map<String, String>
    ): EstimateResult {
        TODO("Compute saturating Long combination count, accounting for jagged dynamic wildcards, flattened multi-selects, and bound variables")
    }

    internal fun saturatingMultiply(a: Long, b: Long): Pair<Long, Boolean> {
        if (a == 0L || b == 0L) return 0L to false
        if (a > Long.MAX_VALUE / b) return Long.MAX_VALUE to true
        return (a * b) to false
    }

    internal fun saturatingAdd(a: Long, b: Long): Pair<Long, Boolean> {
        if (a > Long.MAX_VALUE - b) return Long.MAX_VALUE to true
        return (a + b) to false
    }
}
