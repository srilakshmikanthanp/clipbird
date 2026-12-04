package com.srilakshmikanthanp.clipbird.update

sealed interface UpdateState {
  data class Available(val release: ClipbirdRelease) : UpdateState
  data class Failed(val error: Exception) : UpdateState
  data object Checking : UpdateState
  data object Idle : UpdateState
  data object UpToDate : UpdateState
}
