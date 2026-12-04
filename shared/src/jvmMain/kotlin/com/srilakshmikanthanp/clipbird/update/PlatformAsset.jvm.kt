package com.srilakshmikanthanp.clipbird.update

internal actual val platformAssetExtension: String? = System.getProperty("os.name").lowercase().let {
  when {
    it.startsWith("linux") -> ".deb"
    it.startsWith("windows") -> ".msi"
    it.startsWith("mac") -> ".dmg"
    else -> null
  }
}
