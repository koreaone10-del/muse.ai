package com.chibani.musevault.ui

import android.annotation.SuppressLint
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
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
    private lateinit var statusTv: TextView

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        SecurityManager.enableScreenProtection(this)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#0A0E17"))
        }

        // شريط علوي للتحكم السريع
        val topBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(24, 18, 24, 18)
            setBackgroundColor(Color.parseColor("#131B2E"))
        }

        statusTv = TextView(this).apply {
            text = "● جاري الاتصال..."
            textSize = 12f
            setTextColor(Color.parseColor("#00E5FF"))
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        }

        val reloadBtn = createMiniBtn("تحديث", "#1E293B") { webView.reload() }
        val broadcastBtn = createMiniBtn("بث رسالة", "#00E5FF", "#0A0E17") { showBroadcastDialog() }
        val homeBtn = createMiniBtn("الحسابات", "#334155") { finish() }

        topBar.addView(statusTv)
        topBar.addView(broadcastBtn)
        topBar.addView(reloadBtn)
        topBar.addView(homeBtn)

        // متصفح الحساب المعزول
        webView = WebView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        }

        root.addView(topBar)
        root.addView(webView)
        setContentView(root)

        val accountId = intent.getStringExtra("ACCOUNT_ID") ?: "account_default"
        setupIsolatedSession(accountId)

        // تحميل muse.ai فوراً مع فحص البروكسي في الخلفية
        webView.loadUrl("https://muse.ai")
        connectBestProxy()
    }

    private fun connectBestProxy() {
        statusTv.text = "● جاري البحث عن سيرفر US..."
        statusTv.setTextColor(Color.parseColor("#94A3B8"))
        lifecycleScope.launch {
            val bestProxy = ProxyManager.fetchAndSelectBestProxy()
            if (bestProxy != null) {
                ProxyManager.applyProxyToWebView(bestProxy) {
                    runOnUiThread {
                        statusTv.text = "● US ${bestProxy.latencyMs}ms"
                        statusTv.setTextColor(Color.parseColor("#10B981"))
                        webView.reload()
                    }
                }
            } else {
                runOnUiThread {
                    statusTv.text = "● اتصال مباشر"
                    statusTv.setTextColor(Color.parseColor("#F59E0B"))
                }
            }
        }
    }

    private fun showBroadcastDialog() {
        val input = EditText(this).apply {
            hint = "اكتب الرسالة لإرسالها داخل muse.ai..."
            setPadding(32, 32, 32, 32)
        }
        AlertDialog.Builder(this)
            .setTitle("إرسال رسالة سريعة (Broadcast)")
            .setView(input)
            .setPositiveButton("إرسال") { _, _ ->
                val msg = input.text.toString().trim()
                if (msg.isNotEmpty()) injectMessage(msg)
            }
            .setNegativeButton("إلغاء", null)
            .show()
    }

    private fun injectMessage(message: String) {
        val safe = message.replace("\\", "\\\\").replace("'", "\\'").replace("\n", "\\n")
        val js = """
            (function() {
                var el = document.querySelector('textarea') || document.querySelector('[contenteditable="true"]');
                if (el) {
                    el.focus();
                    if (el.tagName === 'TEXTAREA') { el.value = '$safe'; } else { el.innerText = '$safe'; }
                    el.dispatchEvent(new Event('input', { bubbles: true }));
                    return 'OK';
                }
                return 'NOT_FOUND';
            })();
        """.trimIndent()
        webView.evaluateJavascript(js) { res ->
            if (res.contains("NOT_FOUND")) {
                Toast.makeText(this, "افتح مربع الدردشة في muse.ai أولاً", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "تم إدراج الرسالة بنجاح", Toast.LENGTH_SHORT).show()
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
            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean = false
        }
    }

    private fun createMiniBtn(label: String, bgHex: String, textHex: String = "#F8FAFC", onClick: () -> Unit): Button {
        return Button(this).apply {
            text = label
            textSize = 11f
            isAllCaps = false
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor(textHex))
            background = GradientDrawable().apply {
                setColor(Color.parseColor(bgHex))
                cornerRadius = 14f
            }
            val p = LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            p.leftMargin = 10
            layoutParams = p
            setPadding(22, 10, 22, 10)
            setOnClickListener { onClick() }
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (webView.canGoBack()) webView.goBack() else super.onBackPressed()
    }
}
