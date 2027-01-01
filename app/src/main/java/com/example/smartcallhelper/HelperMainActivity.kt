package com.example.smartcallhelper

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.text.TextUtils
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat

class HelperMainActivity : ComponentActivity() {

    companion object {
        const val ACTION_START_RECORDING = "com.example.smartcallhelper.START_RECORDING"
    }

    private var pendingRecordingLabel: String? = null
    private lateinit var serviceStatusText: TextView
    private lateinit var micStatusText: TextView
    private lateinit var phoneStatusText: TextView

    private val permissionList = mutableListOf(
        Manifest.permission.RECORD_AUDIO,
        Manifest.permission.READ_PHONE_STATE
    ).apply {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            add(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    private val permLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        refreshStatuses()
        if (results[Manifest.permission.RECORD_AUDIO] == true) {
            pendingRecordingLabel?.let { startUserRequestedRecording(it) }
        }
        pendingRecordingLabel = null
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = Color.parseColor("#0F172A")
        window.navigationBarColor = Color.parseColor("#0F172A")

        if (intent?.action == ACTION_START_RECORDING) {
            val label = intent.getStringExtra(HelperRecordingService.EXTRA_LABEL) ?: "Call"
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
                == PackageManager.PERMISSION_GRANTED
            ) {
                startUserRequestedRecording(label)
            } else {
                pendingRecordingLabel = label
            }
        }

        permLauncher.launch(permissionList.toTypedArray())

        val dp = resources.displayMetrics.density
        fun Int.dp(): Int = (this * dp).toInt()

        val root = ScrollView(this).apply {
            setBackgroundColor(Color.parseColor("#0F172A"))
            isFillViewport = true
        }

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24.dp(), 48.dp(), 24.dp(), 32.dp())
        }

        val badge = TextView(this).apply {
            text = "COMPANION SERVICE"
            textSize = 11f
            setTextColor(Color.parseColor("#2DD4BF"))
            typeface = Typeface.DEFAULT_BOLD
            setPadding(12.dp(), 6.dp(), 12.dp(), 6.dp())
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#134E4A"))
                cornerRadius = 20.dp().toFloat()
            }
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }

        val title = TextView(this).apply {
            text = "Smart Call Helper"
            textSize = 28f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
            setPadding(0, 14.dp(), 0, 6.dp())
        }

        val subtitle = TextView(this).apply {
            text = "Works alongside Smart Call Note to prompt call recording and auto-stop safely when calls end."
            textSize = 14f
            setTextColor(Color.parseColor("#94A3B8"))
            setLineSpacing(4f, 1.15f)
            setPadding(0, 0, 0, 24.dp())
        }

        val statusCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20.dp(), 20.dp(), 20.dp(), 20.dp())
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#1E293B"))
                cornerRadius = 20.dp().toFloat()
            }
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = 20.dp() }
        }

        val cardHeader = TextView(this).apply {
            text = "System Status"
            textSize = 13f
            setTextColor(Color.parseColor("#38BDF8"))
            typeface = Typeface.DEFAULT_BOLD
            setPadding(0, 0, 0, 12.dp())
        }

        serviceStatusText = makeStatusRow("Accessibility Service")
        micStatusText = makeStatusRow("Microphone Permission")
        phoneStatusText = makeStatusRow("Phone State (Auto-Stop)")

        statusCard.addView(cardHeader)
        statusCard.addView(serviceStatusText)
        statusCard.addView(micStatusText)
        statusCard.addView(phoneStatusText)

        val infoCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20.dp(), 18.dp(), 20.dp(), 18.dp())
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#1E293B"))
                cornerRadius = 20.dp().toFloat()
            }
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = 28.dp() }
        }

        val infoTitle = TextView(this).apply {
            text = "How It Works"
            textSize = 15f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
            setPadding(0, 0, 0, 8.dp())
        }

        val infoBody = TextView(this).apply {
            text = "How to Enable (Android 13+):\n" +
                "1. Tap 'Step 1: Open App Info' below.\n" +
                "2. Tap the 3 dots (⋮) at top-right -> 'Allow restricted settings'.\n" +
                "3. Come back & tap 'Enable Accessibility Service'.\n\n" +
                "Privacy Protection:\n" +
                "• No INTERNET permission or cloud uploads by this app.\n" +
                "• Does NOT retrieve screen content or passwords.\n" +
                "• Recordings are saved locally in Music/SmartCallNote."
            textSize = 13f
            setTextColor(Color.parseColor("#CBD5E1"))
            setLineSpacing(3f, 1.2f)
        }

        infoCard.addView(infoTitle)
        infoCard.addView(infoBody)

        val openBtn = Button(this).apply {
            text = "Enable Accessibility Service"
            isAllCaps = false
            textSize = 15f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.parseColor("#0F172A"))
            gravity = Gravity.CENTER
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#2DD4BF"))
                cornerRadius = 14.dp().toFloat()
            }
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                54.dp()
            ).apply { bottomMargin = 12.dp() }
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            }
        }

        val allowRestrictedBtn = Button(this).apply {
            text = "Step 1: Open App Info (Allow Restricted Setting)"
            isAllCaps = false
            textSize = 14f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#334155"))
                cornerRadius = 14.dp().toFloat()
            }
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                50.dp()
            ).apply { bottomMargin = 12.dp() }
            setOnClickListener {
                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = android.net.Uri.fromParts("package", packageName, null)
                }
                startActivity(intent)
            }
        }

        val permBtn = Button(this).apply {
            text = "Check Permissions"
            isAllCaps = false
            textSize = 14f
            setTextColor(Color.parseColor("#38BDF8"))
            gravity = Gravity.CENTER
            background = GradientDrawable().apply {
                setColor(Color.TRANSPARENT)
                setStroke(2, Color.parseColor("#334155"))
                cornerRadius = 14.dp().toFloat()
            }
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                48.dp()
            )
            setOnClickListener {
                permLauncher.launch(permissionList.toTypedArray())
            }
        }

        container.addView(badge)
        container.addView(title)
        container.addView(subtitle)
        container.addView(statusCard)
        container.addView(infoCard)
        container.addView(allowRestrictedBtn)
        container.addView(openBtn)
        container.addView(permBtn)
        root.addView(container)
        // Auto-adjust padding for any phone's status bar, camera notch, and navigation bar
        androidx.core.view.ViewCompat.setOnApplyWindowInsetsListener(container) { view, insets ->
            val systemBars = insets.getInsets(
                androidx.core.view.WindowInsetsCompat.Type.systemBars() or
                    androidx.core.view.WindowInsetsCompat.Type.displayCutout()
            )
            view.setPadding(
                24.dp() + systemBars.left,
                24.dp() + systemBars.top,
                24.dp() + systemBars.right,
                24.dp() + systemBars.bottom
            )
            insets
        }

        setContentView(root)
    }

    override fun onResume() {
        super.onResume()
        refreshStatuses()
    }

    private fun makeStatusRow(label: String): TextView {
        return TextView(this).apply {
            text = "• $label"
            textSize = 14f
            setTextColor(Color.WHITE)
            setPadding(0, 6.dp(), 0, 6.dp())
        }
    }

    private fun Int.dp(): Int = (this * resources.displayMetrics.density).toInt()

    private fun refreshStatuses() {
        val accOn = isAccessibilityEnabled()
        val micOk = ContextCompat.checkSelfPermission(
            this, Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        val phoneOk = ContextCompat.checkSelfPermission(
            this, Manifest.permission.READ_PHONE_STATE
        ) == PackageManager.PERMISSION_GRANTED

        serviceStatusText.text = if (accOn) "●  Accessibility Service:  ON" else "○  Accessibility Service:  OFF"
        serviceStatusText.setTextColor(Color.parseColor(if (accOn) "#2DD4BF" else "#F87171"))

        micStatusText.text = if (micOk) "●  Microphone Permission:  GRANTED" else "○  Microphone Permission:  NEEDED"
        micStatusText.setTextColor(Color.parseColor(if (micOk) "#2DD4BF" else "#FBBF24"))

        phoneStatusText.text = if (phoneOk) "●  Phone State (Auto-Stop):  GRANTED" else "○  Phone State (Auto-Stop):  NEEDED"
        phoneStatusText.setTextColor(Color.parseColor(if (phoneOk) "#2DD4BF" else "#FBBF24"))
    }

    private fun startUserRequestedRecording(label: String) {
        val serviceIntent = Intent(this, HelperRecordingService::class.java).apply {
            action = HelperRecordingService.ACTION_START
            putExtra(HelperRecordingService.EXTRA_LABEL, label)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            ContextCompat.startForegroundService(this, serviceIntent)
        } else {
            startService(serviceIntent)
        }
    }

    private fun isAccessibilityEnabled(): Boolean {
        val enabledServices = Settings.Secure.getString(
            contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: return false
        val splitter = TextUtils.SimpleStringSplitter(':')
        splitter.setString(enabledServices)
        while (splitter.hasNext()) {
            val component = splitter.next()
            if (component.contains(packageName, ignoreCase = true)) return true
        }
        return false
    }
}
