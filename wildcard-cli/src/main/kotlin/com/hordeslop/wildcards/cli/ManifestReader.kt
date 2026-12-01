package com.hordeslop.wildcards.cli

import com.hordeslop.wildcards.core.TextInput
import com.hordeslop.wildcards.core.TextInputCollection
import java.nio.file.Path

class ManifestTextInputCollection(
    private val manifestPath: Path
) : TextInputCollection {

    override suspend fun list(): List<TextInput> {
        TODO("Parse manifest lines (skipping # comments and blank lines, unquoting paths with spaces, resolving relative to manifestPath.parent)")
    }
}
