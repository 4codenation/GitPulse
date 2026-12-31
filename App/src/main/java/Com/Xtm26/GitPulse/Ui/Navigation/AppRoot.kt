package Com.Xtm26.GitPulse.Ui.Navigation

import Com.Xtm26.GitPulse.Core.Lang
import Com.Xtm26.GitPulse.Core.Store
import Com.Xtm26.GitPulse.Data.Model.Profile
import Com.Xtm26.GitPulse.Feature.Code.CodeScreen
import Com.Xtm26.GitPulse.Feature.Stats.StatsScreen
import Com.Xtm26.GitPulse.Ui.Components.Liquid
import android.app.Activity
import android.content.Context
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

private data class Route(val Tab: Page, val Name: String, val Path: String?, val Url: String)

@Composable
fun AppRoot() {
    val Context = LocalContext.current
    val Prefs = remember { Store(Context.applicationContext) }
    Lang.Code = Prefs.Language.Value
    val SystemDark = isSystemInDarkTheme()
    val Dark = when (Prefs.Theme.Value) {
        "Light" -> false
        "Dark" -> true
        else -> SystemDark
    }
    var Selected by rememberSaveable { mutableStateOf(Page.Activity) }
    var Detail by rememberSaveable { mutableStateOf("") }
    var Path by rememberSaveable { mutableStateOf<String?>(null) }
    var Web by rememberSaveable { mutableStateOf("") }
    var Input by rememberSaveable(Prefs.User.Value) {
        mutableStateOf(Prefs.User.Value)
    }
    var Reload by remember { mutableIntStateOf(0) }
    val Nested = Detail.isNotEmpty() || Web.isNotEmpty()

    fun Back() {
        val Current = Path
        when {
            Web.isNotEmpty() -> Web = ""
            Current == null -> Detail = ""
            Current.isEmpty() -> Path = null
            else -> Path = Current.substringBeforeLast('/', "")
        }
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
            Liquid()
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
                    AnimatedContent(
                        Route(Selected, Detail, Path, Web),
                        Modifier.weight(1f).fillMaxWidth(),
                        transitionSpec = {
                            (fadeIn(tween(400)) + scaleIn(spring(0.6f), 0.92f) + slideInVertically(spring(0.7f)) {
                                Height -> Height / 10
                            }) togetherWith
                            (fadeOut(tween(150)) + scaleOut(targetScale = 1.04f))
                        },
                        label = "Page"
                    ) {
                        Target ->
                        val Folder = Target.Path
                        when {
                            Target.Url.isNotEmpty() -> WebScreen(Target.Url)
                            Folder != null -> CodeScreen(Target.Name, Folder, Prefs.Token.Value, Reload) {
                                Next -> Path = Next
                            }
                            Target.Name.isNotEmpty() -> DetailScreen(Target.Name, Prefs.Token.Value, Reload, { Path = "" }) {
                                Next -> Web = Next
                            }
                            Target.Tab == Page.Profile -> ProfileScreen(Prefs, Reload)
                            Target.Tab == Page.Stats -> StatsScreen(Prefs, Reload)
                            Target.Tab == Page.Settings -> SettingsScreen(Prefs) {
                                Next -> Web = Next
                            } else -> FeedScreen(Prefs, Target.Tab, Reload) {
                                Next -> Detail = Next
                            }
                        }
                    }
                    if (!Nested && Selected != Page.Inbox && Selected != Page.Settings) Composer(Input, { Value -> Input = Value }) {
                        Prefs.User.Value = Input.trim()
                        Reload++
                    }
                    if (Web.isEmpty()) Spacer(Modifier.height(104.dp))
                }
                if (Web.isEmpty()) Dock(Selected, Modifier.align(Alignment.BottomCenter).padding(bottom = 8.dp)) {
                    Next ->
                    Selected = Next
                    Detail = ""
                    Path = null
                }
            }
        }
    }
}
