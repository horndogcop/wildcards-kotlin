package com.hordeslop.wildcards.core.internal.eval

import com.hordeslop.wildcards.core.internal.ast.ChoiceOption
import com.hordeslop.wildcards.core.internal.ast.MultiSelectSpec
import kotlin.random.Random

internal object MultiSelectSampler {

    fun sampleRandom(
        candidates: List<ChoiceOption>,
        spec: MultiSelectSpec,
        random: Random
    ): List<ChoiceOption> {
        TODO("Select k in minCount..maxCount distinct candidates without replacement using weighted sampling")
    }

    fun countCombinatorial(
        candidateCount: Int,
        spec: MultiSelectSpec,
        preserveOrder: Boolean,
        clampOversized: Boolean
    ): Long {
        TODO("Compute overflow-safe C(n, k) or P(n, k) sum across k in minCount..maxCount")
    }

    fun selectCombinatorialAt(
        candidates: List<ChoiceOption>,
        spec: MultiSelectSpec,
        index: Long,
        preserveOrder: Boolean,
        clampOversized: Boolean
    ): List<ChoiceOption> {
        TODO("Unrank the index-th combination or permutation across k in minCount..maxCount")
    }
}
