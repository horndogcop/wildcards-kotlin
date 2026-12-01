package com.hordeslop.wildcards.core.internal.engine

import com.hordeslop.wildcards.core.EstimateResult
import com.hordeslop.wildcards.core.ExpansionOptions
import com.hordeslop.wildcards.core.ExpansionResult
import com.hordeslop.wildcards.core.ExpansionSequence
import com.hordeslop.wildcards.core.ParseResult
import com.hordeslop.wildcards.core.PromptEngine
import com.hordeslop.wildcards.core.WildcardKeyInfo
import com.hordeslop.wildcards.core.internal.data.WildcardRepository
import com.hordeslop.wildcards.core.internal.eval.CombinatorialCalculator
import com.hordeslop.wildcards.core.internal.eval.CombinatorialEvaluator
import com.hordeslop.wildcards.core.internal.eval.RandomEvaluator

internal class DefaultPromptEngineImpl(
    private val libraryVersion: String
) : PromptEngine {

    private val repository = WildcardRepository()
    private val calculator = CombinatorialCalculator(repository)
    private val randomEvaluator = RandomEvaluator(repository)
    private val combinatorialEvaluator = CombinatorialEvaluator(repository, calculator)

    override suspend fun parse(template: String, options: ExpansionOptions): ParseResult {
        TODO("Non-throwing validation of options, ExtensionPipeline.prepareTemplateAndVariables, TemplateParser, and reachable wildcard graph")
    }

    override suspend fun estimate(template: String, options: ExpansionOptions): EstimateResult {
        TODO("Validate upfront (throwing PromptExpansionException on errors) and compute combinatorial estimate")
    }

    override suspend fun expand(template: String, options: ExpansionOptions): ExpansionSequence {
        TODO("Validate upfront, prepare AST, and return repeatable ExpansionSequence handling offset, limit, maxOutputs, DuplicatePolicy, and ArticleResolver")
    }

    override suspend fun expandAt(
        template: String,
        index: Long,
        options: ExpansionOptions
    ): ExpansionResult {
        TODO("Verify COMBINATORIAL mode, validate upfront, evaluate at index, run ArticleResolver and ExtensionPipeline.postProcessResult")
    }

    override suspend fun listWildcards(options: ExpansionOptions): List<WildcardKeyInfo> {
        TODO("Validate options and delegate discovery to repository.listAllKeys(options)")
    }

    override suspend fun invalidateCache() {
        repository.invalidateAll()
    }
}
