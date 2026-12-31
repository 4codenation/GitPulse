package Com.Xtm26.GitPulse.Data.Remote

import Com.Xtm26.GitPulse.Data.Model.Item
import Com.Xtm26.GitPulse.Data.Model.Profile
import Com.Xtm26.GitPulse.Data.Model.Repo
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object GitHubClient {
    private val ValidPath = Regex("[A-Za-z0-9-]{1,39}(/[A-Za-z0-9._-]+)?")

    suspend fun FetchEvents(User: String, Token: String) =
        JSONArray(Request("users/${Check(User)}/events/public?per_page=50", Token)).Objects().map { Event ->
            val Name = Event.getJSONObject("repo").getString("name")
            Item(Name, Event.getString("type").removeSuffix("Event"), Event.getString("created_at"), Name)
        }

    suspend fun FetchRepos(User: String, Token: String) =
        JSONArray(Request("users/${Check(User)}/repos?sort=updated&per_page=100", Token)).Objects().map { Source ->
            val Detail = "${Source.Text("language")} ★ ${Source.getInt("stargazers_count")}"
            Item(Source.getString("name"), Detail.trim(), Source.getString("updated_at"), Source.getString("full_name"))
        }

    suspend fun FetchProfile(User: String, Token: String): Profile {
        val Source = JSONObject(Request("users/${Check(User)}", Token))
        val Stats = listOf("Followers" to "followers", "Following" to "following", "Repos" to "public_repos")
        return Profile(Source.Text("name"), Source.getString("login"), Source.Text("bio"), Source.getString("avatar_url"), Stats.map { (Label, Key) -> Label to Source.getInt(Key) })
    }

    suspend fun FetchRepo(Name: String, Token: String): Repo {
        val Base = "repos/${Check(Name)}"
        val Source = JSONObject(Request(Base, Token))
        val Readme = runCatching { Request("$Base/readme", Token, "application/vnd.github.raw+json") }.getOrDefault("NoReadme")
        val Commits = runCatching {
            JSONArray(Request("$Base/commits?per_page=10", Token)).Objects().map { Entry ->
                val Commit = Entry.getJSONObject("commit")
                val Author = Commit.getJSONObject("author")
                Item(Commit.getString("message").lineSequence().first(), Author.getString("name"), Author.getString("date"), Entry.getString("html_url"))
            }
        }.getOrDefault(emptyList())
        val Stats = listOf("Stars" to "stargazers_count", "Forks" to "forks_count", "Issues" to "open_issues_count")
        return Repo(Source.getString("name"), Source.Text("description"), Stats.map { (Label, Key) -> Label to Source.getInt(Key) }, Readme, Commits)
    }

    private fun Check(Path: String): String {
        require(ValidPath.matches(Path) && ".." !in Path) {
            "InvalidName"
        }
        return Path
    }

    private suspend fun Request(Path: String, Token: String, Accept: String = "application/vnd.github+json") = withContext(Dispatchers.IO) {
        val Connection = URL("https://api.github.com/$Path").openConnection() as HttpURLConnection
        try {
            Connection.connectTimeout = 10000
            Connection.readTimeout = 10000
            Connection.setRequestProperty("Accept", Accept)
            Connection.setRequestProperty("User-Agent", "GitPulse")
            if (Token.isNotBlank()) Connection.setRequestProperty("Authorization", "Bearer $Token")
            if (Connection.responseCode != 200) throw IOException("HttpError${Connection.responseCode}")
            Connection.inputStream.bufferedReader().use { Reader -> Reader.readText() }
        } finally {
            Connection.disconnect()
        }
    }

    private fun JSONArray.Objects() = List(length()) {
        Index -> getJSONObject(Index)
    }

    private fun JSONObject.Text(Key: String) = if (isNull(Key)) "" else getString(Key)
}
