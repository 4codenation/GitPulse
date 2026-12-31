package Com.Xtm26.GitPulse.Feature.Detail

import Com.Xtm26.GitPulse.Data.Model.Repo
import Com.Xtm26.GitPulse.Data.Remote.GitHubClient
import Com.Xtm26.GitPulse.Ui.Components.ItemCard
import Com.Xtm26.GitPulse.Ui.Components.Loader
import Com.Xtm26.GitPulse.Ui.Components.Stat
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun DetailScreen(Name: String, Token: String, Reload: Int, OnWeb: (String) -> Unit) {
    Loader(listOf(Name, Reload), { GitHubClient.FetchRepo(Name, Token) }) {
        Source ->
        LazyColumn(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(Source.Name, style = MaterialTheme.typography.headlineMedium)
                    Text(Source.Description)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        Source.Stats.forEach { (Label, Value) -> Stat(Label, Value) }
                    }
                    FilledTonalButton({ OnWeb("https://github.com/$Name") }) {
                        Text("BrowseCode")
                    }
                }
            }
            items(Source.Commits) {
                Commit -> ItemCard(Commit) {
                    OnWeb(Commit.Target)
                }
            }
            item { Text(Source.Readme, style = MaterialTheme.typography.bodySmall) }
        }
    }
}
