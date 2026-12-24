package com.srilakshmikanthanp.clipbird.peer

import com.srilakshmikanthanp.clipbird.pairing.PairedDevice
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class Transfer(devices: Collection<PairedDevice>) : AutoCloseable {
  private val _states = MutableStateFlow<Map<PairedDevice, TransferState>>(devices.associateWith { TransferState.Progress(0, 0) })
  val states: StateFlow<Map<PairedDevice, TransferState>> = _states.asStateFlow()

  val isActive: Boolean get() = _states.value.values.any { it is TransferState.Progress }

  fun update(device: PairedDevice, state: TransferState) {
    _states.update { it + (device to state) }
  }

  override fun close() {
    _states.update { states ->
      states.mapValues { (_, state) -> if (state is TransferState.Progress) TransferState.Failure() else state }
    }
  }
}
