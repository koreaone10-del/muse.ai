package com.chibani.musevault

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.VpnService
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.chibani.musevault.core.ProxyManager
import com.chibani.musevault.core.SecurityManager
import com.chibani.musevault.ui.AccountWebActivity
import com.chibani.musevault.vpn.UsVpnService
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

class MainActivity : AppCompatActivity() {

    private lateinit var accountsContainer: LinearLayout
    private lateinit var vpnStatusText: TextView
    private lateinit var proxyStatusText: TextView

    private val vpnPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            startService(Intent(this, UsVpnService::class.java))
            vpnStatusText.text = "● VPN الأمريكي نشط (US Tunnel)"
            vpnStatusText.setTextColor(Color.parseColor("#10B981"))
        } else {
            vpnStatusText.text = "● تم رفض إذن الـ VPN"
            vpnStatusText.setTextColor(Color.parseColor("#F59E0B"))
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        SecurityManager.enableScreenProtection(this)

        buildLuxuryDashboard()

        // تفعيل طبقة القفل البيومتري عند الدخول
        SecurityManager.authenticateUser(
            activity = this,
            onSuccess = {
                refreshAccountsList()
                autoStartShield()
            },
            onError = { err ->
                Toast.makeText(this, "تم إلغاء التحقق: $err", Toast.LENGTH_LONG).show()
                finish()
            }
        )
    }

    private fun autoStartShield() {
        // 1. طلب تشغيل نفق الـ VPN تلقائياً
        val vpnIntent = VpnService.prepare(this)
        if (vpnIntent != null) {
            vpnPermissionLauncher.launch(vpnIntent)
        } else {
            startService(Intent(this, UsVpnService::class.java))
            vpnStatusText.text = "● VPN الأمريكي نشط (US Tunnel)"
            vpnStatusText.setTextColor(Color.parseColor("#10B981"))
        }

        // 2. تحديث أسرع بروكسي أمريكي في الخلفية
        updateProxyNode()
    }

    private fun updateProxyNode() {
        proxyStatusText.text = "جاري البحث عن أسرع سيرفر US..."
        proxyStatusText.setTextColor(Color.parseColor("#94A3B8"))
        lifecycleScope.launch {
            val best = ProxyManager.fetchAndSelectBestProxy()
            if (best != null) {
                proxyStatusText.text = "البروكسي: ${best.host}:${best.port} (${best.latencyMs}ms)"
                proxyStatusText.setTextColor(Color.parseColor("#00E5FF"))
            } else {
                proxyStatusText.text = "البروكسي: اتصال مباشر (لا يوجد بروكسي متاح حالياً)"
                proxyStatusText.setTextColor(Color.parseColor("#F59E0B"))
            }
        }
    }

    private fun buildLuxuryDashboard() {
        val root = ScrollView(this).apply {
            setBackgroundColor(Color.parseColor("#0A0E17"))
        }

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 64, 48, 64)
        }

        // الشعار والعنوان
        val title = TextView(this).apply {
            text = "MUSEVAULT"
            textSize = 28f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor("#F8FAFC"))
            letterSpacing = 0.15f
        }
        val subtitle = TextView(this).apply {
            text = "خزنة الحسابات المعزولة • حماية متعددة الطبقات"
            textSize = 13f
            setTextColor(Color.parseColor("#64748B"))
            setPadding(0, 8, 0, 40)
        }
        layout.addView(title)
        layout.addView(subtitle)

        // بطاقة الحماية والشبكة (VPN & Proxy Card)
        val shieldCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 36, 40, 36)
            background = createCardDrawable("#131B2E", "#1E293B")
        }

        vpnStatusText = TextView(this).apply {
            text = "● جاري تهيئة VPN الأمريكي..."
            textSize = 15f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor("#00E5FF"))
        }

        proxyStatusText = TextView(this).apply {
            text = "البروكسي: في انتظار الفحص..."
            textSize = 13f
            setTextColor(Color.parseColor("#94A3B8"))
            setPadding(0, 12, 0, 24)
        }

        val refreshProxyBtn = createStyledButton("تحديث السيرفر الأمريكي", "#0F2942", "#00E5FF") {
            updateProxyNode()
        }

        shieldCard.addView(vpnStatusText)
        shieldCard.addView(proxyStatusText)
        shieldCard.addView(refreshProxyBtn)
        layout.addView(shieldCard)

        // عنوان قسم الحسابات
        val sectionTitle = TextView(this).apply {
            text = "حساباتك المعزولة"
            textSize = 17f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor("#E2E8F0"))
            setPadding(0, 48, 0, 24)
        }
        layout.addView(sectionTitle)

        // حاوية البطاقات
        accountsContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        layout.addView(accountsContainer)

        // زر إضافة حساب جديد
        val addBtn = createStyledButton("+ إضافة حساب جديد", "#00E5FF", "#0A0E17") {
            showAddAccountDialog()
        }.apply {
            val params = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            params.topMargin = 32
            layoutParams = params
        }
        layout.addView(addBtn)

        root.addView(layout)
        setContentView(root)
    }

    private fun refreshAccountsList() {
        accountsContainer.removeAllViews()
        val accounts = loadAccounts()

        if (accounts.isEmpty()) {
            val emptyTv = TextView(this).apply {
                text = "لا توجد حسابات مضافة بعد. اضغط على الزر بالأسفل لإضافة أول حساب معزول."
                textSize = 14f
                setTextColor(Color.parseColor("#64748B"))
                gravity = Gravity.CENTER
                setPadding(24, 48, 24, 48)
            }
            accountsContainer.addView(emptyTv)
            return
        }

        for (acc in accounts) {
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(36, 32, 36, 32)
                background = createCardDrawable("#131B2E", "#1E293B")
                val params = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
                params.bottomMargin = 20
                layoutParams = params
            }

            val infoLayout = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            }

            val nameTv = TextView(this).apply {
                text = acc.name
                textSize = 16f
                setTypeface(null, Typeface.BOLD)
                setTextColor(Color.parseColor("#F8FAFC"))
            }
            val metaTv = TextView(this).apply {
                text = "جلسة معزولة • ${acc.group}"
                textSize = 12f
                setTextColor(Color.parseColor("#10B981"))
            }

            infoLayout.addView(nameTv)
            infoLayout.addView(metaTv)

            val openBtn = createStyledButton("فتح", "#10B981", "#0A0E17") {
                val intent = Intent(this, AccountWebActivity::class.java)
                intent.putExtra("ACCOUNT_ID", acc.id)
                startActivity(intent)
            }

            card.addView(infoLayout)
            card.addView(openBtn)
            card.setOnLongClickListener {
                confirmDeleteAccount(acc)
                true
            }
            accountsContainer.addView(card)
        }
    }

    private fun showAddAccountDialog() {
        val inputLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 32, 48, 16)
        }
        val nameInput = EditText(this).apply { hint = "اسم الحساب (مثلاً: عملي 1)" }
        val groupInput = EditText(this).apply { hint = "المجموعة (مثلاً: عمل / شخصي)" }
        inputLayout.addView(nameInput)
        inputLayout.addView(groupInput)

        AlertDialog.Builder(this)
            .setTitle("إضافة حساب معزول جديد")
            .setView(inputLayout)
            .setPositiveButton("إضافة") { _, _ ->
                val name = nameInput.text.toString().trim().ifEmpty { "حساب بدون اسم" }
                val group = groupInput.text.toString().trim().ifEmpty { "عام" }
                saveAccount(AccountItem(UUID.randomUUID().toString(), name, group))
                refreshAccountsList()
            }
            .setNegativeButton("إلغاء", null)
            .show()
    }

    private fun confirmDeleteAccount(item: AccountItem) {
        AlertDialog.Builder(this)
            .setTitle("حذف الحساب")
            .setMessage("هل تريد إزالة \"${item.name}\" من القائمة؟")
            .setPositiveButton("حذف") { _, _ ->
                deleteAccount(item.id)
                refreshAccountsList()
            }
            .setNegativeButton("إلغاء", null)
            .show()
    }

    private fun createCardDrawable(bgHex: String, strokeHex: String) = GradientDrawable().apply {
        setColor(Color.parseColor(bgHex))
        setStroke(2, Color.parseColor(strokeHex))
        cornerRadius = 28f
    }

    private fun createStyledButton(label: String, bgHex: String, textHex: String, onClick: () -> Unit): Button {
        return Button(this).apply {
            text = label
            setTextColor(Color.parseColor(textHex))
            setTypeface(null, Typeface.BOLD)
            isAllCaps = false
            background = GradientDrawable().apply {
                setColor(Color.parseColor(bgHex))
                cornerRadius = 20f
            }
            setPadding(36, 18, 36, 18)
            setOnClickListener { onClick() }
        }
    }

    // تخزين الحسابات مشفّراً بـ AES-256
    private data class AccountItem(val id: String, val name: String, val group: String)

    private fun loadAccounts(): MutableList<AccountItem> {
        val prefs = SecurityManager.getEncryptedPrefs(this)
        val raw = prefs.getString("accounts_json", "[]") ?: "[]"
        val arr = JSONArray(raw)
        val list = mutableListOf<AccountItem>()
        for (i in 0 until arr.length()) {
            val obj = arr.getJSONObject(i)
            list.add(AccountItem(obj.getString("id"), obj.getString("name"), obj.optString("group", "عام")))
        }
        return list
    }

    private fun saveAccount(item: AccountItem) {
        val list = loadAccounts()
        list.add(item)
        persistAccounts(list)
    }

    private fun deleteAccount(id: String) {
        val list = loadAccounts().filter { it.id != id }
        persistAccounts(list)
    }

    private fun persistAccounts(list: List<AccountItem>) {
        val arr = JSONArray()
        for (item in list) {
            arr.put(JSONObject().apply {
                put("id", item.id)
                put("name", item.name)
                put("group", item.group)
            })
        }
        SecurityManager.getEncryptedPrefs(this).edit().putString("accounts_json", arr.toString()).apply()
    }
}
