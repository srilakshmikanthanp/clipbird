package com.srilakshmikanthanp.clipbird.discoverer

import kotlinx.coroutines.flow.Flow

interface Discoverer<T: DiscoveredDevice> {
  val events: Flow<DiscoveryEvent<T>>
}
