package com.srilakshmikanthanp.clipbird.update

import com.srilakshmikanthanp.clipbird.utility.SemanticVersion
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class GitHubAsset(
  val name: String,
  @SerialName("browser_download_url") val browserDownloadUrl: String,
)

@Serializable
internal data class GitHubRelease(
  @SerialName("tag_name") val tagName: String,
  @SerialName("html_url") val htmlUrl: String,
  val assets: List<GitHubAsset> = emptyList(),
) : ClipbirdRelease {
  override val version: SemanticVersion
    get() = SemanticVersion.fromString(tagName)

  override val releaseUrl: String
    get() = htmlUrl

  override val assetUrl: String
    get() = platformAssetExtension
      ?.let { ext -> assets.firstOrNull { it.name.endsWith(ext, ignoreCase = true) } }
      ?.browserDownloadUrl
      ?: htmlUrl
}
