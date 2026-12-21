package com.chibani.musedeck

import android.annotation.SuppressLint
import android.os.Bundle
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.appcompat.app.AppCompatActivity
import androidx.webkit.ProfileStore
import androidx.webkit.WebViewCompat
import androidx.webkit.WebViewFeature

class MainActivity : AppCompatActivity() {

    private lateinit var webView: WebView
    // سيتم تمرير معرف الحساب عند اختياره من القائمة، مثلاً: "account_1" أو "account_2"
    private var currentAccountId: String = "account_1"

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        webView = WebView(this)
        setContentView(webView)

        currentAccountId = intent.getStringExtra("ACCOUNT_ID") ?: "account_1"

        setupIsolatedWebView(currentAccountId)
        webView.loadUrl("https://muse.ai")
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun setupIsolatedWebView(profileName: String) {
        val settings = webView.settings
        settings.javaScriptEnabled = true
        settings.domStorageEnabled = true
        settings.databaseEnabled = true
        settings.useWideViewPort = true
        settings.loadWithOverviewMode = true

        // تفعيل عزل الجلسات والكوكيز لكل حساب على حدة
        if (WebViewFeature.isFeatureSupported(WebViewFeature.MULTI_PROFILE)) {
            val profile = ProfileStore.getInstance().getOrCreateProfile(profileName)
            WebViewCompat.setProfile(webView, profileName)
        }

        webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(
                view: WebView?,
                request: WebResourceRequest?
            ): Boolean {
                return false
            }
        }
    }

    // دالة لحقن رسالة Broadcast داخل مربع الدردشة في muse.ai
    fun sendBroadcastMessage(message: String) {
        val safeMessage = message.replace("'", "\\'").replace("\n", "\\n")
        val jsCode = """
            (function() {
                var input = document.querySelector('textarea') || document.querySelector('[contenteditable="true"]');
                if (input) {
                    input.value = '$safeMessage';
                    input.dispatchEvent(new Event('input', { bubbles: true }));
                    return 'OK';
                }
                return 'INPUT_NOT_FOUND';
            })();
        """.trimIndent()
        webView.evaluateJavascript(jsCode, null)
    }

    override fun onBackPressed() {
        if (webView.canGoBack()) {
            webView.goBack()
        } else {
            super.onBackPressed()
        }
    }
}
