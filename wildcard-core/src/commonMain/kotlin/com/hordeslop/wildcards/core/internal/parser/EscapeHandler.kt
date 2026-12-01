package com.hordeslop.wildcards.core.internal.parser

import com.hordeslop.wildcards.core.ExpansionOptions

internal class EscapeHandler(private val options: ExpansionOptions) {

    fun isEscapePrefix(input: String, index: Int): Boolean {
        if (input.getOrNull(index) != '\\' || index + 1 >= input.length) return false
        val rest = input.substring(index + 1)
        return rest.startsWith(options.choiceOpen) ||
            rest.startsWith(options.choiceClose) ||
            rest.startsWith(options.wildcardDelimiter) ||
            rest.startsWith("|") ||
            rest.startsWith("::") ||
            rest.startsWith("$$") ||
            rest.startsWith("$") ||
            rest.startsWith("#") ||
            rest.startsWith("\\")
    }

    fun consumeEscapedChar(input: String, index: Int): Pair<String, Int> {
        val next = input[index + 1].toString()
        return next to (index + 2)
    }
}
