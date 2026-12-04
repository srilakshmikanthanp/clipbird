package com.srilakshmikanthanp.clipbird.update

import com.srilakshmikanthanp.clipbird.utility.SemanticVersion

interface ClipbirdRelease {
  val version: SemanticVersion
  val assetUrl: String
  val releaseUrl: String
}
