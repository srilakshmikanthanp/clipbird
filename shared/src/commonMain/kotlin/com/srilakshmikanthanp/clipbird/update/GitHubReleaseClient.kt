package com.srilakshmikanthanp.clipbird.update

import com.srilakshmikanthanp.clipbird.common.use
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.net.HttpURLConnection
import java.net.URI

class GitHubReleaseClient(private val latestReleaseUrl: String) : ClipbirdReleaseClient {
  private val json = Json { ignoreUnknownKeys = true }

  override suspend fun getLatest(): ClipbirdRelease = withContext(Dispatchers.IO) {
    val connection = URI(latestReleaseUrl).toURL().openConnection() as HttpURLConnection
    connection.connectTimeout = TIMEOUT_MS
    connection.readTimeout = TIMEOUT_MS
    val body = connection.use { it.inputStream.bufferedReader().use { reader -> reader.readText() } }
    json.decodeFromString(GitHubRelease.serializer(), body)
  }

  private companion object {
    const val TIMEOUT_MS = 15_000
  }
}
