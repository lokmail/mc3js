package com.mc3js.client

import android.app.Activity
import android.app.AlertDialog
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.WindowInsets
import android.view.WindowInsetsController
import android.view.WindowManager
import android.webkit.*
import android.widget.*

class MainActivity : Activity() {
    private val home = "http://43.136.73.210/public/mc/"
    private lateinit var root: FrameLayout
    private var web: WebView? = null
    private var errorPanel: View? = null
    private var foreground = true

    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
        root = FrameLayout(this).apply { setBackgroundColor(Color.BLACK) }
        setContentView(root)
        immersive()
        createWeb()
    }

    @Suppress("DEPRECATION")
    private fun immersive() {
        if (Build.VERSION.SDK_INT >= 30) {
            window.insetsController?.apply {
                systemBarsBehavior = WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                hide(WindowInsets.Type.systemBars())
            }
        } else {
            window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_FULLSCREEN or
                View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or
                View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION or
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE
        }
    }

    private fun allowed(uri: Uri): Boolean = uri.scheme in listOf("http", "https") &&
        uri.host == "43.136.73.210" && uri.userInfo == null &&
        (uri.port == -1 || (uri.scheme == "http" && uri.port == 80) || (uri.scheme == "https" && uri.port == 443))

    @Suppress("DEPRECATION")
    @android.annotation.SuppressLint("SetJavaScriptEnabled")
    private fun createWeb() {
        val w = WebView(this)
        web = w
        w.setBackgroundColor(Color.BLACK)
        w.overScrollMode = View.OVER_SCROLL_NEVER
        w.isVerticalScrollBarEnabled = false
        w.isHorizontalScrollBarEnabled = false
        w.isHapticFeedbackEnabled = false
        w.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            allowFileAccess = false
            allowContentAccess = false
            javaScriptCanOpenWindowsAutomatically = false
            setSupportMultipleWindows(false)
            setSupportZoom(false)
            builtInZoomControls = false
            displayZoomControls = false
            mediaPlaybackRequiresUserGesture = true
            mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
            cacheMode = WebSettings.LOAD_DEFAULT
        }
        CookieManager.getInstance().apply { setAcceptCookie(true); setAcceptThirdPartyCookies(w, false) }
        w.webChromeClient = object : WebChromeClient() {
            override fun onPermissionRequest(request: PermissionRequest) { request.deny() }
        }
        w.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean =
                request.isForMainFrame && !allowed(request.url)
            override fun onPageStarted(view: WebView, url: String, favicon: android.graphics.Bitmap?) {
                if (!allowed(Uri.parse(url))) { view.stopLoading(); showError("Blocked navigation") }
            }
            override fun onReceivedError(view: WebView, request: WebResourceRequest, e: WebResourceError) {
                if (request.isForMainFrame) showError("Unable to connect to MC3JS. Check your network.")
            }
            override fun onReceivedHttpError(view: WebView, request: WebResourceRequest, response: WebResourceResponse) {
                if (request.isForMainFrame) showError("Server returned HTTP ${response.statusCode}.")
            }
            override fun onRenderProcessGone(view: WebView, detail: RenderProcessGoneDetail): Boolean {
                root.removeView(view); view.destroy(); web = null
                showError("Game renderer stopped. Start again to reconnect."); return true
            }
        }
        root.addView(w, 0, FrameLayout.LayoutParams(-1, -1))
        w.loadUrl(home)
        if (!foreground) { w.onPause(); w.pauseTimers() }
    }

    private fun showError(message: String) {
        errorPanel?.let { root.removeView(it) }
        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; gravity = android.view.Gravity.CENTER
            setBackgroundColor(Color.rgb(25, 35, 25)); setPadding(32, 32, 32, 32)
            addView(TextView(context).apply { text = message; textSize = 18f; setTextColor(Color.WHITE) })
            addView(Button(context).apply { text = "Retry"; setOnClickListener {
                errorPanel?.let { root.removeView(it) }; errorPanel = null
                val w = web; if (w == null) createWeb() else w.loadUrl(home)
                immersive()
            } })
        }
        errorPanel = panel; root.addView(panel, FrameLayout.LayoutParams(-1, -1))
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) { super.onWindowFocusChanged(hasFocus); if (hasFocus) immersive() }
    override fun onResume() { super.onResume(); foreground = true; web?.resumeTimers(); web?.onResume(); immersive() }
    override fun onPause() { foreground = false; web?.onPause(); web?.pauseTimers(); CookieManager.getInstance().flush(); super.onPause() }
    @Deprecated("Legacy back handling for dedicated game client")
    override fun onBackPressed() {
        AlertDialog.Builder(this).setTitle("Exit MC3JS?").setMessage("Save your world in the game before exiting.")
            .setNegativeButton("Stay") { _, _ -> immersive() }.setPositiveButton("Exit") { _, _ -> finish() }
            .setOnCancelListener { immersive() }.show()
    }
    override fun onDestroy() { web?.let { root.removeView(it); it.destroy() }; web = null; super.onDestroy() }
}
