package com.srilakshmikanthanp.clipbird.peer

import com.srilakshmikanthanp.clipbird.packet.PacketChannel
import com.srilakshmikanthanp.clipbird.pairing.PairedDevice

open class PeerConnection(
  val device: PairedDevice,
  val channel: PacketChannel,
  val initiatorId: ULong,
) : AutoCloseable {
  fun replaces(present: PeerConnection?): Boolean {
    return present == null || initiatorId >= present.initiatorId
  }

  override fun close() {
    channel.close()
  }
}
