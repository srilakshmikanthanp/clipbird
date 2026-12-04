package com.srilakshmikanthanp.clipbird.update

interface ClipbirdReleaseClient {
  suspend fun getLatest(): ClipbirdRelease
}
