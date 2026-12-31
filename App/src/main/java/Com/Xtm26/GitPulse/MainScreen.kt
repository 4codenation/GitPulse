package Com.Xtm26.GitPulse

import android.text.format.DateUtils
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.Instant
import kotlinx.coroutines.CancellationException

@Composable
fun MainScreen() {
    val Context = LocalContext.current
    val Focus = LocalFocusManager.current
    val Settings = remember { Context.getSharedPreferences("Settings", 0) }
    var Input by rememberSaveable { mutableStateOf(Settings.getString("Username", "MatrixTM26").orEmpty()) }
    var User by rememberSaveable { mutableStateOf(Input) }
    var Selected by rememberSaveable { mutableStateOf(Tab.Activity) }
    var Reload by remember { mutableIntStateOf(0) }
    var Items by remember { mutableStateOf(emptyList<Item>()) }
    var Loading by remember { mutableStateOf(false) }
    var Message by remember { mutableStateOf<Int?>(null) }

    LaunchedEffect(User, Selected, Reload) {
        Loading = true
        Message = null
        Items = emptyList()
        try {
            Items = GitHubClient.Fetch(User, Selected)
            Settings.edit().putString("Username", User).apply()
            if (Items.isEmpty()) Message = R.string.Empty
        } catch (Error: CancellationException) {
            throw Error
        } catch (Error: ApiError) {
            Message = when (Error.Code) {
                404 -> R.string.NotFound
                403,
                429 -> R.string.RateLimit
                else -> R.string.Offline
            }
        } catch (Error: Exception) {
            Message = R.string.Offline
        }
        Loading = false
    }

    Scaffold(
        bottomBar = {
            Composer(Input, { Value -> Input = Value }) {
                User = Input.trim()
                Reload++
                Focus.clearFocus()
            }
        }
    ) {
        Insets ->
        Box(Modifier.fillMaxSize().padding(Insets), contentAlignment = Alignment.TopCenter) {
            Column(Modifier.widthIn(max = 720.dp).fillMaxSize().padding(horizontal = 16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(User, Modifier.weight(1f).padding(vertical = 12.dp), fontFamily = FontFamily.Serif, fontSize = 30.sp, maxLines = 1)
                    IconButton({ Reload++ }) {
                        Icon(Icons.Outlined.Refresh, stringResource(R.string.Refresh))
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Tab.entries.forEach { Entry ->
                        FilterChip(selected = Selected == Entry, onClick = { Selected = Entry }, label = { Text(Entry.name) })
                    }
                }
                if (Loading) LinearProgressIndicator(Modifier.fillMaxWidth())
                Message?.let { Id -> Text(stringResource(Id), Modifier.padding(vertical = 24.dp)) }
                LazyColumn(Modifier.fillMaxSize()) {
                    items(Items) {
                        Entry -> ItemRow(Entry)
                    }
                }
            }
        }
    }
}

@Composable
private fun ItemRow(Entry: Item) {
    val Browser = LocalUriHandler.current
    ListItem(headlineContent = { Text(Entry.Title) }, supportingContent = { Text(Entry.Detail + FormatTime(Entry.Time)) }, leadingContent = { Icon(IconFor(Entry.Type), null, tint = MaterialTheme.colorScheme.primary) }, colors = ListItemDefaults.colors(containerColor = Color.Transparent), modifier = Modifier.clickable { Browser.openUri(Entry.Link) })
    HorizontalDivider()
}

private fun FormatTime(Value: String) =
    if (Value.isEmpty()) "" else "\n" + DateUtils.getRelativeTimeSpanString(Instant.parse(Value).toEpochMilli())

private fun IconFor(Type: String) = when (Type) {
    "Push" -> Icons.Outlined.Upload
    "Watch" -> Icons.Outlined.Star
    "Create" -> Icons.Outlined.Add
    "Delete" -> Icons.Outlined.Delete
    "Issues",
    "IssueComment" -> Icons.Outlined.BugReport
    "Repo" -> Icons.Outlined.Folder
    "Profile" -> Icons.Outlined.Person
    else -> Icons.Outlined.Code
}

@Composable
private fun Composer(Value: String, OnChange: (String) -> Unit, OnSubmit: () -> Unit) {
    Box(Modifier.fillMaxWidth().navigationBarsPadding().imePadding().padding(12.dp), contentAlignment = Alignment.Center) {
        Surface(Modifier.widthIn(max = 720.dp), shape = RoundedCornerShape(28.dp), shadowElevation = 4.dp) {
            Row(Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                TextField(value = Value, onValueChange = OnChange, modifier = Modifier.weight(1f), placeholder = { Text(stringResource(R.string.Username)) }, singleLine = true, keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search), keyboardActions = KeyboardActions(onSearch = { OnSubmit() }), colors = TextFieldDefaults.colors(focusedContainerColor = Color.Transparent, unfocusedContainerColor = Color.Transparent, focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent))
                FilledIconButton(OnSubmit) {
                    Icon(Icons.Outlined.ArrowUpward, stringResource(R.string.Search))
                }
            }
        }
    }
}
