package com.srilakshmikanthanp.clipbird.packet

import com.srilakshmikanthanp.clipbird.packet.interceptor.PacketInterceptor
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

fun PacketChannel.readPackets(
  interceptor: PacketInterceptor
): Flow<Packet> = flow {
  while (true) {
    val packet = interceptor.intercept(this@readPackets, nextPacket())
    if (packet != null) {
      emit(packet)
    }
  }
}
