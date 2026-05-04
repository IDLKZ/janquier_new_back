package kz.idl.core.config

import io.ktor.server.application.ApplicationEnvironment

data class KffApiConfig(
    val baseUrl : String,
    val bearerToken : String,
    val nationalLeagues: String,
    val nationalLeagueSaveMinutes: Long,
    val leagueFutureMatches: String,
    val leagueFutureMatchesSavesMinutes: Long,
    val leaguePastMatches: String,
    val leaguePastMatchesSavesMinutes: Long,
    val leagueCoaches: String,
    val leagueCoachesSaveMinutes: Long,
    val leaguePlayers: String,
    val leaguePlayersSaveMinutes: Long,
    val news: String,
    val newsById: String,
    val timeoutSeconds: Long,
){
    init {
        //Url and Path
        require(baseUrl.isNotEmpty()) { "baseUrl must not be empty" }
        require(bearerToken.isNotEmpty()) { "bearerToken must not be empty" }
        require(nationalLeagues.isNotEmpty()) { "nationalLeagues must not be empty" }
        require(leagueFutureMatches.isNotEmpty()) { "leagueFutureMatches must not be empty" }
        require(leaguePastMatches.isNotEmpty()) { "leaguePastMatches must not be empty" }
        require(leagueCoaches.isNotEmpty()) { "leagueCoaches must not be empty" }
        require(leaguePlayers.isNotEmpty()) { "leaguePlayers must not be empty" }
        require(news.isNotEmpty()) { "news must not be empty" }
        require(newsById.isNotEmpty()) { "newsById must not be empty" }
        //Long
        require(nationalLeagueSaveMinutes > 0) { "nationalLeagueSaveMinutes must be greater than zero" }
        require(leagueCoachesSaveMinutes > 0) { "leagueCoachesSaveMinutes must be greater than zero" }
        require(leaguePlayersSaveMinutes > 0) { "leaguePlayersSaveMinutes must be greater than zero" }
        require(leagueFutureMatchesSavesMinutes > 0) { "leagueFutureMatchesSavesMinutes must be greater than zero" }
        require(leaguePastMatchesSavesMinutes > 0) { "leaguePastMatchesSavesMinutes must be greater than zero" }
    }
    
    companion object {
        fun from(environment: ApplicationEnvironment):KffApiConfig{
            val config = environment.config
            return KffApiConfig(
                baseUrl = config.property("kff.base_url").getString(),
                bearerToken = config.property("kff.bearer_token").getString(),
                nationalLeagues = config.property("kff.national_leagues").getString(),
                nationalLeagueSaveMinutes = config.property("kff.national_league_save_minutes").getString().toLong(),
                leagueFutureMatches = config.property("kff.league_future_matches").getString(),
                leaguePastMatches = config.property("kff.league_past_matches").getString(),
                leagueCoaches = config.property("kff.league_coaches").getString(),
                leagueCoachesSaveMinutes = config.property("kff.league_coaches_save_minutes").getString().toLong(),
                leaguePlayers = config.property("kff.league_players").getString(),
                leaguePlayersSaveMinutes = config.property("kff.league_players_save_minutes").getString().toLong(),
                news = config.property("kff.news").getString(),
                newsById = config.property("kff.news_by_id").getString(),
                timeoutSeconds = config.property("kff.timeout_seconds").getString().toLong(),
                leagueFutureMatchesSavesMinutes = config.property("kff.league_future_matches_save_minutes").getString().toLong(),
                leaguePastMatchesSavesMinutes = config.property("kff.league_past_matches_save_minutes").getString().toLong(),
            )
        }
    }
}