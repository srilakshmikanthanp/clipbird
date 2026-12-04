package com.srilakshmikanthanp.clipbird.discoverer.ble

import com.srilakshmikanthanp.clipbird.discoverer.Discoverer
import com.srilakshmikanthanp.clipbird.discoverer.DiscoveryEvent
import kotlinx.coroutines.flow.Flow

expect class BleDiscoverer : Discoverer<BleDiscoveredDevice> {
  override val events: Flow<DiscoveryEvent<BleDiscoveredDevice>>
}
