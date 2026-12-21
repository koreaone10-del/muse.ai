package com.chibani.musevault.ui

import android.annotation.SuppressLint
import android.os.Bundle
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.webkit.ProfileStore
import androidx.webkit.WebViewCompat
import androidx.webkit.WebViewFeature
import com.chibani.musevault.core.ProxyManager
import com.chibani.musevault.core.SecurityManager
import kotlinx.coroutines.launch

class AccountWebActivity : AppCompatActivity() {

    private lateinit var webView: WebView

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        SecurityManager.enableScreenProtection(this)

        webView = WebView(this)
        setContentView(webView)

        val accountId = intent.getStringExtra("ACCOUNT_ID") ?: "account_default"
        setupIsolatedSession(accountId)

        lifecycleScope.launch {
            val bestProxy = ProxyManager.fetchAndSelectBestProxy()
            if (bestProxy != null) {
                ProxyManager.applyProxyToWebView(bestProxy) {
                    runOnUiThread {
                        Toast.makeText(
                            this@AccountWebActivity,
                            "تم الاتصال بسيرفر US (${bestProxy.latencyMs}ms)",
                            Toast.LENGTH_SHORT
                        ).show()
                        webView.loadUrl("https://muse.ai")
                    }
                }
            } else {
                runOnUiThread {
                    Toast.makeText(
                        this@AccountWebActivity,
                        "اتصال مباشر (لم يُعثر على بروكسي سريع)",
                        Toast.LENGTH_SHORT
                    ).show()
                    webView.loadUrl("https://muse.ai")
                }
            }
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun setupIsolatedSession(profileId: String) {
        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            databaseEnabled = true
            useWideViewPort = true
            loadWithOverviewMode = true
        }

        if (WebViewFeature.isFeatureSupported(WebViewFeature.MULTI_PROFILE)) {
            ProfileStore.getInstance().getOrCreateProfile(profileId)
            WebViewCompat.setProfile(webView, profileId)
        }

        webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(
                view: WebView?,
                request: WebResourceRequest?
            ): Boolean = false
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (webView.canGoBack()) {
            webView.goBack()
        } else {
            super.onBackPressed()
        }
    }
}
