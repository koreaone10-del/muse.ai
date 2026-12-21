package com.chibani.musevault.vpn

import android.content.Intent
import android.net.VpnService
import android.os.ParcelFileDescriptor

class UsVpnService : VpnService() {

    private var vpnInterface: ParcelFileDescriptor? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startUsTunnel()
        return START_STICKY
    }

    private fun startUsTunnel() {
        try {
            val builder = Builder()
                .setSession("MuseVault US Shield")
                .addAddress("10.0.0.2", 32)
                .addDnsServer("1.1.1.1")
                .addDnsServer("8.8.8.8")
                .addRoute("0.0.0.0", 0)
                // تفعيل الـ VPN على تطبيق MuseVault فقط لتوفير البطارية والسرعة
                .addAllowedApplication(packageName)

            vpnInterface = builder.establish()
            // هنا يتم ربط الـ FileDescriptor مع نواة sing-box / tun2socks وتمرير بروكسي ProxyManager
        } catch (e: Exception) {
            stopSelf()
        }
    }

    override fun onDestroy() {
        vpnInterface?.close()
        vpnInterface = null
        super.onDestroy()
    }
}
