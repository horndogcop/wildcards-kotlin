package com.hordeslop.wildcards.jvmcommon

import com.hordeslop.wildcards.core.WildcardResource
import com.hordeslop.wildcards.core.WildcardSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

class ZipWildcardSource(
    private val zipFile: File,
    override val cacheKey: String = "zip:${zipFile.canonicalPath}"
) : WildcardSource {

    override suspend fun listAll(): List<WildcardResource> = withContext(Dispatchers.IO) {
        TODO("Inspect ZipFile entries, filter supported extensions (.txt, .json, .yaml, .yml), sanitize paths, and strip extensions for logicalPath")
    }

    override suspend fun read(resource: WildcardResource): String = withContext(Dispatchers.IO) {
        TODO("Open ZipFile, locate entry by resource.id, enforce PathSanitizer, and decode UTF-8 text")
    }
}
