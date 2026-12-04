package com.srilakshmikanthanp.clipbird.advertiser.ble

import com.srilakshmikanthanp.clipbird.advertiser.Advertiser

expect class BleAdvertiser : Advertiser {
  override suspend fun advertise()
}
