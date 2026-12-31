package Com.Xtm26.GitPulse.Feature.Profile

import Com.Xtm26.GitPulse.Core.Store
import Com.Xtm26.GitPulse.Data.Model.Profile
import Com.Xtm26.GitPulse.Data.Remote.GitHubClient
import Com.Xtm26.GitPulse.Ui.Components.Loader
import Com.Xtm26.GitPulse.Ui.Components.Stat
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage

@Composable
fun ProfileScreen(Prefs: Store, Reload: Int) {
    val User = Prefs.User.Value
    Loader(listOf(User, Reload), { GitHubClient.FetchProfile(User, Prefs.Token.Value) }) {
        Owner ->
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            AsyncImage(Owner.Avatar, Owner.Login, Modifier.size(112.dp).clip(CircleShape))
            Text(Owner.Name.ifEmpty { Owner.Login }, style = MaterialTheme.typography.headlineMedium)
            Text("@${Owner.Login}", color = MaterialTheme.colorScheme.primary)
            Text(Owner.Bio)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                Owner.Stats.forEach { (Label, Value) -> Stat(Label, Value) }
            }
        }
    }
}
