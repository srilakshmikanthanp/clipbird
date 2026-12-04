package com.srilakshmikanthanp.clipbird.discoverer.ble

import com.srilakshmikanthanp.clipbird.discoverer.DiscoveredDevice
import kotlinx.serialization.Serializable
import kotlin.uuid.ExperimentalUuidApi

@OptIn(ExperimentalUuidApi::class)
@Serializable
data class BleDiscoveredDevice (
  override val id: ULong,
) : DiscoveredDevice
