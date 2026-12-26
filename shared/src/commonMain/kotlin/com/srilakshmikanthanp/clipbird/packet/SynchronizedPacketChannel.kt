package com.srilakshmikanthanp.clipbird.packet

import com.srilakshmikanthanp.clipbird.io.Channel
import com.srilakshmikanthanp.clipbird.io.ProgressListener
import com.srilakshmikanthanp.clipbird.io.write
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.nio.ByteBuffer

class SynchronizedPacketChannel(private val channel: Channel) : PacketChannel {
  private val mutex = Mutex()

  override suspend fun sendPacket(packet: Packet, listener: ProgressListener) = mutex.withLock {
    val encoded = packet.toBytes()
    val buffer = ByteBuffer.allocate(Int.SIZE_BYTES + Int.SIZE_BYTES + encoded.size)
      .putInt(encoded.size)
      .putInt(packet.getType().value)
      .put(encoded)
      .array()
    channel.write(data = buffer, listener = listener)
  }

  override suspend fun nextPacket(): Packet {
    val length = ByteBuffer.wrap(channel.readExactly(Int.SIZE_BYTES)).int
    val type = ByteBuffer.wrap(channel.readExactly(Int.SIZE_BYTES)).int
    val data = channel.readExactly(length)
    return data.toPacket(PacketType.from(type))
  }

  override fun close() = channel.close()
}
