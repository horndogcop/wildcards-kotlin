package com.hordeslop.wildcards.android

import android.content.Context
import android.net.Uri
import com.hordeslop.wildcards.core.WildcardResource
import com.hordeslop.wildcards.core.WildcardSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class DocumentTreeWildcardSource(
    context: Context,
    private val treeUri: Uri,
    override val cacheKey: String = "saf:$treeUri"
) : WildcardSource {

    private val appContext = context.applicationContext

    override suspend fun listAll(): List<WildcardResource> = withContext(Dispatchers.IO) {
        TODO("Traverse DocumentFile.fromTreeUri(appContext, treeUri) recursively without assuming filesystem paths")
    }

    override suspend fun read(resource: WildcardResource): String = withContext(Dispatchers.IO) {
        TODO("Open InputStream via appContext.contentResolver.openInputStream(Uri.parse(resource.id)) and decode UTF-8")
    }
}
