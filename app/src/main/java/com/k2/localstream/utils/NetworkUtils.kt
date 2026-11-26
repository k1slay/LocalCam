package com.k2.localstream.utils

import android.content.Context
import android.net.ConnectivityManager
import java.net.Inet4Address

fun getLocalIpAddress(context: Context): String? {
    val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    val activeNetwork = connectivityManager.activeNetwork ?: return null
    val linkProperties = connectivityManager.getLinkProperties(activeNetwork) ?: return null

    for (linkAddress in linkProperties.linkAddresses) {
        val address = linkAddress.address
        // Filter for IPv4 and ignore loopback (127.0.0.1)
        if (address is Inet4Address && !address.isLoopbackAddress) {
            return address.hostAddress
        }
    }
    return null
}

fun Context.readAssetAsString(fileName: String): String {
    return assets.open(fileName).bufferedReader().use { it.readText() }
}
