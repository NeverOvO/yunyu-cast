package io.github.jqssun.airplay.discovery

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DiscoveryInterfaceTest {
    @Test fun usbOnlyUsesTheSameTetherInterfacesForMdnsAndSsdp() {
        for (name in listOf("usb0", "rndis1", "ncm12")) {
            assertTrue(allowsDiscoveryInterface(name, usbOnly = true))
        }
        for (name in listOf("wlan0", "eth0", "tun0", "usb", "usb0-extra", "wlan-usb1")) {
            assertFalse(allowsDiscoveryInterface(name, usbOnly = true))
            assertTrue(allowsDiscoveryInterface(name, usbOnly = false))
        }
    }
}
