package com.bishopstudio.gaminghub

import android.app.Dialog
import android.os.Bundle
import android.os.Message
import android.view.KeyEvent
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var webView: WebView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        webView = WebView(this)
        setContentView(webView)
        configureWebView(webView)

        // Hardware / gesture back button: let the in-page "뒤로가기" logic
        // (closing a game, closing the credits popup) handle it first.
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                webView.evaluateJavascript(
                    "(function(){ return window.__handleAndroidBack ? window.__handleAndroidBack() : false; })();"
                ) { result ->
                    val handledInPage = result == "true"
                    if (!handledInPage) {
                        if (webView.canGoBack()) {
                            webView.goBack()
                        } else {
                            isEnabled = false
                            onBackPressedDispatcher.onBackPressed()
                        }
                    }
                }
            }
        })

        webView.loadUrl("file:///android_asset/index.html")
    }

    private fun configureWebView(wv: WebView) {
        wv.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true              // localStorage (endings/scores saved by the games)
            databaseEnabled = true
            allowFileAccess = true
            allowContentAccess = true
            mediaPlaybackRequiresUserGesture = false
            cacheMode = WebSettings.LOAD_DEFAULT
            mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW

            // Google blocks sign-in specifically for WebView user agents
            // (it looks for the "; wv" marker Android inserts). The hub's
            // two games that use Firebase "Google 로그인" need a normal
            // mobile-Chrome-looking UA to even show the sign-in screen.
            userAgentString = userAgentString.replace("; wv", "")

            // signInWithPopup() calls window.open() - WebView needs this on
            // to even ask for a popup window via onCreateWindow below.
            javaScriptCanOpenWindowsAutomatically = true
            setSupportMultipleWindows(true)
        }

        wv.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                // Local asset pages, the live hub site, and Google's own
                // sign-in pages all stay inside the WebView/popup instead of
                // bouncing out to an external browser.
                return false
            }
        }

        wv.webChromeClient = object : WebChromeClient() {
            // Handles window.open() calls - used by Firebase's
            // signInWithPopup() Google-login flow in 골목스타즈/호계동 GTA.
            override fun onCreateWindow(
                view: WebView,
                isDialog: Boolean,
                isUserGesture: Boolean,
                resultMsg: Message
            ): Boolean {
                val popupWebView = WebView(this@MainActivity)
                configurePopupWebView(popupWebView)

                val dialog = Dialog(this@MainActivity, android.R.style.Theme_Black_NoTitleBar_Fullscreen)
                dialog.setContentView(popupWebView)
                dialog.setOnDismissListener { popupWebView.destroy() }

                popupWebView.webChromeClient = object : WebChromeClient() {
                    override fun onCloseWindow(window: WebView) {
                        dialog.dismiss()
                    }
                }
                popupWebView.webViewClient = object : WebViewClient() {
                    override fun shouldOverrideUrlLoading(v: WebView, request: WebResourceRequest): Boolean {
                        return false
                    }
                }

                val transport = resultMsg.obj as WebView.WebViewTransport
                transport.webView = popupWebView
                resultMsg.sendToTarget()

                dialog.show()
                return true
            }
        }
    }

    private fun configurePopupWebView(wv: WebView) {
        wv.layoutParams = ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )
        wv.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            userAgentString = userAgentString.replace("; wv", "")
        }
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        return super.onKeyDown(keyCode, event)
    }
}
