package Com.Xtm26.GitPulse.Core

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

enum class ThemeMode { System, Light, Dark }

class Preference(private val Source: SharedPreferences, private val Key: String, Default: String) {
    private var State by mutableStateOf(Source.getString(Key, Default) ?: Default)
    var Value: String
        get() = State
        set(Next) {
            State = Next
            Source.edit().putString(Key, Next).apply()
        }
}

class Store(Context: Context) {
    private val Source = Context.getSharedPreferences("Settings", 0)
    val Theme = Preference(Source, "Theme", ThemeMode.System.name)
    val User = Preference(Source, "Username", "MatrixTM26")
    val Token = Preference(Source, "Token", "")
    val Client = Preference(Source, "ClientId", "")
    val Language = Preference(Source, "Language", "English")
}
