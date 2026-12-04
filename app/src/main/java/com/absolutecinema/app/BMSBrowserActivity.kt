package com.absolutecinema.app

import android.app.Activity
import android.os.Bundle
import android.webkit.WebView
import android.webkit.WebViewClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.widget.LinearLayout
import android.widget.Button
import android.widget.TextView
import android.graphics.Color

class BMSBrowserActivity : Activity() {

    private lateinit var browser: WebView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.BLACK)
        }

        val status = TextView(this).apply {
            text = "BookMyShow Browser"
            setTextColor(Color.WHITE)
            setPadding(20, 15, 20, 15)
        }

        browser = WebView(this).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.allowFileAccess = false
            settings.allowContentAccess = false

            webViewClient = object : WebViewClient() {

                override fun onPageFinished(
                    view: WebView?,
                    url: String?
                ) {
                    status.text = "Page loading finished"
                }

                override fun onReceivedHttpError(
                    view: WebView?,
                    request: WebResourceRequest?,
                    errorResponse: WebResourceResponse?
                ) {
                    if (request?.isForMainFrame == true) {
                        status.text =
                            "HTTP error: ${errorResponse?.statusCode}"
                    }
                }
            }
        }

        val backButton = Button(this).apply {
            text = "Return to AbsoluteCinema"
            setOnClickListener { finish() }
        }

        val checkButton = Button(this).apply {
            text = "Check Showtimes"
            setOnClickListener {
                BMSPageChecker.check(
                    this@BMSBrowserActivity,
                    browser,
                    status
                )
            }
        }

        layout.addView(status)
        layout.addView(checkButton)
        layout.addView(backButton)

        layout.addView(
            browser,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        setContentView(layout)

        browser.loadUrl(
        intent.getStringExtra("booking_url")
            ?: "https://in.bookmyshow.com/"
    )
    }

    override fun onDestroy() {
        browser.destroy()
        super.onDestroy()
    }
}
