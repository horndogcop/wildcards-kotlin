package com.hordeslop.wildcards.cli

import com.hordeslop.wildcards.core.ExpansionResult
import kotlinx.serialization.Serializable

@Serializable
data class ResourceDto(
    val id: String,
    val logicalPath: String,
    val format: String
)

@Serializable
data class DiagnosticDto(
    val severity: String,
    val code: String,
    val message: String,
    val startOffset: Int? = null,
    val endOffset: Int? = null
)

@Serializable
data class ExpansionRecordDto(
    val inputId: String,
    val resolvedText: String,
    val resolvedNegativeText: String? = null,
    val originalTemplate: String,
    val profile: String,
    val libraryVersion: String,
    val resourcesUsed: List<ResourceDto>,
    val warnings: List<DiagnosticDto>
) {
    companion object {
        fun fromResult(inputId: String, result: ExpansionResult): ExpansionRecordDto =
            ExpansionRecordDto(
                inputId = inputId,
                resolvedText = result.resolvedText,
                resolvedNegativeText = result.resolvedNegativeText,
                originalTemplate = result.originalTemplate,
                profile = result.profile.name,
                libraryVersion = result.libraryVersion,
                resourcesUsed = result.resourcesUsed.map {
                    ResourceDto(it.id, it.logicalPath, it.format.name)
                },
                warnings = result.warnings.map {
                    DiagnosticDto(
                        severity = it.severity.name,
                        code = it.code.name,
                        message = it.message,
                        startOffset = it.range?.startOffset,
                        endOffset = it.range?.endOffset
                    )
                }
            )
    }
}
