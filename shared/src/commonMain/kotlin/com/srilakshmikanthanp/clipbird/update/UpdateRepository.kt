package com.srilakshmikanthanp.clipbird.update

import co.touchlab.kermit.Logger
import com.srilakshmikanthanp.clipbird.AppConstants
import com.srilakshmikanthanp.clipbird.utility.SemanticVersion
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.getAndUpdate
import kotlinx.coroutines.flow.map

class UpdateRepository(private val client: ClipbirdReleaseClient) {
  private val logger = Logger.withTag("UpdateRepository")
  private val currentVersion = SemanticVersion.fromString(AppConstants.APP_VERSION)
  private val _state = MutableStateFlow<UpdateState>(UpdateState.Idle)
  val state: StateFlow<UpdateState> = _state

  val availableUpdates: Flow<ClipbirdRelease> = state
    .filterIsInstance<UpdateState.Available>()
    .map { it.release }
    .distinctUntilChanged()

  suspend fun check(): UpdateState {
    if (_state.getAndUpdate { UpdateState.Checking } == UpdateState.Checking) {
      return UpdateState.Checking
    }

    val result = try {
      val latest = client.getLatest()
      if (latest.version > currentVersion) UpdateState.Available(latest) else UpdateState.UpToDate
    } catch (e: CancellationException) {
      _state.value = UpdateState.Idle
      throw e
    } catch (e: Exception) {
      logger.w(e) { "Update check failed" }
      UpdateState.Failed(e)
    }

    _state.value = result
    return result
  }
}
