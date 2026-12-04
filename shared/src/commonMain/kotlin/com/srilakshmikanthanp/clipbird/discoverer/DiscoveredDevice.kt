package com.srilakshmikanthanp.clipbird.discoverer

import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
interface DiscoveredDevice {
  val id: ULong
}
