package com.hordeslop.wildcards.android

import android.content.res.AssetManager
import com.hordeslop.wildcards.core.WildcardResource
import com.hordeslop.wildcards.core.WildcardSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AssetWildcardSource(
    private val assetManager: AssetManager,
    private val basePath: String = "wildcards",
    override val cacheKey: String = "assets:$basePath"
) : WildcardSource {

    override suspend fun listAll(): List<WildcardResource> = withContext(Dispatchers.IO) {
        TODO("Recursively enumerate AssetManager entries under basePath")
    }

    override suspend fun read(resource: WildcardResource): String = withContext(Dispatchers.IO) {
        TODO("Read asset stream via assetManager.open(resource.id) as UTF-8")
    }
}
