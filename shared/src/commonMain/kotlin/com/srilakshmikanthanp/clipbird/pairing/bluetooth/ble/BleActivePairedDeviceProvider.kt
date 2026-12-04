package com.srilakshmikanthanp.clipbird.pairing.bluetooth.ble

import com.srilakshmikanthanp.clipbird.discoverer.DiscoveryEvent.Found
import com.srilakshmikanthanp.clipbird.discoverer.DiscoveryEvent.Lost
import com.srilakshmikanthanp.clipbird.discoverer.Discoverer
import com.srilakshmikanthanp.clipbird.discoverer.ble.BleDiscoveredDevice
import com.srilakshmikanthanp.clipbird.pairing.ActivePairedDeviceProvider
import com.srilakshmikanthanp.clipbird.pairing.bluetooth.BluetoothPairedDevice
import com.srilakshmikanthanp.clipbird.pairing.bluetooth.BluetoothPairedDeviceService
import kotlinx.coroutines.flow.*

class BleActivePairedDeviceProvider(
  discoverer: Discoverer<BleDiscoveredDevice>,
  service: BluetoothPairedDeviceService,
) : ActivePairedDeviceProvider<BluetoothPairedDevice> {
  private val activeDeviceIds: Flow<Set<ULong>> = discoverer.events.scan(emptySet()) { activeDevicesIds, event ->
    when (event) {
      is Found -> activeDevicesIds + event.device.id
      is Lost -> activeDevicesIds - event.device.id
    }
  }

  override val devices: Flow<Collection<BluetoothPairedDevice>> = combine(
    service.getAll(),
    activeDeviceIds
  ) { pairedDevices, activeDevicesIds ->
    pairedDevices.filter { it.id in activeDevicesIds }
  }
}
