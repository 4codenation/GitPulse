package Com.Xtm26.GitPulse

import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

enum class Tab {
    Activity, Repos, Profile
}

data class Item(val Title: String, val Detail: String, val Time: String, val Link: String, val Type: String)

class ApiError(val Code: Int) : Exception()

object GitHubClient {
    private val ValidUser = Regex("[A-Za-z0-9-]{1,39}")

    suspend fun Fetch(User: String, Selected: Tab): List<Item> = withContext(Dispatchers.IO) {
        if (!ValidUser.matches(User)) throw ApiError(404)
        when (Selected) {
            Tab.Activity -> ParseEvents(JSONArray(Request("$User/events/public?per_page=50")))
            Tab.Repos -> ParseRepos(JSONArray(Request("$User/repos?sort=updated&per_page=50")))
            Tab.Profile -> ParseProfile(JSONObject(Request(User)))
        }
    }

    private fun Request(Path: String): String {
        val Connection = URL("https://api.github.com/users/$Path").openConnection() as HttpURLConnection
        try {
            Connection.connectTimeout = 10000
            Connection.readTimeout = 10000
            Connection.setRequestProperty("Accept", "application/vnd.github+json")
            Connection.setRequestProperty("User-Agent", "GitPulse")
            if (Connection.responseCode != 200) throw ApiError(Connection.responseCode)
            return Connection.inputStream.bufferedReader().use { Reader -> Reader.readText() }
        } finally {
            Connection.disconnect()
        }
    }

    private fun ParseEvents(Source: JSONArray) = Source.Objects().map { Event ->
        val Repo = Event.getJSONObject("repo").getString("name")
        val Type = Event.getString("type").removeSuffix("Event")
        val Payload = Event.getJSONObject("payload")
        val Extra = Payload.Text("action").ifEmpty { Payload.Text("ref").removePrefix("refs/heads/") }
        Item(Repo, "$Type $Extra", Event.getString("created_at"), "https://github.com/$Repo", Type)
    }

    private fun ParseRepos(Source: JSONArray) = Source.Objects().map { Repo ->
        val Detail = "${Repo.Text("language")}  ★ ${Repo.getInt("stargazers_count")}  ⑂ ${Repo.getInt("forks_count")}"
        Item(Repo.getString("name"), Detail.trim(), Repo.getString("updated_at"), Repo.getString("html_url"), "Repo")
    }

    private fun ParseProfile(User: JSONObject): List<Item> {
        val Link = User.getString("html_url")
        return listOf("Name" to User.Text("name"), "Bio" to User.Text("bio"), "Followers" to User.getInt("followers").toString(), "Following" to User.getInt("following").toString(), "PublicRepos" to User.getInt("public_repos").toString()).map { (Label, Value) -> Item(Value.ifEmpty { "-" }, Label, "", Link, "Profile") }
    }

    private fun JSONArray.Objects() = List(length()) {
        Index -> getJSONObject(Index)
    }

    private fun JSONObject.Text(Key: String) = if (isNull(Key)) "" else getString(Key)
}
