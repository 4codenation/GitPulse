package Com.Xtm26.GitPulse

import Com.Xtm26.GitPulse.Ui.Navigation.AppRoot
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge

class MainActivity : ComponentActivity() {
    override fun onCreate(State: Bundle?) {
        super.onCreate(State)
        enableEdgeToEdge()
        setContent { AppRoot() }
    }
}
