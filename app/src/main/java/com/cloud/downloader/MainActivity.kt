
package com.cloud.downloader

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {

    private lateinit var webView: WebView
    private lateinit var progress: ProgressBar
    private lateinit var addressLabel: TextView

    private val prefs by lazy {
        getSharedPreferences("cloud_downloader", MODE_PRIVATE)
    }

    companion object {
        private const val DEFAULT_URL =
            "https://idol-event-brunette-volt.trycloudflare.com/downloader/"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = Color.rgb(20, 27, 45)
        window.navigationBarColor = Color.BLACK

        buildScreen()

        val savedUrl = prefs.getString("server_url", null)

        if (savedUrl.isNullOrBlank()) {
            showServerDialog(DEFAULT_URL, true)
        } else {
            loadServer(savedUrl)
        }
    }

    private fun buildScreen() {

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.WHITE)
        }

        val toolbar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(12), dp(8), dp(8), dp(8))
            setBackgroundColor(Color.rgb(20, 27, 45))
        }

        val title = TextView(this).apply {
            text = "Cloud Downloader"
            textSize = 18f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER_VERTICAL
        }

        toolbar.addView(
            title,
            LinearLayout.LayoutParams(0, dp(44), 1f)
        )

        val settingsButton = Button(this).apply {
            text = "Server"
            isAllCaps = false
            setOnClickListener {
                showServerDialog(
                    prefs.getString("server_url", DEFAULT_URL) ?: DEFAULT_URL
                )
            }
        }

        toolbar.addView(settingsButton)

        val reload = Button(this).apply {
            text = "Reload"
            isAllCaps = false
            setOnClickListener { webView.reload() }
        }

        toolbar.addView(reload)

        addressLabel = TextView(this).apply {
            textSize = 11f
            setTextColor(Color.DKGRAY)
            setPadding(dp(12), dp(5), dp(12), dp(5))
            maxLines = 1
        }

        progress = ProgressBar(
            this,
            null,
            android.R.attr.progressBarStyleHorizontal
        ).apply {
            max = 100
            visibility = View.GONE
        }

        webView = WebView(this).apply {

            setBackgroundColor(Color.WHITE)

            this.settings.setJavaScriptEnabled(true)
            this.settings.setDomStorageEnabled(true)
            this.settings.setLoadsImagesAutomatically(true)
            this.settings.setAllowFileAccess(false)
            this.settings.setAllowContentAccess(false)
            this.settings.setJavaScriptCanOpenWindowsAutomatically(false)
            this.settings.setSupportMultipleWindows(false)
            this.settings.setMixedContentMode(
                android.webkit.WebSettings.MIXED_CONTENT_NEVER_ALLOW
            )

            CookieManager.getInstance().setAcceptCookie(true)

            webChromeClient = object : WebChromeClient() {
                override fun onProgressChanged(
                    view: WebView?,
                    newProgress: Int
                ) {
                    this@MainActivity.progress.progress = newProgress

                    this@MainActivity.progress.visibility =
                        if (newProgress in 1..99) {
                            View.VISIBLE
                        } else {
                            View.GONE
                        }
                }
            }

            webViewClient = object : WebViewClient() {

                override fun shouldOverrideUrlLoading(
                    view: WebView,
                    request: WebResourceRequest
                ): Boolean {

                    val target = request.url
                    val currentHost = Uri.parse(
                        prefs.getString("server_url", DEFAULT_URL)
                            ?: DEFAULT_URL
                    ).host

                    if (
                        target.scheme == "https" &&
                        target.host == currentHost
                    ) {
                        return false
                    }

                    return try {
                        startActivity(
                            Intent(Intent.ACTION_VIEW, target)
                        )
                        true
                    } catch (_: Exception) {
                        Toast.makeText(
                            this@MainActivity,
                            "Can't open this link",
                            Toast.LENGTH_SHORT
                        ).show()
                        true
                    }
                }
            }
        }

        root.addView(toolbar)
        root.addView(addressLabel)

        root.addView(
            progress,
            LinearLayout.LayoutParams(-1, dp(3))
        )

        root.addView(
            webView,
            LinearLayout.LayoutParams(-1, 0, 1f)
        )

        setContentView(root)
    }

    private fun showServerDialog(
        initial: String,
        firstRun: Boolean = false
    ) {

        val input = EditText(this).apply {
            setSingleLine(true)
            hint = "https://your-server.example/downloader/"
            setText(initial)
            setSelection(text.length)
        }

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(8), dp(20), 0)
            addView(input)
        }

        AlertDialog.Builder(this)
            .setTitle(
                if (firstRun) "Connect your server" else "Server address"
            )
            .setMessage(
                "Enter your HTTPS Cloudflare URL ending in /downloader/. " +
                "You can change it whenever your tunnel URL changes."
            )
            .setView(container)
            .setCancelable(!firstRun)
            .setPositiveButton("Connect") { _, _ ->

                val entered = input.text.toString().trim()

                val normalized =
                    if (entered.endsWith("/")) entered else "$entered/"

                val uri = runCatching {
                    Uri.parse(normalized)
                }.getOrNull()

                if (
                    uri == null ||
                    uri.scheme != "https" ||
                    uri.host.isNullOrBlank() ||
                    !normalized.endsWith("/downloader/")
                ) {
                    Toast.makeText(
                        this,
                        "Enter a valid HTTPS URL ending /downloader/",
                        Toast.LENGTH_LONG
                    ).show()

                    if (firstRun) {
                        showServerDialog(DEFAULT_URL, true)
                    }

                    return@setPositiveButton
                }

                prefs.edit()
                    .putString("server_url", normalized)
                    .apply()

                loadServer(normalized)
            }
            .setNegativeButton(
                if (firstRun) "Cancel" else "Close",
                null
            )
            .show()
    }

    private fun loadServer(url: String) {
        addressLabel.text = url
        webView.loadUrl(url)
    }

    @Deprecated("Deprecated in Android")
    override fun onBackPressed() {
        if (::webView.isInitialized && webView.canGoBack()) {
            webView.goBack()
        } else {
            super.onBackPressed()
        }
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }
}
