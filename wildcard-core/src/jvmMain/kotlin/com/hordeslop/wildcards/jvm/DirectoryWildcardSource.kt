package com.hordeslop.wildcards.jvm

import com.hordeslop.wildcards.core.WildcardResource
import com.hordeslop.wildcards.core.WildcardSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.nio.file.Path

class DirectoryWildcardSource(
    private val rootPath: Path,
    override val cacheKey: String = "dir:${rootPath.toAbsolutePath().normalize()}"
) : WildcardSource {

    override suspend fun listAll(): List<WildcardResource> = withContext(Dispatchers.IO) {
        TODO("Walk Files.walk(rootPath) for wildcard files and normalize relative paths")
    }

    override suspend fun read(resource: WildcardResource): String = withContext(Dispatchers.IO) {
        TODO("Validate containment via PathSanitizer and read UTF-8 content")
    }
}
