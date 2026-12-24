package com.srilakshmikanthanp.clipbird.peer

import com.srilakshmikanthanp.clipbird.io.Channel
import com.srilakshmikanthanp.clipbird.pairing.PairedDevice

open class PeerConnection(
  val device: PairedDevice,
  val channel: Channel,
  val initiatorId: ULong,
) : AutoCloseable {
  override fun close() {
    channel.close()
  }
}
