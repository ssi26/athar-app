package com.athar.app

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var webView: WebView

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        webView = WebView(this).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            webViewClient = WebViewClient()
            webChromeClient = WebChromeClient()
            addJavascriptInterface(AtharBridge(), "AtharNative")
        }

        setContentView(webView)
        webView.loadUrl("https://ssi26.github.io/athar-app/")
    }

    /**
     * JavaScript bridge used by the Athar web interface.
     * The floating service starts only after an explicit request from the interface.
     */
    private inner class AtharBridge {

        @JavascriptInterface
        fun startFloatingTasbih() {
            runOnUiThread {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M &&
                    !Settings.canDrawOverlays(this@MainActivity)
                ) {
                    val permissionIntent = Intent(
                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:$packageName")
                    )
                    startActivity(permissionIntent)
                    Toast.makeText(
                        this@MainActivity,
                        "امنح تطبيق أَثَر صلاحية الظهور فوق التطبيقات، ثم اضغط تشغيل مرة أخرى.",
                        Toast.LENGTH_LONG
                    ).show()
                } else {
                    startOverlayService()
                }
            }
        }

        @JavascriptInterface
        fun stopFloatingTasbih() {
            runOnUiThread {
                stopService(Intent(this@MainActivity, OverlayService::class.java))
            }
        }
    }

    private fun startOverlayService() {
        val serviceIntent = Intent(this, OverlayService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(serviceIntent)
        } else {
            startService(serviceIntent)
        }
    }

    @Deprecated("Deprecated in Android API")
    override fun onBackPressed() {
        if (::webView.isInitialized && webView.canGoBack()) {
            webView.goBack()
        } else {
            super.onBackPressed()
        }
    }
}
