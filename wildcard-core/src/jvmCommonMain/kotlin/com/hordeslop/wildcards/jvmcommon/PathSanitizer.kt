package com.hordeslop.wildcards.jvmcommon

import com.hordeslop.wildcards.core.Diagnostic
import com.hordeslop.wildcards.core.DiagnosticCode
import com.hordeslop.wildcards.core.DiagnosticSeverity
import com.hordeslop.wildcards.core.PromptExpansionException
import java.io.File

object PathSanitizer {

    fun normalizeLogicalPath(rawPath: String): String {
        val cleaned = rawPath.replace('\\', '/').trim('/')
        val segments = cleaned.split('/')
        if (segments.any { it == ".." || it == "." || it.isEmpty() }) {
            throw PromptExpansionException(
                listOf(
                    Diagnostic(
                        DiagnosticSeverity.ERROR,
                        DiagnosticCode.SOURCE_IO_ERROR,
                        "Invalid or escaping wildcard path: '$rawPath'"
                    )
                )
            )
        }
        return segments.joinToString("/")
    }

    fun resolveContainedFile(rootDir: File, relativePath: String): File {
        val canonicalRoot = rootDir.canonicalFile
        val target = File(canonicalRoot, relativePath).canonicalFile
        val rootPrefix = canonicalRoot.path + File.separator
        if (target.path != canonicalRoot.path && !target.path.startsWith(rootPrefix)) {
            throw PromptExpansionException(
                listOf(
                    Diagnostic(
                        DiagnosticSeverity.ERROR,
                        DiagnosticCode.SOURCE_IO_ERROR,
                        "Path escapes configured root: '$relativePath'"
                    )
                )
            )
        }
        return target
    }
}
