package com.hordeslop.wildcards.core.internal.data

internal object GlobMatcher {

    fun containsGlobMeta(pattern: String): Boolean =
        pattern.any { it == '*' || it == '?' || it == '[' }

    fun matches(pattern: String, logicalPath: String, ignoreCase: Boolean = true): Boolean {
        TODO("Pure-Kotlin glob matcher supporting *, **, ?, and [a-z] ranges over normalized logical paths")
    }

    fun filterAndSort(
        pattern: String,
        availableKeys: Collection<String>,
        ignoreCase: Boolean = true
    ): List<String> =
        availableKeys
            .filter { matches(pattern, it, ignoreCase) }
            .sorted()
}
