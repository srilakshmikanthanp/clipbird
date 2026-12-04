package com.srilakshmikanthanp.clipbird.discoverer

sealed interface DiscoveryEvent<T: DiscoveredDevice> {
  data class Found<T: DiscoveredDevice>(val device: T) : DiscoveryEvent<T>
  data class Lost<T: DiscoveredDevice>(val device: T) : DiscoveryEvent<T>
}
