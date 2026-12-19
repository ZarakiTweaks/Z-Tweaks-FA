package com.flagship.animations.adb

import android.content.Context
import android.net.nsd.NsdManager
import android.net.nsd.NsdServiceInfo

class WirelessDiscoveryHelper(
    context: Context,
    private val onPairingServiceResolved: (host: String, port: Int) -> Unit,
    private val onConnectServiceResolved: (host: String, port: Int) -> Unit
) {
    private val nsdManager = context.getSystemService(Context.NSD_SERVICE) as NsdManager
    private var pairingListener: NsdManager.DiscoveryListener? = null
    private var connectListener: NsdManager.DiscoveryListener? = null

    fun startDiscovery() {
        stopDiscovery()

        pairingListener = createListener("_adb-tls-pairing._tcp", onPairingServiceResolved)
        connectListener = createListener("_adb-tls-connect._tcp", onConnectServiceResolved)

        runCatching {
            nsdManager.discoverServices(
                "_adb-tls-pairing._tcp",
                NsdManager.PROTOCOL_DNS_SD,
                pairingListener
            )
        }
        runCatching {
            nsdManager.discoverServices(
                "_adb-tls-connect._tcp",
                NsdManager.PROTOCOL_DNS_SD,
                connectListener
            )
        }
    }

    private fun createListener(
        serviceType: String,
        onResolved: (String, Int) -> Unit
    ): NsdManager.DiscoveryListener {
        return object : NsdManager.DiscoveryListener {
            override fun onDiscoveryStarted(regType: String) {}
            override fun onServiceLost(service: NsdServiceInfo) {}
            override fun onDiscoveryStopped(type: String) {}
            override fun onStartDiscoveryFailed(type: String, errorCode: Int) {}
            override fun onStopDiscoveryFailed(type: String, errorCode: Int) {}

            override fun onServiceFound(service: NsdServiceInfo) {
                @Suppress("DEPRECATION")
                nsdManager.resolveService(service, object : NsdManager.ResolveListener {
                    override fun onResolveFailed(serviceInfo: NsdServiceInfo, errorCode: Int) {}
                    override fun onServiceResolved(resolved: NsdServiceInfo) {
                        val host = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                            resolved.hostAddresses
                                .firstOrNull { it is java.net.Inet4Address && !it.isLoopbackAddress }
                                ?.hostAddress
                                ?: resolved.hostAddresses.firstOrNull()?.hostAddress
                        } else {
                            @Suppress("DEPRECATION")
                            resolved.host?.hostAddress
                        } ?: "127.0.0.1"
                        onResolved(host, resolved.port)
                    }
                })
            }
        }
    }

    fun stopDiscovery() {
        pairingListener?.let { runCatching { nsdManager.stopServiceDiscovery(it) } }
        connectListener?.let { runCatching { nsdManager.stopServiceDiscovery(it) } }
        pairingListener = null
        connectListener = null
    }
}
