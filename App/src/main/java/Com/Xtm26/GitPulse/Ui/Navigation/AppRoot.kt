package Com.Xtm26.GitPulse.Ui.Navigation

import Com.Xtm26.GitPulse.Core.Store
import Com.Xtm26.GitPulse.Data.Model.Profile
import Com.Xtm26.GitPulse.Feature.About.AboutScreen
import Com.Xtm26.GitPulse.Feature.Detail.DetailScreen
import Com.Xtm26.GitPulse.Feature.Detail.WebScreen
import Com.Xtm26.GitPulse.Feature.Feed.FeedScreen
import Com.Xtm26.GitPulse.Feature.Profile.ProfileScreen
import Com.Xtm26.GitPulse.Feature.Settings.SettingsScreen
import Com.Xtm26.GitPulse.Ui.Components.Composer
import Com.Xtm26.GitPulse.Ui.Components.Dock
import Com.Xtm26.GitPulse.Ui.Components.Page
import Com.Xtm26.GitPulse.Ui.Theme.AppTheme
import android.app.Activity
import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

@Composable
fun AppRoot() {
    val Context = LocalContext.current
    val Prefs = remember { Store(Context.applicationContext) }
    val SystemDark = isSystemInDarkTheme()
    val Dark = when (Prefs.Theme.Value) {
        "Light" -> false
        "Dark" -> true
        else -> SystemDark
    }
    var Selected by rememberSaveable { mutableStateOf(Page.Activity) }
    var Detail by rememberSaveable { mutableStateOf("") }
    var Web by rememberSaveable { mutableStateOf("") }
    var Input by rememberSaveable { mutableStateOf(Prefs.User.Value) }
    var Reload by remember { mutableIntStateOf(0) }
    val Nested = Detail.isNotEmpty() || Web.isNotEmpty()
    val Back = {
        if (Web.isNotEmpty()) Web = "" else Detail = ""
    }
    BackHandler(Nested) {
        Back()
    }

    val View = LocalView.current
    SideEffect {
        WindowCompat.getInsetsController((View.context as Activity).window, View).apply {
            isAppearanceLightStatusBars = !Dark
            isAppearanceLightNavigationBars = !Dark
        }
    }

    AppTheme(Dark) {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Box(Modifier.safeDrawingPadding(), contentAlignment = Alignment.TopCenter) {
                Column(Modifier.widthIn(max = 720.dp).fillMaxSize().padding(horizontal = 16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (Nested) IconButton({ Back() }) {
                            Icon(Icons.Outlined.ArrowBack, "Back")
                        }
                        Text(Selected.name, Modifier.weight(1f).padding(vertical = 12.dp), style = MaterialTheme.typography.headlineLarge)
                        IconButton({ Reload++ }) {
                            Icon(Icons.Outlined.Refresh, "Refresh")
                        }
                        IconButton({ Prefs.Theme.Value = if (Dark) "Light" else "Dark" }) {
                            AnimatedContent(Dark, transitionSpec = { (scaleIn() + fadeIn()) togetherWith (scaleOut() + fadeOut()) }, label = "Mode") {
                                Night ->
                                Icon(if (Night) Icons.Outlined.LightMode else Icons.Outlined.DarkMode, "Theme")
                            }
                        }
                    }
                    AnimatedContent(Triple(Selected, Detail, Web), Modifier.weight(1f).fillMaxWidth(), transitionSpec = { (fadeIn(tween(350)) + slideInVertically { Height -> Height / 12 } + scaleIn(initialScale = 0.96f)) togetherWith fadeOut(tween(120)) }, label = "Page") {
                        (Current, Name, Url) ->
                        when {
                            Url.isNotEmpty() -> WebScreen(Url)
                            Name.isNotEmpty() -> DetailScreen(Name, Prefs.Token.Value, Reload) {
                                Next -> Web = Next
                            }
                            Current == Page.Profile -> ProfileScreen(Prefs, Reload)
                            Current == Page.Settings -> SettingsScreen(Prefs)
                            Current == Page.About -> AboutScreen { Next -> Web = Next } else -> FeedScreen(Prefs, Current, Reload) {
                                Next -> Detail = Next
                            }
                        }
                    }
                    if (!Nested && Selected <= Page.Profile) Composer(Input, { Value -> Input = Value }) {
                        Prefs.User.Value = Input.trim()
                        Reload++
                    }
                    if (Web.isEmpty()) Spacer(Modifier.height(104.dp))
                }
                if (Web.isEmpty()) Dock(Selected, Modifier.align(Alignment.BottomCenter).padding(bottom = 8.dp)) {
                    Next ->
                    Selected = Next
                    Detail = ""
                }
            }
        }
    }
}
