package com.srilakshmikanthanp.clipbird.peer

import com.srilakshmikanthanp.clipbird.io.Channel
import com.srilakshmikanthanp.clipbird.pairing.PairedDevice

open class PeerConnection(
  val device: PairedDevice,
  val channel: Channel,
  val initiatorId: ULong,
) : AutoCloseable {
  fun replaces(present: PeerConnection?): Boolean {
    return present == null || initiatorId >= present.initiatorId
  }

  override fun close() {
    channel.close()
  }
}
