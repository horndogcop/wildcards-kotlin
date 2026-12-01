package com.hordeslop.wildcards.core.internal.eval

import com.hordeslop.wildcards.core.ChoiceRecord
import com.hordeslop.wildcards.core.Diagnostic
import com.hordeslop.wildcards.core.DiagnosticCode
import com.hordeslop.wildcards.core.DiagnosticSeverity
import com.hordeslop.wildcards.core.ExpansionOptions
import com.hordeslop.wildcards.core.PromptExpansionException
import com.hordeslop.wildcards.core.WildcardResource

internal class EvaluationContext(
    val options: ExpansionOptions,
    initialVariables: Map<String, String> = emptyMap()
) {
    val variables: MutableMap<String, String> = initialVariables.toMutableMap()
    val positiveBuffer: StringBuilder = StringBuilder()
    val negativeBuffer: StringBuilder = StringBuilder()
    val choicesMade: MutableList<ChoiceRecord> = mutableListOf()
    val warnings: MutableList<Diagnostic> = mutableListOf()

    private val resourcesByKey = LinkedHashMap<Triple<String, String, String>, WildcardResource>()
    private val activeRecursionFrames = mutableSetOf<String>()
    private var recursionDepth = 0
    private var expansionSteps = 0L

    val resourcesUsed: List<WildcardResource>
        get() = resourcesByKey.values.toList()

    fun recordResource(sourceCacheKey: String, resource: WildcardResource) {
        val key = Triple(sourceCacheKey, resource.id, resource.logicalPath)
        resourcesByKey.putIfAbsent(key, resource)
    }

    fun incrementStep() {
        expansionSteps++
        if (expansionSteps > options.limits.maxExpansionSteps) {
            throw PromptExpansionException(
                listOf(
                    Diagnostic(
                        DiagnosticSeverity.ERROR,
                        DiagnosticCode.LIMIT_EXCEEDED,
                        "Exceeded maxExpansionSteps (${options.limits.maxExpansionSteps})"
                    )
                )
            )
        }
    }

    inline fun <T> withRecursionGuard(frameId: String, cycleCode: DiagnosticCode, block: () -> T): T {
        if (recursionDepth >= options.limits.maxRecursionDepth) {
            throw PromptExpansionException(
                listOf(
                    Diagnostic(
                        DiagnosticSeverity.ERROR,
                        DiagnosticCode.LIMIT_EXCEEDED,
                        "Exceeded maxRecursionDepth (${options.limits.maxRecursionDepth})"
                    )
                )
            )
        }
        if (!activeRecursionFrames.add(frameId)) {
            throw PromptExpansionException(
                listOf(
                    Diagnostic(
                        DiagnosticSeverity.ERROR,
                        cycleCode,
                        "Cyclic reference detected for '$frameId'"
                    )
                )
            )
        }
        recursionDepth++
        return try {
            block()
        } finally {
            recursionDepth--
            activeRecursionFrames.remove(frameId)
        }
    }
}
