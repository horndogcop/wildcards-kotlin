package com.hordeslop.wildcards.core.internal.eval

internal object ArticleResolver {

    const val ARTICLE_PLACEHOLDER = "\uE000ARTICLE\uE000"

    fun resolveArticlesAndWhitespace(text: String): String {
        TODO("Replace ARTICLE_PLACEHOLDER with 'a' or 'an' based on phonetic rules of the next word, then normalize redundant spaces")
    }

    internal fun chooseArticle(nextWord: String): String {
        TODO("Determine 'a' vs 'an' handling silent 'h' (hour, honest), consonant-sound 'u'/'eu' (unicorn, european), and vowel-sound acronyms")
    }
}
