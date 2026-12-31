package Com.Xtm26.GitPulse

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge

class MainActivity : ComponentActivity() {
    override fun onCreate(State: Bundle?) {
        super.onCreate(State)
        enableEdgeToEdge()
        setContent { AppTheme { MainScreen() } }
    }
}
