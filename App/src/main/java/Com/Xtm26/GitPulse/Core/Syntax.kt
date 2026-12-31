package Com.Xtm26.GitPulse.Core

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString

object Syntax {
    private const val Keywords = "abstract|as|async|await|break|case|catch|class|const|continue|def|default|do|else|enum|export|extends|false|final|finally|fn|for|from|fun|func|function|if|impl|implements|import|in|interface|is|let|match|mut|new|nil|null|None|object|override|package|private|protected|public|return|self|static|struct|super|switch|this|throw|trait|true|True|False|try|type|use|val|var|void|when|where|while|yield|int|string|bool"
    private const val Strings = """"[^"\\\n]*+(?:\\.[^"\\\n]*+)*+"|'[^'\\\n]*+(?:\\.[^'\\\n]*+)*+'"""

    fun Paint(Code: String, File: String, Dark: Boolean): AnnotatedString {
        if (Code.length > 60000) return AnnotatedString(Code)
        val Hash = File.substringAfterLast('.') in setOf("py", "sh", "yml", "yaml", "rb", "toml", "properties")
        val Comment = if (Hash) "#[^\n]*" else """//[^\n]*|/\*[\s\S]*?\*/|<!--[\s\S]*?-->"""
        val Pattern = Regex("""($Comment)|($Strings)|\b(\d+(?:\.\d+)?)\b|\b($Keywords)\b""")
        val Shades = if (Dark) listOf(0xFF8B949E, 0xFFA5D6FF, 0xFF79C0FF, 0xFFFF7B72) else listOf(0xFF59636E, 0xFF0A3069, 0xFF0550AE, 0xFFCF222E)
        return buildAnnotatedString {
            append(Code)
            Pattern.findAll(Code).forEach { Match ->
                val Group = (1..4).first { Index -> Match.groups[Index] != null }
                addStyle(SpanStyle(color = Color(Shades[Group - 1])), Match.range.first, Match.range.last + 1)
            }
        }
    }

    fun Language(File: String) = mapOf(
        "kt" to "Kotlin", "kts" to "Kotlin", "java" to "Java", "js" to "JavaScript", "ts" to "TypeScript", "py" to "Python",
        "go" to "Go", "rs" to "Rust", "c" to "C", "cpp" to "C++", "sh" to "Shell", "html" to "HTML", "css" to "CSS", "svelte" to "Svelte"
    )[File.substringAfterLast('.')].orEmpty()
}
