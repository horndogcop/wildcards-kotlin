package com.hordeslop.wildcards.core.internal.parser

import com.hordeslop.wildcards.core.ExpansionOptions
import com.hordeslop.wildcards.core.SourceRange
import com.hordeslop.wildcards.core.internal.ast.Token
import com.hordeslop.wildcards.core.internal.ast.TokenType

internal class Lexer(
    private val input: String,
    private val options: ExpansionOptions
) {
    private val escapeHandler = EscapeHandler(options)

    fun tokenize(): List<Token> {
        val tokens = mutableListOf<Token>()
        var cursor = 0
        while (cursor < input.length) {
            if (escapeHandler.isEscapePrefix(input, cursor)) {
                val (literal, nextCursor) = escapeHandler.consumeEscapedChar(input, cursor)
                tokens += Token(TokenType.TEXT, literal, SourceRange(cursor, nextCursor))
                cursor = nextCursor
                continue
            }
            val token = matchOperator(cursor) ?: consumeText(cursor)
            tokens += token
            cursor = token.range.endOffset
        }
        tokens += Token(TokenType.EOF, "", SourceRange(input.length, input.length))
        return tokens
    }

    private fun matchOperator(offset: Int): Token? {
        val varPrefix = "$${options.choiceOpen}"
        return when {
            input.startsWith(varPrefix, offset) ->
                Token(TokenType.VAR_OPEN, varPrefix, SourceRange(offset, offset + varPrefix.length))
            input.startsWith(options.choiceOpen, offset) ->
                Token(TokenType.CHOICE_OPEN, options.choiceOpen, SourceRange(offset, offset + options.choiceOpen.length))
            input.startsWith(options.choiceClose, offset) ->
                Token(TokenType.CHOICE_CLOSE, options.choiceClose, SourceRange(offset, offset + options.choiceClose.length))
            input.startsWith(options.wildcardDelimiter, offset) ->
                Token(TokenType.WILDCARD_DELIM, options.wildcardDelimiter, SourceRange(offset, offset + options.wildcardDelimiter.length))
            input.startsWith("::", offset) ->
                Token(TokenType.DOUBLE_COLON, "::", SourceRange(offset, offset + 2))
            input.startsWith("$$", offset) ->
                Token(TokenType.DOUBLE_DOLLAR, "$$", SourceRange(offset, offset + 2))
            input.startsWith("^^", offset) ->
                Token(TokenType.DOUBLE_CARET, "^^", SourceRange(offset, offset + 2))
            input.startsWith("--neg", offset) ->
                Token(TokenType.NEG_DIRECTIVE, "--neg", SourceRange(offset, offset + 5))
            input[offset] == '|' -> Token(TokenType.PIPE, "|", SourceRange(offset, offset + 1))
            input[offset] == '~' -> Token(TokenType.TILDE, "~", SourceRange(offset, offset + 1))
            input[offset] == '@' -> Token(TokenType.AT, "@", SourceRange(offset, offset + 1))
            input[offset] == '^' -> Token(TokenType.CARET, "^", SourceRange(offset, offset + 1))
            input[offset] == '#' -> Token(TokenType.HASH, "#", SourceRange(offset, offset + 1))
            else -> null
        }
    }

    private fun consumeText(start: Int): Token {
        var end = start + 1
        while (end < input.length && !escapeHandler.isEscapePrefix(input, end) && matchOperator(end) == null) {
            end++
        }
        return Token(TokenType.TEXT, input.substring(start, end), SourceRange(start, end))
    }
}
