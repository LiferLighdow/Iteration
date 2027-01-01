package com.liferlighdow.iteration

import android.annotation.SuppressLint
import android.app.ActivityManager
import android.content.Intent
import android.content.pm.ActivityInfo
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.webkit.*
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.res.stringResource
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import com.liferlighdow.iteration.utils.LocaleHelper
import com.liferlighdow.iteration.utils.applyOrientationPolicy
import com.liferlighdow.iteration.utils.PwaPermissionStore
import com.liferlighdow.iteration.utils.PwaPermissionType
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.runtime.collectAsState
import com.liferlighdow.iteration.ui.IterationTheme
import java.io.File

class PwaActivity : ComponentActivity() {
    override fun attachBaseContext(newBase: android.content.Context) {
        super.attachBaseContext(LocaleHelper.wrapContext(newBase))
    }
    private var filePathCallback: ValueCallback<Array<Uri>>? = null
    private var webViewInstance: WebView? = null

    override fun onDestroy() {
        webViewInstance?.stopLoading()
        webViewInstance?.clearHistory()
        webViewInstance?.removeAllViews()
        webViewInstance?.destroy()
        webViewInstance = null
        super.onDestroy()
    }

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        applyOrientationPolicy()
        
        enableEdgeToEdge()
        
        val url = intent.getStringExtra("url") ?: "https://www.google.com"
        val label = intent.getStringExtra("label") ?: "PWA"
        val uniqueId = intent.getStringExtra("uniqueId") ?: ""

        // 設置多工介面 (Recents) 的圖示與標題
        setupTaskDescription(label, uniqueId)

        setContent {
            var webView by remember { mutableStateOf<WebView?>(null) }
            var customView by remember { mutableStateOf<View?>(null) }
            var customViewCallback by remember { mutableStateOf<WebChromeClient.CustomViewCallback?>(null) }
            var loadProgress by remember { mutableIntStateOf(0) }
            var pageError by remember { mutableStateOf<String?>(null) }
            var showExitConfirmation by remember { mutableStateOf(false) }

            // 處理實體/手勢返回
            BackHandler {
                when {
                    customView != null -> {
                        // 退出全螢幕影片時恢復直向
                        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                        customViewCallback?.onCustomViewHidden()
                        customView = null
                        customViewCallback = null
                    }
                    webView?.canGoBack() == true -> {
                        webView?.goBack()
                    }
                    else -> {
                        showExitConfirmation = true
                    }
                }
            }

            if (showExitConfirmation) {
                AlertDialog(
                    onDismissRequest = { showExitConfirmation = false },
                    title = { Text(stringResource(R.string.pwa_exit_title)) },
                    text = { Text(stringResource(R.string.pwa_exit_message)) },
                    confirmButton = {
                        TextButton(onClick = {
                            showExitConfirmation = false
                            webViewInstance?.stopLoading()
                            webViewInstance?.clearHistory()
                            webViewInstance?.removeAllViews()
                            webViewInstance?.destroy()
                            webViewInstance = null
                            finishAndRemoveTask()
                        }) {
                            Text(stringResource(R.string.pwa_exit_confirm))
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showExitConfirmation = false }) {
                            Text(stringResource(R.string.cancel))
                        }
                    }
                )
            }

            // 檔案選擇器回調處理
            val filePickerLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.GetContent()
            ) { uri: Uri? ->
                filePathCallback?.onReceiveValue(if (uri != null) arrayOf(uri) else null)
                filePathCallback = null
            }

            val viewModel: com.liferlighdow.iteration.viewmodel.MainViewModel = viewModel()
            val themeMode by viewModel.themeMode.collectAsState()
            val isAmoledBlack by viewModel.isAmoledBlack.collectAsState()
            val isMaterialYouEnabled by viewModel.isMaterialYouEnabled.collectAsState()
            val seedColor by viewModel.seedColor.collectAsState()
            val showStatusBar by viewModel.showStatusBar.collectAsState()
            val showNavigationBar by viewModel.showNavigationBar.collectAsState()
            val isLightWallpaper by viewModel.isLightWallpaper.collectAsState()
            val window = (LocalContext.current as? android.app.Activity)?.window

            LaunchedEffect(showStatusBar, showNavigationBar, isLightWallpaper) {
                window?.let { win ->
                    val windowInsetsController = WindowCompat.getInsetsController(win, win.decorView)
                    
                    // 根據桌布明暗設置狀態欄與導覽列圖示顏色
                    windowInsetsController.isAppearanceLightStatusBars = isLightWallpaper
                    windowInsetsController.isAppearanceLightNavigationBars = isLightWallpaper

                    if (showStatusBar) {
                        windowInsetsController.show(WindowInsetsCompat.Type.statusBars())
                    } else {
                        windowInsetsController.hide(WindowInsetsCompat.Type.statusBars())
                    }

                    if (showNavigationBar) {
                        windowInsetsController.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_DEFAULT
                        windowInsetsController.show(WindowInsetsCompat.Type.navigationBars())
                    } else {
                        windowInsetsController.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                        windowInsetsController.hide(WindowInsetsCompat.Type.navigationBars())
                    }
                }
            }

            IterationTheme(
                themeMode = themeMode,
                isAmoledBlack = isAmoledBlack,
                isMaterialYouEnabled = isMaterialYouEnabled,
                seedColor = seedColor
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        AndroidView(
                            modifier = Modifier.fillMaxSize().statusBarsPadding(),
                            factory = { context ->
                                WebView(context).apply {
                                    webView = this
                                    webViewInstance = this
                                    // 啟動硬體加速
                                    setLayerType(View.LAYER_TYPE_HARDWARE, null)
                                    
                                    settings.apply {
                                        javaScriptEnabled = true
                                        domStorageEnabled = true
                                        databaseEnabled = true
                                        loadsImagesAutomatically = true
                                        mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                                        setSupportZoom(true)
                                        builtInZoomControls = true
                                        displayZoomControls = false
                                        loadWithOverviewMode = true
                                        useWideViewPort = true
                                        allowFileAccess = false
                                        allowContentAccess = true
                                        javaScriptCanOpenWindowsAutomatically = true
                                        mediaPlaybackRequiresUserGesture = false
                                    }

                                    setDownloadListener { downloadUrl, _, _, _, _ ->
                                        try {
                                            val downloadIntent = Intent(Intent.ACTION_VIEW, Uri.parse(downloadUrl))
                                            startActivity(downloadIntent)
                                        } catch (e: Exception) {
                                            Toast.makeText(context, context.getString(R.string.toast_cannot_open_download_link), Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                    
                                    webViewClient = object : WebViewClient() {
                                        override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                                            val uri = request?.url ?: return false
                                            val scheme = uri.scheme?.lowercase() ?: return false
                                            if (scheme == "http" || scheme == "https") {
                                                return false
                                            }
                                            return try {
                                                val externalIntent = if (scheme == "intent") {
                                                    Intent.parseUri(uri.toString(), Intent.URI_INTENT_SCHEME)
                                                } else {
                                                    Intent(Intent.ACTION_VIEW, uri)
                                                }
                                                startActivity(externalIntent)
                                                true
                                            } catch (e: Exception) {
                                                true
                                            }
                                        }

                                        override fun onPageStarted(view: WebView?, url: String?, favicon: android.graphics.Bitmap?) {
                                            super.onPageStarted(view, url, favicon)
                                            pageError = null
                                        }

                                        override fun onReceivedError(
                                            view: WebView?,
                                            request: WebResourceRequest?,
                                            error: WebResourceError?
                                        ) {
                                            super.onReceivedError(view, request, error)
                                            if (request?.isForMainFrame == true) {
                                                pageError = error?.description?.toString() ?: getString(R.string.pwa_load_error)
                                            }
                                        }
                                    }
                                    
                                    webChromeClient = object : WebChromeClient() {
                                        override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                            super.onProgressChanged(view, newProgress)
                                            loadProgress = newProgress
                                        }

                                        override fun onReceivedTitle(view: WebView?, title: String?) {
                                            super.onReceivedTitle(view, title)
                                        }

                                        override fun onShowFileChooser(
                                            webView: WebView?,
                                            callback: ValueCallback<Array<Uri>>?,
                                            params: FileChooserParams?
                                        ): Boolean {
                                            this@PwaActivity.filePathCallback?.onReceiveValue(null)
                                            this@PwaActivity.filePathCallback = callback
                                            val mimeType = params?.acceptTypes
                                                ?.firstOrNull { it.isNotBlank() }
                                                ?: "*/*"
                                            filePickerLauncher.launch(mimeType)
                                            return true
                                        }

                                        override fun onPermissionRequest(request: PermissionRequest?) {
                                            val req = request ?: return
                                            val grantedResources = req.resources.filter { res ->
                                                when (res) {
                                                    PermissionRequest.RESOURCE_VIDEO_CAPTURE ->
                                                        PwaPermissionStore.isAllowed(context, url, PwaPermissionType.CAMERA)
                                                    PermissionRequest.RESOURCE_AUDIO_CAPTURE ->
                                                        PwaPermissionStore.isAllowed(context, url, PwaPermissionType.MICROPHONE)
                                                    else -> false
                                                }
                                            }.toTypedArray()

                                            if (grantedResources.isNotEmpty()) {
                                                req.grant(grantedResources)
                                            } else {
                                                req.deny()
                                            }
                                        }

                                        override fun onGeolocationPermissionsShowPrompt(
                                            origin: String?,
                                            callback: GeolocationPermissions.Callback?
                                        ) {
                                            val allowed = PwaPermissionStore.isAllowed(context, origin ?: url, PwaPermissionType.LOCATION)
                                            callback?.invoke(origin, allowed, false)
                                        }

                                        // 核心功能：支援影片全螢幕自動轉向
                                        override fun onShowCustomView(view: View?, callback: CustomViewCallback?) {
                                            if (customView != null) {
                                                callback?.onCustomViewHidden()
                                                return
                                            }
                                            // 進入全螢幕時轉向橫向
                                            requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
                                            customView = view
                                            customViewCallback = callback
                                        }

                                        override fun onHideCustomView() {
                                            if (customView == null) return
                                            // 退出全螢幕時回歸直向
                                            requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                                            customView = null
                                            customViewCallback = null
                                        }
                                    }
                                    
                                    loadUrl(if (!url.startsWith("http")) "https://$url" else url)
                                }
                            }
                        )

                        // 載入進度條
                        if (loadProgress in 1..99 && pageError == null) {
                            LinearProgressIndicator(
                                progress = { loadProgress / 100f },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .statusBarsPadding()
                                    .align(Alignment.TopCenter)
                            )
                        }

                        // 網頁載入失敗提示與重試
                        if (pageError != null) {
                            Surface(
                                modifier = Modifier.fillMaxSize().statusBarsPadding(),
                                color = MaterialTheme.colorScheme.background
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxSize().padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Spacer(modifier = Modifier.weight(1f))
                                    Text(
                                        text = stringResource(R.string.pwa_unable_to_load_page),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = pageError.orEmpty(),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Button(onClick = {
                                        pageError = null
                                        webView?.reload()
                                    }) {
                                        Text(stringResource(R.string.reload))
                                    }
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }

                        // 全螢幕影片覆蓋層
                        if (customView != null) {
                            AndroidView(
                                factory = { 
                                    (customView?.parent as? ViewGroup)?.removeView(customView)
                                    customView!! 
                                },
                                modifier = Modifier.fillMaxSize().background(Color.Black)
                            )
                        }
                    }
                }
            }
        }
    }

    /**
     * 設置多工介面的外觀 (TaskDescription)
     * 從磁碟快取中讀取 PWA 圖示並套用
     */
    private fun setupTaskDescription(label: String, uniqueId: String) {
        try {
            val fileSafeId = uniqueId.replace("/", "_").replace(":", "_").replace("@", "_")
            // 嘗試從磁碟快取找圖示 (這裡假設我們已經生成過快取了)
            val cacheDir = File(filesDir, "processed_icons")
            val iconFile = cacheDir.listFiles()?.find { it.name.startsWith("${fileSafeId}_") }
            
            val iconBitmap = if (iconFile != null && iconFile.exists()) {
                BitmapFactory.decodeFile(iconFile.absolutePath)
            } else null

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                // Android 9+ 使用繼承自 TaskDescription 的方式
                @Suppress("DEPRECATION")
                val td = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    ActivityManager.TaskDescription.Builder()
                        .setLabel(label)
                        .apply {
                            if (iconBitmap != null) {
                                // 修正 API 37 錯誤，改用標準的 Icon 物件
                                setIcon(android.graphics.drawable.Icon.createWithBitmap(iconBitmap))
                            }
                        }
                        .build()
                } else {
                    ActivityManager.TaskDescription(label, iconBitmap)
                }
                setTaskDescription(td)
            } else {
                @Suppress("DEPRECATION")
                setTaskDescription(ActivityManager.TaskDescription(label, iconBitmap))
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
