package com.srilakshmikanthanp.clipbird.packet

import com.srilakshmikanthanp.clipbird.io.ProgressListener

interface PacketChannel : AutoCloseable {
  suspend fun sendPacket(packet: Packet, listener: ProgressListener = ProgressListener.NO_OP)
  suspend fun nextPacket(): Packet
}
