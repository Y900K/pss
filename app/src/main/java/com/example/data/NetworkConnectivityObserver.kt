package com.example.data

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class NetworkStatus(
    val isOnline: Boolean = true,
    val hasValidatedInternet: Boolean = true,
    val transportLabel: String = "Online"
)

/**
 * Live Android ConnectivityManager observer.
 * Tracks Wi-Fi / Mobile / Offline state without polling so UI banners, Cloud Sync,
 * and Dual-AI calls fail fast or pause gracefully when the phone loses reception.
 */
class NetworkConnectivityObserver(context: Context) {
    private val appContext = context.applicationContext
    private val connectivityManager: ConnectivityManager? =
        runCatching { appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager }
            .getOrNull()

    private val _status = MutableStateFlow(snapshotCurrentStatus())
    val status: StateFlow<NetworkStatus> = _status.asStateFlow()

    private var registered = false

    private val callback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            _status.value = snapshotCurrentStatus()
        }

        override fun onLost(network: Network) {
            _status.value = snapshotCurrentStatus()
        }

        override fun onCapabilitiesChanged(network: Network, networkCapabilities: NetworkCapabilities) {
            _status.value = evaluateCapabilities(networkCapabilities)
        }
    }

    fun start() {
        if (registered) return
        val cm = connectivityManager ?: return
        runCatching {
            cm.registerDefaultNetworkCallback(callback)
            registered = true
            _status.value = snapshotCurrentStatus()
        }
    }

    fun stop() {
        if (!registered) return
        val cm = connectivityManager ?: return
        runCatching {
            cm.unregisterNetworkCallback(callback)
            registered = false
        }
    }

    fun refreshNow(): NetworkStatus {
        val current = snapshotCurrentStatus()
        _status.value = current
        return current
    }

    private fun snapshotCurrentStatus(): NetworkStatus {
        val cm = connectivityManager ?: return NetworkStatus(isOnline = true, hasValidatedInternet = true, transportLabel = "Online")
        val activeNetwork = runCatching { cm.activeNetwork }.getOrNull()
            ?: return NetworkStatus(isOnline = false, hasValidatedInternet = false, transportLabel = "Offline")
        val caps = runCatching { cm.getNetworkCapabilities(activeNetwork) }.getOrNull()
            ?: return NetworkStatus(isOnline = false, hasValidatedInternet = false, transportLabel = "Offline")
        return evaluateCapabilities(caps)
    }

    private fun evaluateCapabilities(caps: NetworkCapabilities): NetworkStatus {
        val hasInternet = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        val validated = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
        val transport = when {
            !hasInternet -> "Offline"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Wi-Fi"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "Mobile Data"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "Ethernet"
            else -> "Online"
        }
        return NetworkStatus(
            isOnline = hasInternet,
            hasValidatedInternet = hasInternet && validated,
            transportLabel = transport
        )
    }
}
