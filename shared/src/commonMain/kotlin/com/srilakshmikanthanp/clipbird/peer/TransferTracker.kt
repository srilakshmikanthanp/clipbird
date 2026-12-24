package com.srilakshmikanthanp.clipbird.peer

import com.srilakshmikanthanp.clipbird.pairing.PairedDevice
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

@OptIn(ExperimentalCoroutinesApi::class)
class TransferTracker(scope: CoroutineScope) {
  private val transfers = MutableStateFlow<List<Transfer>>(emptyList())

  val deviceTransfers: StateFlow<Map<PairedDevice, TransferState>> = transfers.flatMapLatest { transfers ->
    combine(transfers.map { it.states }) { it.reduce { all, next -> all + next } }
  }.stateIn(
    scope,
    SharingStarted.Eagerly,
    emptyMap()
  )

  val isActive: StateFlow<Boolean> = transfers.flatMapLatest { transfers ->
    combine(transfers.map { it.states }) { transfers.any { it.isActive } }
  }.stateIn(
    scope,
    SharingStarted.Eagerly,
    false
  )

  fun begin(devices: Collection<PairedDevice>): Transfer {
    val transfer = Transfer(devices)
    transfers.update { transfers -> transfers.filter { it.isActive } + transfer }
    return transfer
  }
}
