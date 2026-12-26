package com.example.gameapp.system

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import com.example.gameapp.data.NetworkStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * BroadcastReceiver that monitors network connectivity state updates
 * and notifies the UI layer via [networkStatus].
 */
class NetworkStatusReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        val status = queryCurrentStatus(context, justChanged = true)
        _networkStatus.value = status
    }

    companion object {
        const val ACTION_NETWORK_STATE_REFRESH = "com.example.gameapp.ACTION_NETWORK_STATE_REFRESH"

        private val _networkStatus = MutableStateFlow(NetworkStatus())
        val networkStatus: StateFlow<NetworkStatus> = _networkStatus.asStateFlow()

        private var networkCallback: ConnectivityManager.NetworkCallback? = null

        fun queryCurrentStatus(context: Context, justChanged: Boolean = false): NetworkStatus {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
                ?: return NetworkStatus(isConnected = false, transportLabel = "無法取得網路資訊", justChanged = justChanged)
            val activeNetwork = cm.activeNetwork
            val caps = cm.getNetworkCapabilities(activeNetwork)
            if (caps == null || !caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)) {
                return NetworkStatus(isConnected = false, transportLabel = "目前無網路連線", justChanged = justChanged)
            }
            val label = when {
                caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Wi-Fi 已連線"
                caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "行動網路已連線"
                caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "乙太網路已連線"
                else -> "網路已連線"
            }
            return NetworkStatus(isConnected = true, transportLabel = label, justChanged = justChanged)
        }

        fun startMonitoring(context: Context) {
            val appContext = context.applicationContext
            _networkStatus.value = queryCurrentStatus(appContext, justChanged = false)

            val cm = appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return
            if (networkCallback != null) return

            val callback = object : ConnectivityManager.NetworkCallback() {
                override fun onAvailable(network: Network) {
                    appContext.sendBroadcast(
                        Intent(ACTION_NETWORK_STATE_REFRESH).setPackage(appContext.packageName)
                    )
                }

                override fun onLost(network: Network) {
                    _networkStatus.value = NetworkStatus(
                        isConnected = false,
                        transportLabel = "網路已中斷，請檢查連線狀態",
                        justChanged = true
                    )
                }

                override fun onCapabilitiesChanged(network: Network, networkCapabilities: NetworkCapabilities) {
                    _networkStatus.value = queryCurrentStatus(appContext, justChanged = false)
                }
            }
            networkCallback = callback
            val request = NetworkRequest.Builder()
                .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                .build()
            cm.registerNetworkCallback(request, callback)
        }

        fun stopMonitoring(context: Context) {
            val cm = context.applicationContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            networkCallback?.let { cb ->
                runCatching { cm?.unregisterNetworkCallback(cb) }
            }
            networkCallback = null
        }

        fun dismissChangeAlert() {
            _networkStatus.value = _networkStatus.value.copy(justChanged = false)
        }
    }
}
