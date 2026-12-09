package com.example.viewer3d

import android.annotation.SuppressLint
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.webkit.*
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.webkit.WebViewAssetLoader

class MainActivity : ComponentActivity() {
    private lateinit var web: WebView
    private var current: Uri? = null
    private var pending: Uri? = null
    private var ready = false

    private val picker = registerForActivityResult(ActivityResultContracts.OpenDocument()) { it?.let(::open) }

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val loader = WebViewAssetLoader.Builder()
            .addPathHandler("/assets/", WebViewAssetLoader.AssetsPathHandler(this))
            .addPathHandler("/model/") {
                current?.let { WebResourceResponse("application/octet-stream", null, contentResolver.openInputStream(it)) }
            }.build()
        web = WebView(this).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.allowFileAccess = false
            addJavascriptInterface(object {
                @JavascriptInterface fun pick() = runOnUiThread { picker.launch(arrayOf("*/*")) }
                @JavascriptInterface fun models(): String = (assets.list("models") ?: emptyArray()).joinToString("|")
            }, "Android")
            webViewClient = object : WebViewClient() {
                override fun shouldInterceptRequest(v: WebView, r: WebResourceRequest) = loader.shouldInterceptRequest(r.url)
                override fun onPageFinished(v: WebView, url: String) { ready = true; pending?.let { open(it); pending = null } }
            }
            loadUrl("https://appassets.androidplatform.net/assets/index.html")
        }
        setContentView(web)
        intent?.data?.let { pending = it }
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                web.evaluateJavascript("onBack()") { if (it != "true") finish() }
            }
        })
    }

    private fun open(uri: Uri) {
        if (!ready) { pending = uri; return }
        current = uri
        var name = uri.lastPathSegment ?: "model"
        contentResolver.query(uri, null, null, null, null)?.use { c ->
            if (c.moveToFirst()) c.getColumnIndex(OpenableColumns.DISPLAY_NAME).takeIf { it >= 0 }?.let { name = c.getString(it) }
        }
        web.evaluateJavascript("openModel(${org.json.JSONObject.quote(name)}, '/model/current?t=${System.nanoTime()}')", null)
    }
}
