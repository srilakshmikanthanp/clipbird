package com.srilakshmikanthanp.clipbird.advertiser

import com.srilakshmikanthanp.clipbird.advertiser.ble.BleAdvertiser
import com.srilakshmikanthanp.clipbird.common.BluetoothConstants
import com.srilakshmikanthanp.clipbird.common.HostDeviceProvider
import org.koin.core.annotation.Module
import org.koin.core.annotation.Single
import kotlin.uuid.ExperimentalUuidApi

@Module
class AdvertiserModule {
  @OptIn(ExperimentalUuidApi::class)
  @Single
  fun bleAdvertiser(hostDeviceProvider: HostDeviceProvider): BleAdvertiser = BleAdvertiser(
    BluetoothConstants.clipbirdServiceUuid,
    hostDeviceProvider
  )

  @Single
  fun advertiser(bleAdvertiser: BleAdvertiser): Advertiser = RetryingAdvertiser(bleAdvertiser)
}
