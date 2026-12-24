package com.srilakshmikanthanp.clipbird.packet.interceptor

import co.touchlab.kermit.Logger
import com.srilakshmikanthanp.clipbird.io.Channel
import com.srilakshmikanthanp.clipbird.packet.Packet
import com.srilakshmikanthanp.clipbird.packet.RoutedPacket
import com.srilakshmikanthanp.clipbird.packet.sendPacket
import kotlin.coroutines.cancellation.CancellationException

class PacketReRouter(
  private val channels: () -> List<Channel>,
) : PacketInterceptor {
  override suspend fun intercept(channel: Channel, packet: Packet): Packet {
    if (packet !is RoutedPacket) return packet

    for (other in channels()) {
      if (other !== channel) {
        try {
          other.sendPacket(packet)
        } catch (e: CancellationException) {
          throw e
        } catch (e: Exception) {
          Logger.w("Failed to re-route packet: ${e.message}", e, TAG)
        }
      }
    }

    return packet
  }

  companion object {
    const val TAG = "PacketReRouter"
  }
}
