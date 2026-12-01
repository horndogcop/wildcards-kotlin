package com.hordeslop.wildcards.core.internal.engine

import com.hordeslop.wildcards.core.ExpansionOptions
import com.hordeslop.wildcards.core.ExpansionResult
import com.hordeslop.wildcards.core.ExtensionContext

internal object ExtensionPipeline {

    suspend fun prepareTemplateAndVariables(
        rawTemplate: String,
        options: ExpansionOptions
    ): Pair<String, Map<String, String>> {
        val mergedVars = options.initialVariables.toMutableMap()
        var currentTemplate = rawTemplate

        for (ext in options.extensions) {
            val ctx = ExtensionContext(options, options.wildcardSource, mergedVars.toMap())
            mergedVars.putAll(ext.initialVariables(ctx))
            val updatedCtx = ExtensionContext(options, options.wildcardSource, mergedVars.toMap())
            currentTemplate = ext.beforeParse(currentTemplate, updatedCtx)
        }
        return currentTemplate to mergedVars
    }

    suspend fun postProcessResult(
        result: ExpansionResult,
        options: ExpansionOptions,
        finalVariables: Map<String, String>
    ): ExpansionResult {
        var current = result
        val ctx = ExtensionContext(options, options.wildcardSource, finalVariables)
        for (ext in options.extensions) {
            current = ext.afterExpand(current, ctx)
        }
        return current
    }
}
