package Com.Xtm26.GitPulse.Feature.Settings

import Com.Xtm26.GitPulse.Core.Store
import Com.Xtm26.GitPulse.Core.ThemeMode
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp

@Composable
fun SettingsScreen(Prefs: Store) {
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("Theme", style = MaterialTheme.typography.titleLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ThemeMode.entries.forEach { Mode ->
                FilterChip(Prefs.Theme.Value == Mode.name, { Prefs.Theme.Value = Mode.name }, { Text(Mode.name) })
            }
        }
        OutlinedTextField(value = Prefs.Token.Value, onValueChange = { Value -> Prefs.Token.Value = Value.trim() }, modifier = Modifier.fillMaxWidth(), label = { Text("GitHubToken") }, singleLine = true, visualTransformation = PasswordVisualTransformation())
    }
}
