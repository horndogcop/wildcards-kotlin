package com.hordeslop.wildcards.android

import com.hordeslop.wildcards.core.WildcardResource
import com.hordeslop.wildcards.core.WildcardSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

class AppDirectoryWildcardSource(
    private val rootDir: File,
    override val cacheKey: String = "appdir:${rootDir.canonicalPath}"
) : WildcardSource {

    override suspend fun listAll(): List<WildcardResource> = withContext(Dispatchers.IO) {
        TODO("Walk rootDir for .txt/.json/.yaml/.yml files and map to BasicWildcardResource")
    }

    override suspend fun read(resource: WildcardResource): String = withContext(Dispatchers.IO) {
        TODO("Resolve contained file via PathSanitizer and read UTF-8 text")
    }
}
