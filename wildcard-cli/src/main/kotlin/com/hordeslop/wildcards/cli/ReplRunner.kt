package com.hordeslop.wildcards.cli

import com.hordeslop.wildcards.core.ExpansionOptions
import com.hordeslop.wildcards.core.PromptEngine

class ReplRunner(
    private val engine: PromptEngine,
    private var currentOptions: ExpansionOptions,
    private val formatter: OutputFormatter
) {
    suspend fun run() {
        TODO("Interactive REPL loop supporting :help, :wildcards, :mode, :seed, :estimate, :reload, :quit, and literal escaping")
    }
}
