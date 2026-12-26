package com.srilakshmikanthanp.clipbird.packet.interceptor

import com.srilakshmikanthanp.clipbird.packet.Packet
import com.srilakshmikanthanp.clipbird.packet.PacketChannel

fun interface PacketInterceptor {
  suspend fun intercept(channel: PacketChannel, packet: Packet): Packet?
}
