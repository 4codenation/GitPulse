package Com.Xtm26.GitPulse.Data.Model

data class Item(val Title: String, val Detail: String, val Time: String, val Target: String)

data class Profile(val Name: String, val Login: String, val Bio: String, val Avatar: String, val Stats: List<Pair<String, Int>>)

data class Repo(val Name: String, val Description: String, val Stats: List<Pair<String, Int>>, val Readme: String, val Commits: List<Item>)
