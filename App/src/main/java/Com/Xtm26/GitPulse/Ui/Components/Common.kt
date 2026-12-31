package Com.Xtm26.GitPulse.Ui.Components

import Com.Xtm26.GitPulse.Data.Model.Item
import android.text.format.DateUtils
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import java.time.Instant

@Composable
fun <T> Loader(Key: Any, Load: suspend () -> T, Content: @Composable (T) -> Unit) {
    var State by remember(Key) {
        mutableStateOf<Result<T>?>(null)
    }
    LaunchedEffect(Key) {
        State = runCatching { Load() }
    }
    Crossfade(State, label = "Load") {
        Current ->
        if (Current != null && Current.isSuccess) {
            Content(Current.getOrThrow())
        } else {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                if (Current == null) CircularProgressIndicator() else Text(Current.exceptionOrNull()?.message ?: "LoadFailed")
            }
        }
    }
}

@Composable
fun ItemCard(Entry: Item, OnClick: () -> Unit) {
    val Colors = MaterialTheme.colorScheme
    Card(onClick = OnClick, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Colors.surface), border = BorderStroke(1.dp, Colors.outlineVariant)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(Entry.Title, style = MaterialTheme.typography.titleMedium)
            Text(Entry.Detail, color = Colors.primary, style = MaterialTheme.typography.bodySmall)
            Text(DateUtils.getRelativeTimeSpanString(Instant.parse(Entry.Time).toEpochMilli()).toString(), color = Colors.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
fun ItemList(Entries: List<Item>, OnOpen: (String) -> Unit) {
    if (Entries.isEmpty()) Text("NoData")
    LazyColumn(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items(Entries) {
            Entry -> ItemCard(Entry) {
                OnOpen(Entry.Target)
            }
        }
    }
}

@Composable
fun Stat(Label: String, Value: Int) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text("$Value", style = MaterialTheme.typography.headlineMedium)
        Text(Label, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
fun Composer(Value: String, OnChange: (String) -> Unit, OnSubmit: () -> Unit) {
    OutlinedTextField(
        value = Value,
        onValueChange = OnChange,
        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
        placeholder = { Text("Username") },
        singleLine = true,
        shape = RoundedCornerShape(28.dp),
        trailingIcon = { FilledIconButton(OnSubmit) {
            Icon(Icons.Outlined.ArrowUpward, "Search")
        } },
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { OnSubmit() })
    )
}
