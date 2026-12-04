package com.srilakshmikanthanp.clipbird.ui.about.update

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.srilakshmikanthanp.clipbird.update.UpdateRepository
import com.srilakshmikanthanp.clipbird.update.UpdateState
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class UpdateViewModel(private val repository: UpdateRepository) : ViewModel() {
  val state: StateFlow<UpdateState> = repository.state

  fun checkForUpdates() {
    viewModelScope.launch { repository.check() }
  }
}
