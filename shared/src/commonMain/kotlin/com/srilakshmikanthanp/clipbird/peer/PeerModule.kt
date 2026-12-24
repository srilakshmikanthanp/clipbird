package com.srilakshmikanthanp.clipbird.peer

import com.srilakshmikanthanp.clipbird.common.HostDeviceProvider
import com.srilakshmikanthanp.clipbird.pairing.bluetooth.BluetoothPairedDeviceService
import kotlinx.coroutines.CoroutineScope
import org.koin.core.annotation.Module
import org.koin.core.annotation.Single

@Module
class PeerModule {
  @Single
  fun connectionArbiter(
    hostDeviceProvider: HostDeviceProvider,
  ): ConnectionArbiter = ConnectionArbiter(hostDeviceProvider)

  @Single
  fun channelHub(
    pairedDeviceService: BluetoothPairedDeviceService,
    arbiter: ConnectionArbiter,
    scope: CoroutineScope,
  ): BluetoothPeerHub = BluetoothPeerHub(pairedDeviceService, arbiter, scope)
}
