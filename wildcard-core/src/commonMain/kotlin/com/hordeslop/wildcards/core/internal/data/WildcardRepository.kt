package com.hordeslop.wildcards.core.internal.data

import com.hordeslop.wildcards.core.Diagnostic
import com.hordeslop.wildcards.core.ExpansionOptions
import com.hordeslop.wildcards.core.WildcardKeyInfo
import com.hordeslop.wildcards.core.WildcardResource
import com.hordeslop.wildcards.core.internal.ast.TemplateNode
import kotlinx.coroutines.sync.Mutex

internal data class CompiledWildcardEntry(
    val weight: Double,
    val rawText: String,
    val ast: TemplateNode,
    val sourceCacheKey: String,
    val resource: WildcardResource
)

internal data class ResolvedWildcardPool(
    val virtualPath: String,
    val entries: List<CompiledWildcardEntry>,
    val contributingResources: List<Pair<String, WildcardResource>>
)

internal class WildcardRepository {

    private val mutex = Mutex()

    suspend fun resolvePool(
        virtualPathOrGlob: String,
        options: ExpansionOptions,
        diagnostics: MutableList<Diagnostic>
    ): ResolvedWildcardPool? {
        TODO("Lazily load matching resources, enforce SafetyLimits on cache hits, merge CompositeWildcardSource keys, and apply EntryOrder/deduplication")
    }

    suspend fun validateReachableGraph(
        initialWildcards: Set<String>,
        options: ExpansionOptions,
        diagnostics: MutableList<Diagnostic>
    ) {
        TODO("Recursively resolve and validate AST syntax of reachable wildcards for PromptEngine.parse()")
    }

    suspend fun listAllKeys(options: ExpansionOptions): List<WildcardKeyInfo> {
        TODO("Discover and index all logical wildcard keys and entry counts for PromptEngine.listWildcards()")
    }

    suspend fun invalidateAll() {
        TODO("Acquire mutex and clear all cached parsed resources and directory indices")
    }
}
