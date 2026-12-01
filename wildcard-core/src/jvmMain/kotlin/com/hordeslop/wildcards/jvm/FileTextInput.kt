package com.hordeslop.wildcards.jvm

import com.hordeslop.wildcards.core.TextInput
import com.hordeslop.wildcards.core.TextInputCollection
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.nio.file.Files
import java.nio.file.Path

class SingleFileTextInput(
    private val filePath: Path
) : TextInput {
    override val id: String = filePath.toAbsolutePath().normalize().toString()
    override val displayName: String = filePath.fileName.toString()

    override suspend fun readText(): String = withContext(Dispatchers.IO) {
        Files.readString(filePath, Charsets.UTF_8)
    }
}

class LineByLineTextInputCollection(
    private val filePath: Path
) : TextInputCollection {

    override suspend fun list(): List<TextInput> = withContext(Dispatchers.IO) {
        TODO("Read filePath lines, skip blank lines, and wrap each physical line as a TextInput")
    }
}
