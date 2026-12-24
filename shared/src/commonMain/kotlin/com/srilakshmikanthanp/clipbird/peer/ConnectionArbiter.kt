package com.srilakshmikanthanp.clipbird.peer

import com.srilakshmikanthanp.clipbird.common.HostDeviceProvider

class ConnectionArbiter(private val hostDeviceProvider: HostDeviceProvider) {
  suspend fun shouldReplace(present: PeerConnection, incoming: PeerConnection): Boolean {
    return incoming.initiatorId == present.initiatorId || incoming.initiatorId == maxOf(hostDeviceProvider.get().id, incoming.device.id)
  }
}
