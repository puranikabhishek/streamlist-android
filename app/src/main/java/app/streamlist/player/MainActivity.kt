package app.streamlist.player

import android.annotation.SuppressLint
import android.content.pm.ActivityInfo
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.os.Message
import android.view.View
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat

class MainActivity : AppCompatActivity() {

    private lateinit var rootLayout: FrameLayout
    private lateinit var webView: WebView
    private var fullscreenContainer: FrameLayout? = null
    private var customViewCallback: WebChromeClient.CustomViewCallback? = null

    private val appUrl = "https://yards-c0c3e.web.app"

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = Color.parseColor("#090A0D")
        window.navigationBarColor = Color.parseColor("#090A0D")

        rootLayout = FrameLayout(this).apply {
            setBackgroundColor(Color.parseColor("#090A0D"))
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        webView = WebView(this).apply {
            setBackgroundColor(Color.parseColor("#090A0D"))
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        rootLayout.addView(webView)
        setContentView(rootLayout)

        configureWebView(webView)
        setupBackNavigation()

        if (savedInstanceState != null) {
            webView.restoreState(savedInstanceState)
        } else {
            webView.loadUrl(appUrl)
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun configureWebView(wv: WebView) {
        val settings: WebSettings = wv.settings
        settings.javaScriptEnabled = true
        settings.domStorageEnabled = true
        settings.databaseEnabled = true
        settings.mediaPlaybackRequiresUserGesture = false
        settings.loadWithOverviewMode = true
        settings.useWideViewPort = true
        settings.mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
        settings.cacheMode = WebSettings.LOAD_DEFAULT
        // Tag User-Agent so the web app can launch true top-level fullscreen player mode inside the APK
        settings.userAgentString = "${settings.userAgentString} 22YardsApp/1.0"
        // Intercept and silently drop all JS window.open() popups
        settings.setSupportMultipleWindows(true)
        settings.javaScriptCanOpenWindowsAutomatically = false

        CookieManager.getInstance().setAcceptCookie(true)
        CookieManager.getInstance().setAcceptThirdPartyCookies(wv, true)

        wv.webViewClient = object : WebViewClient() {
            override fun shouldInterceptRequest(
                view: WebView?,
                request: WebResourceRequest?
            ): WebResourceResponse? {
                val uri = request?.url ?: return null
                val urlStr = uri.toString()
                if (AdBlocker.isBlocked(uri.host, uri.path, urlStr)) {
                    return AdBlocker.emptyResponse(urlStr)
                }
                return super.shouldInterceptRequest(view, request)
            }

            override fun onPageStarted(view: WebView?, url: String?, favicon: android.graphics.Bitmap?) {
                super.onPageStarted(view, url, favicon)
                val u = url?.lowercase() ?: return
                if (u.contains("playsza.st/player.php")) {
                    requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                    hideSystemBars()
                } else if (u.contains("yards-c0c3e.web.app")) {
                    requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                    showSystemBars()
                }
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                val u = url?.lowercase() ?: return
                if (u.contains("playsza.st/player.php")) {
                    injectFullscreenPlayerCss(view)
                }
            }

            override fun shouldOverrideUrlLoading(
                view: WebView?,
                request: WebResourceRequest?
            ): Boolean {
                val uri: Uri = request?.url ?: return false
                // Allow same-app navigation; block all external ad/scam redirects
                if (request.isForMainFrame && AdBlocker.shouldBlockNavigation(uri.host)) {
                    return true
                }
                return false
            }
        }

        wv.webChromeClient = object : WebChromeClient() {
            override fun onCreateWindow(
                view: WebView?,
                isDialog: Boolean,
                isUserGesture: Boolean,
                resultMsg: Message?
            ): Boolean {
                // Permanently block all popup windows and fake ad tabs
                return false
            }

            override fun onShowCustomView(view: View?, callback: CustomViewCallback?) {
                if (view == null) return
                if (fullscreenContainer != null) {
                    callback?.onCustomViewHidden()
                    return
                }
                customViewCallback = callback
                val container = FrameLayout(this@MainActivity).apply {
                    setBackgroundColor(Color.BLACK)
                    addView(
                        view,
                        FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                    )
                }
                fullscreenContainer = container
                rootLayout.addView(
                    container,
                    FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                )
                requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                hideSystemBars()
            }

            override fun onHideCustomView() {
                exitFullscreen()
            }
        }
    }

    /**
     * Strips CricHD header, footer, "Please wait" banner, social buttons, and sidebars,
     * and expands the actual embedz.php video iframe edge-to-edge (100vw x 100vh).
     */
    private fun injectFullscreenPlayerCss(view: WebView?) {
        if (view == null) return
        val js = """
            (function() {
              if (document.getElementById('__22yards_fs')) return;
              var style = document.createElement('style');
              style.id = '__22yards_fs';
              style.textContent = [
                'html, body { margin:0!important; padding:0!important; background:#000!important; overflow:hidden!important; width:100vw!important; height:100vh!important; }',
                'header, footer, nav, .share-button, [id*="cid"], [class*="text-orange"] { display:none!important; }',
                'iframe[src*="embedz.php"], #myIframe { position:fixed!important; top:0!important; left:0!important; right:0!important; bottom:0!important; width:100vw!important; height:100vh!important; border:0!important; margin:0!important; padding:0!important; z-index:2147483647!important; background:#000!important; }'
              ].join(' ');
              (document.head || document.documentElement).appendChild(style);
              var tries = 0;
              var t = setInterval(function() {
                tries++;
                var f = document.querySelector('iframe[src*="embedz.php"], #myIframe');
                if (f) {
                  f.style.cssText = 'position:fixed!important;top:0!important;left:0!important;right:0!important;bottom:0!important;width:100vw!important;height:100vh!important;border:0!important;margin:0!important;padding:0!important;z-index:2147483647!important;background:#000!important;';
                  // Same-origin (both on playsza.st): remove the permanent "CLICK HERE TO UNMUTE" overlay
                  try {
                    var idoc = f.contentDocument || (f.contentWindow && f.contentWindow.document);
                    if (idoc) {
                      if (!idoc.getElementById('__22yards_inner_fs')) {
                        var ist = idoc.createElement('style');
                        ist.id = '__22yards_inner_fs';
                        ist.textContent = '#UnMutePlayer, .unmute { display:none!important; visibility:hidden!important; opacity:0!important; pointer-events:none!important; }';
                        (idoc.head || idoc.documentElement).appendChild(ist);
                      }
                      var btn = idoc.getElementById('UnMutePlayer');
                      if (btn) btn.remove();
                      if (f.contentWindow && typeof f.contentWindow.WSUnmute === 'function') {
                        f.contentWindow.WSUnmute();
                      }
                    }
                  } catch (e) {}
                }
                if (tries >= 30) clearInterval(t);
              }, 350);
            })();
        """.trimIndent()
        view.evaluateJavascript(js, null)
    }

    private fun exitFullscreen() {
        fullscreenContainer?.let {
            rootLayout.removeView(it)
            fullscreenContainer = null
        }
        customViewCallback?.onCustomViewHidden()
        customViewCallback = null
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        showSystemBars()
    }

    private fun hideSystemBars() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowInsetsControllerCompat(window, rootLayout)
        controller.hide(WindowInsetsCompat.Type.systemBars())
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    }

    private fun showSystemBars() {
        WindowCompat.setDecorFitsSystemWindows(window, true)
        val controller = WindowInsetsControllerCompat(window, rootLayout)
        controller.show(WindowInsetsCompat.Type.systemBars())
    }

    private fun setupBackNavigation() {
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                when {
                    fullscreenContainer != null -> exitFullscreen()
                    webView.canGoBack() -> webView.goBack()
                    else -> finish()
                }
            }
        })
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        webView.saveState(outState)
    }

    override fun onResume() {
        super.onResume()
        webView.onResume()
    }

    override fun onPause() {
        webView.onPause()
        super.onPause()
    }

    override fun onDestroy() {
        webView.destroy()
        super.onDestroy()
    }
}
