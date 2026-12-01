package com.hordeslop.wildcards.attention

import com.hordeslop.wildcards.core.ExpansionResult
import com.hordeslop.wildcards.core.ExtensionContext
import com.hordeslop.wildcards.core.PromptExtension

class AttentionGrabberExtension(
    private val minWeight: Double = 1.0,
    private val maxWeight: Double = 1.3
) : PromptExtension {
    override val id: String = "com.hordeslop.wildcards.attention"

    override suspend fun afterExpand(result: ExpansionResult, context: ExtensionContext): ExpansionResult {
        TODO("Apply emphasis weights (phrase:weight) to selected phrases post-expansion")
    }
}
