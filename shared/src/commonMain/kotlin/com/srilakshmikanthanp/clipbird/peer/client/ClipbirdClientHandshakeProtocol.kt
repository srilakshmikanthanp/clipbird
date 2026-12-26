package com.srilakshmikanthanp.clipbird.peer.client

import com.srilakshmikanthanp.clipbird.common.HostDeviceProvider
import com.srilakshmikanthanp.clipbird.io.Channel
import com.srilakshmikanthanp.clipbird.io.TlsChannel
import com.srilakshmikanthanp.clipbird.packet.SynchronizedPacketChannel
import com.srilakshmikanthanp.clipbird.pairing.PairedDevice
import com.srilakshmikanthanp.clipbird.peer.PeerConnection

class ClipbirdClientHandshakeProtocol(
  private val hostDeviceProvider: HostDeviceProvider,
) {
  suspend fun handshake(channel: Channel, remoteDevice: PairedDevice): PeerConnection {
    val host = hostDeviceProvider.get()
    val secured = TlsChannel.client(channel, host, listOf(remoteDevice.certificate))
    return PeerConnection(remoteDevice, SynchronizedPacketChannel(secured), initiatorId = host.id)
  }
}
