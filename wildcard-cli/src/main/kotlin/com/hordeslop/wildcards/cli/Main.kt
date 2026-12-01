package com.hordeslop.wildcards.cli

import com.hordeslop.wildcards.core.PromptEngine
import kotlinx.coroutines.runBlocking
import kotlin.system.exitProcess

object ExitCodes {
    const val SUCCESS = 0
    const val INVALID_ARGUMENTS = 2
    const val TEMPLATE_OR_DATA_ERROR = 3
    const val IO_ERROR = 4
}

fun main(args: Array<String>) = runBlocking {
    val engine = PromptEngine()
    try {
        val parsedArgs = CliArgParser.parse(args)
        TODO("Build CompositeWildcardSource from wildcardRoots, dispatch to REPL, stdin, or file inputs, and stream formatted results")
    } catch (e: IllegalArgumentException) {
        System.err.println("Argument error: ${e.message}")
        exitProcess(ExitCodes.INVALID_ARGUMENTS)
    }
}
