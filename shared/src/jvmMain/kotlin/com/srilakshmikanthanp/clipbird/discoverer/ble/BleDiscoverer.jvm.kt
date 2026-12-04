package com.srilakshmikanthanp.clipbird.discoverer.ble

import co.touchlab.kermit.Logger
import com.srilakshmikanthanp.clipbird.ffi.discoverer.ble.BleDiscovererListener
import com.srilakshmikanthanp.clipbird.discoverer.Discoverer
import com.srilakshmikanthanp.clipbird.discoverer.DiscoveryEvent
import com.srilakshmikanthanp.clipbird.discoverer.DiscoveryEvent.Found
import com.srilakshmikanthanp.clipbird.discoverer.DiscoveryEvent.Lost
import com.srilakshmikanthanp.clipbird.discoverer.DiscoveryException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.launch
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
actual class BleDiscoverer(
  private val serviceUuid: Uuid,
  private val deviceTimeout: Duration,
) : Discoverer<BleDiscoveredDevice> {
  actual override val events: Flow<DiscoveryEvent<BleDiscoveredDevice>> = channelFlow {
    val devices = mutableMapOf<ULong, SeenDevice>()
    val channel = Channel<Message>(64)

    val handleDeviceFound = suspend { device: BleDiscoveredDevice ->
      Logger.i (tag = TAG) { "Found device via Discovery: $device" }
      val now = System.currentTimeMillis()
      if (device.id !in devices) send(Found(device))
      devices[device.id] = SeenDevice(device, now)
    }

    val handleCleanUp = suspend {
      val cutoff = System.currentTimeMillis() - deviceTimeout.inWholeMilliseconds
      val lost = devices.values.filter { it.lastSeen < cutoff }.map { it.device }

      lost.forEach { device ->
        Logger.i (tag = TAG) { "Device lost via Discovery: $device" }
        devices.remove(device.id)
        send(Lost(device))
      }
    }

    val listener = object : BleDiscovererListener {
      override fun onDeviceDiscovered(deviceId: Long) {
        channel.trySend(Message.DeviceFound(BleDiscoveredDevice(deviceId.toULong())))
      }

      override fun onDiscoveryFailed(code: Int, reason: String) {
        close(DiscoveryException("BLE discovery failed (code=$code): $reason"))
      }

      override fun onDiscoveryStopped() {
        close(DiscoveryException("BLE discovery stopped unexpectedly"))
      }

      override fun onDiscoveryStarted() {}
    }

    NativeBleDiscoverer(serviceUuid, listener).use { nativeDiscoverer ->
      val cleaningJob = launch {
        while (true) {
          channel.send(Message.CleanUp)
          delay(1000.milliseconds)
        }
      }

      val processingJob = launch {
        for (message in channel) {
          when (message) {
            is Message.DeviceFound -> handleDeviceFound(message.device)
            is Message.CleanUp -> handleCleanUp()
          }
        }
      }

      nativeDiscoverer.start()

      awaitClose {
        cleaningJob.cancel()
        processingJob.cancel()
        runCatching { nativeDiscoverer.stop() }
      }
    }
  }

  private sealed interface Message {
    data class DeviceFound(val device: BleDiscoveredDevice) : Message
    data object CleanUp : Message
  }

  private data class SeenDevice(
    val device: BleDiscoveredDevice,
    val lastSeen: Long
  )

  companion object {
    private const val TAG = "BleDiscoverer.jvm"
  }
}
