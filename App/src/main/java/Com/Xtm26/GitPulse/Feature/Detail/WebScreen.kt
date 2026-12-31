package Com.Xtm26.GitPulse.Feature.Detail

import android.content.Context
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView

@Composable
fun WebScreen(Url: String) {
    AndroidView(
        factory = { Context ->
            WebView(Context).apply {
                settings.javaScriptEnabled = true
                webViewClient = WebViewClient()
                loadUrl(Url)
            }
        },
        modifier = Modifier.fillMaxSize()
    )
}
