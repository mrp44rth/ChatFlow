package com.example.browser

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.net.http.SslError
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.SslErrorHandler
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView

const val TARGET_URL = "https://datemagic.is-best.net/heyp44rth.php/"

@SuppressLint("SetJavaScriptEnabled", "ClickableViewAccessibility")
@Composable
fun BrowserScreen(
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val activity = context as? Activity

  var webViewInstance by remember { mutableStateOf<WebView?>(null) }
  var customView by remember { mutableStateOf<View?>(null) }
  var customViewCallback by remember { mutableStateOf<WebChromeClient.CustomViewCallback?>(null) }
  var fileUploadCallback by remember { mutableStateOf<ValueCallback<Array<Uri>>?>(null) }
  var canGoBackState by remember { mutableStateOf(false) }
  var loadProgress by remember { mutableFloatStateOf(0f) }
  var isLoading by remember { mutableStateOf(true) }

  // File Chooser for <input type="file"> support
  val fileChooserLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.StartActivityForResult()
  ) { result ->
    val uris = WebChromeClient.FileChooserParams.parseResult(result.resultCode, result.data)
    fileUploadCallback?.onReceiveValue(uris)
    fileUploadCallback = null
  }

  // System back button: only intercepts when history exists or fullscreen video is playing,
  // leaving Android system navigation buttons completely undisturbed at the root level.
  BackHandler(enabled = canGoBackState || customView != null) {
    when {
      customView != null -> {
        customViewCallback?.onCustomViewHidden()
        customView = null
        customViewCallback = null
      }
      webViewInstance?.canGoBack() == true -> {
        webViewInstance?.goBack()
      }
    }
  }

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(Color.White)
  ) {
    // Pure WebView container containing only the web body
    // WindowInsets.safeDrawing automatically handles:
    // 1. Status bar padding at the top.
    // 2. Android navigation bar (buttons/gestures) at the bottom.
    // 3. Soft keyboard (IME) when typing: when keyboard opens, bottom inset smoothly
    //    expands so the WebView shrinks and the chat/message inbox bar stays directly
    //    on top of the keyboard.
    AndroidView(
      modifier = Modifier
        .fillMaxSize()
        .windowInsetsPadding(WindowInsets.safeDrawing)
        .testTag("browser_webview"),
      factory = { ctx ->
        WebView(ctx).apply {
          layoutParams = ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
          )

          isFocusable = true
          isFocusableInTouchMode = true
          requestFocus(View.FOCUS_DOWN)

          setOnTouchListener { v, event ->
            if (event.action == MotionEvent.ACTION_DOWN || event.action == MotionEvent.ACTION_UP) {
              if (!v.hasFocus()) {
                v.requestFocus()
              }
            }
            false
          }

          // Enable full responsiveness as in standard browser
          settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            databaseEnabled = true
            useWideViewPort = true
            loadWithOverviewMode = true
            setSupportZoom(true)
            builtInZoomControls = true
            displayZoomControls = false
            mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
            mediaPlaybackRequiresUserGesture = false
            cacheMode = WebSettings.LOAD_DEFAULT
            allowFileAccess = true
            allowContentAccess = true

            // Provide real mobile browser user-agent by removing '; wv' flag
            val defaultUa = userAgentString
            if (defaultUa.contains("; wv")) {
              userAgentString = defaultUa.replace("; wv", "")
            }
          }

          // Cookie management
          val cookieManager = CookieManager.getInstance()
          cookieManager.setAcceptCookie(true)
          cookieManager.setAcceptThirdPartyCookies(this, true)

          // WebViewClient handles navigation, errors, and SSL
          webViewClient = object : WebViewClient() {
            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
              super.onPageStarted(view, url, favicon)
              isLoading = true
              canGoBackState = view?.canGoBack() == true
            }

            override fun onPageFinished(view: WebView?, url: String?) {
              super.onPageFinished(view, url)
              isLoading = false
              canGoBackState = view?.canGoBack() == true
            }

            override fun onReceivedSslError(
              view: WebView?,
              handler: SslErrorHandler?,
              error: SslError?
            ) {
              // Proceed on SSL errors so free-domain certificates/proxies load seamlessly
              handler?.proceed()
            }

            override fun onReceivedError(
              view: WebView?,
              request: WebResourceRequest?,
              error: WebResourceError?
            ) {
              super.onReceivedError(view, request, error)
            }

            override fun shouldOverrideUrlLoading(
              view: WebView?,
              request: WebResourceRequest?
            ): Boolean {
              val url = request?.url?.toString() ?: return false
              return handleSpecialSchemes(ctx, url)
            }

            @Deprecated("Deprecated in Java")
            override fun shouldOverrideUrlLoading(view: WebView?, url: String?): Boolean {
              if (url == null) return false
              return handleSpecialSchemes(ctx, url)
            }
          }

          // WebChromeClient handles progress, file chooser, and custom view
          webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(view: WebView?, newProgress: Int) {
              super.onProgressChanged(view, newProgress)
              loadProgress = (newProgress / 100f).coerceIn(0f, 1f)
              isLoading = newProgress < 100
              canGoBackState = view?.canGoBack() == true
            }

            override fun onShowCustomView(view: View?, callback: CustomViewCallback?) {
              super.onShowCustomView(view, callback)
              customView = view
              customViewCallback = callback
            }

            override fun onHideCustomView() {
              super.onHideCustomView()
              customView = null
              customViewCallback = null
            }

            override fun onShowFileChooser(
              webView: WebView?,
              filePathCallback: ValueCallback<Array<Uri>>?,
              fileChooserParams: FileChooserParams?
            ): Boolean {
              fileUploadCallback?.onReceiveValue(null)
              fileUploadCallback = filePathCallback
              return try {
                val intent = fileChooserParams?.createIntent()
                  ?: Intent(Intent.ACTION_GET_CONTENT).apply {
                    type = "*/*"
                    addCategory(Intent.CATEGORY_OPENABLE)
                  }
                fileChooserLauncher.launch(intent)
                true
              } catch (_: Exception) {
                fileUploadCallback?.onReceiveValue(null)
                fileUploadCallback = null
                false
              }
            }
          }

          // Load the requested Chat Admin Panel URL
          loadUrl(TARGET_URL)
          webViewInstance = this
        }
      }
    )

    // Sleek, minimal hairline loading indicator at the top edge during network requests
    AnimatedVisibility(
      visible = isLoading,
      enter = fadeIn(),
      exit = fadeOut(),
      modifier = Modifier
        .align(Alignment.TopCenter)
        .windowInsetsPadding(WindowInsets.statusBars)
    ) {
      LinearProgressIndicator(
        progress = { loadProgress },
        modifier = Modifier
          .fillMaxWidth()
          .height(2.5.dp)
          .testTag("loading_progress"),
        color = MaterialTheme.colorScheme.primary,
        trackColor = Color.Transparent
      )
    }

    // Custom view overlay for full-screen video playback if invoked by the page
    if (customView != null) {
      AndroidView(
        modifier = Modifier.fillMaxSize(),
        factory = { ctx ->
          FrameLayout(ctx).apply {
            layoutParams = ViewGroup.LayoutParams(
              ViewGroup.LayoutParams.MATCH_PARENT,
              ViewGroup.LayoutParams.MATCH_PARENT
            )
            setBackgroundColor(android.graphics.Color.BLACK)
            addView(customView)
          }
        }
      )
    }
  }

  DisposableEffect(Unit) {
    onDispose {
      webViewInstance?.stopLoading()
      webViewInstance?.destroy()
      webViewInstance = null
    }
  }
}

/**
 * Handle custom intent schemes (tel:, mailto:, sms:, market:, etc.) cleanly.
 */
private fun handleSpecialSchemes(context: Context, url: String): Boolean {
  if (url.startsWith("http://", ignoreCase = true) || url.startsWith("https://", ignoreCase = true)) {
    return false
  }

  return try {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
      addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    context.startActivity(intent)
    true
  } catch (_: Exception) {
    true
  }
}
