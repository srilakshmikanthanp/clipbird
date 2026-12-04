package com.srilakshmikanthanp.clipbird.discoverer

import android.content.Context
import com.srilakshmikanthanp.clipbird.common.BluetoothConstants
import com.srilakshmikanthanp.clipbird.discoverer.ble.BleDiscoverer
import org.koin.core.annotation.Module
import org.koin.core.annotation.Single
import kotlin.time.Duration.Companion.seconds
import kotlin.uuid.ExperimentalUuidApi

@Module
class DiscovererModule {
  @OptIn(ExperimentalUuidApi::class)
  @Single
  fun bleDiscoverer(context: Context): BleDiscoverer = BleDiscoverer(
    context = context,
    serviceUuid = BluetoothConstants.clipbirdServiceUuid,
    deviceTimeout = 30.seconds,
  )
}
