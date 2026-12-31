package Com.Xtm26.GitPulse.Feature.About

import Com.Xtm26.GitPulse.R
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp

@Composable
fun AboutScreen(OnWeb: (String) -> Unit) {
    Column(
        Modifier.fillMaxWidth().padding(vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(painterResource(R.drawable.logo), "Logo", Modifier.size(96.dp))
        Text("GitPulse", style = MaterialTheme.typography.headlineLarge)
        Text("Version 3.0")
        Text("Teuku Maulana")
        FilledTonalButton({ OnWeb("https://xtm26.vercel.app") }) { Text("Portfolio") }
    }
}
