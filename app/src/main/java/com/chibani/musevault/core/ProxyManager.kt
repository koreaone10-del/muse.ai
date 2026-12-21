package com.chibani.musevault.core

import androidx.webkit.ProxyConfig
import androidx.webkit.ProxyController
import androidx.webkit.WebViewFeature
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.InetSocketAddress
import java.net.Socket
import java.net.URL
import java.util.concurrent.Executors

data class ProxyNode(
    val host: String,
    val port: Int,
    val country: String = "US",
    val latencyMs: Long = 9999
)

object ProxyManager {

    private val PROXY_SOURCES = listOf(
        "https://api.proxyscrape.com/v2/?request=displayproxies&protocol=http&timeout=7000&country=US&ssl=all&anonymity=all",
        "https://raw.githubusercontent.com/TheSpeedX/PROXY-List/master/http.txt",
        "https://raw.githubusercontent.com/monosans/proxy-list/main/proxies/http.txt"
    )

    suspend fun fetchAndSelectBestProxy(): ProxyNode? = withContext(Dispatchers.IO) {
        val candidates = mutableListOf<ProxyNode>()

        for (sourceUrl in PROXY_SOURCES) {
            try {
                val conn = URL(sourceUrl).openConnection() as HttpURLConnection
                conn.connectTimeout = 5000
                conn.readTimeout = 5000
                conn.inputStream.bufferedReader().useLines { lines ->
                    lines.take(40).forEach { line ->
                        val parts = line.trim().split(":")
                        if (parts.size == 2) {
                            val port = parts[1].toIntOrNull()
                            if (port != null) {
                                candidates.add(ProxyNode(parts[0], port))
                            }
                        }
                    }
                }
                if (candidates.isNotEmpty()) break
            } catch (_: Exception) {
                continue
            }
        }

        var bestNode: ProxyNode? = null
        for (node in candidates.take(30)) {
            val start = System.currentTimeMillis()
            try {
                Socket().use { socket ->
                    socket.connect(InetSocketAddress(node.host, node.port), 3000)
                }
                val ping = System.currentTimeMillis() - start
                if (bestNode == null || ping < bestNode.latencyMs) {
                    bestNode = node.copy(latencyMs = ping)
                }
                if (ping < 600) break
            } catch (_: Exception) {
            }
        }
        bestNode
    }

    fun applyProxyToWebView(node: ProxyNode, onApplied: (Boolean) -> Unit) {
        if (WebViewFeature.isFeatureSupported(WebViewFeature.PROXY_OVERRIDE)) {
            val proxyConfig = ProxyConfig.Builder()
                .addProxyRule("${node.host}:${node.port}")
                .build()
            ProxyController.getInstance().setProxyOverride(
                proxyConfig,
                Executors.newSingleThreadExecutor()
            ) {
                onApplied(true)
            }
        } else {
            onApplied(false)
        }
    }
}
