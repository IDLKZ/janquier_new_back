package kz.idl.core.config

import io.ktor.server.application.ApplicationEnvironment

data class SotaConfig(
    val timeoutSeconds: Int,
    val tokenSaveMinutes: Long,
    val baseUrl: String,
    val authApiUrl: String,
    val authUsername: String,
    val authPassword: String,
    val kzCountryId: Long,
    val countryUrl: String,
    val tournamentUrl: String,
    val gamesUrl: String,
    val gamesSaveMinutes: Long,
    val scoreTablesUrl: String,
    val scoreTableSaveMinute: Long,
    val gamePlayers: String,
    val gamePlayersSaveMinutes: Long,
    val gameTeams: String,
    val gameTeamsSaveMinutes: Long,
    val gameLineup: String,
    val gameLineupSaveMinutes: Long,
){
    init {
        require(timeoutSeconds > 0) { "timeoutSeconds must be positive." }
        require(tokenSaveMinutes > 0) { "tokenSaveMinutes must be positive." }
        require(gamesSaveMinutes > 0) { "games_save_minutes must be positive." }
        require(scoreTableSaveMinute > 0) { "score_table_save_minute must be positive." }
        require(gamePlayersSaveMinutes > 0) { "game_players_save_minutes must be positive." }
        require(gameTeamsSaveMinutes > 0) { "game_teams_save_minutes must be positive." }
        require(gameLineupSaveMinutes > 0) { "game_lineup_save_minutes must be positive." }

        // Исправленные проверки: требуем, чтобы НЕ БЫЛО пустым
        require(baseUrl.isNotBlank()) { "Sota Base URL must not be blank." }
        require(authApiUrl.isNotBlank()) { "Sota Auth Endpoint must not be blank." }
        require(authUsername.isNotBlank()) { "Sota Auth Username must not be blank." }
        require(authPassword.isNotBlank()) { "Sota Auth Password must not be blank." }
        require(gamesUrl.isNotBlank()) { "Sota Games Url must not be blank." }
        require(scoreTablesUrl.isNotBlank()) { "Sota Score Tables must not be blank." }
        require(gamePlayers.isNotBlank()) { "Sota Game Players Url must not be blank." }
        require(gameTeams.isNotBlank()) { "Sota Game Teams Url must not be blank." }
        require(gameLineup.isNotBlank()) { "Sota Game Lineup Url must not be blank." }
    }

    companion object {
        fun from(environment: ApplicationEnvironment): SotaConfig {
            val config = environment.config
            return SotaConfig(
                timeoutSeconds = config.property("sota.timeout_seconds").getString().toInt(),
                tokenSaveMinutes = config.property("sota.token_save_minutes").getString().toLong(),
                baseUrl = config.property("sota.base_url").getString(),
                authApiUrl = config.property("sota.auth_api_url").getString(),
                authUsername = config.property("sota.auth_username").getString(),
                authPassword = config.property("sota.auth_password").getString(),
                kzCountryId = config.property("sota.kz_country_id").getString().toLong(),
                countryUrl = config.property("sota.country_url").getString(),
                tournamentUrl = config.property("sota.tournament_url").getString(),
                gamesUrl = config.property("sota.games_url").getString(),
                scoreTablesUrl = config.property("sota.score_tables_url").getString(),
                gamesSaveMinutes = config.property("sota.games_save_minutes").getString().toLong(),
                scoreTableSaveMinute = config.property("sota.score_table_save_minute").getString().toLong(),
                gamePlayers = config.property("sota.game_players").getString(),
                gamePlayersSaveMinutes = config.property("sota.game_players_save_minutes").getString().toLong(),
                gameTeams = config.property("sota.game_teams").getString(),
                gameTeamsSaveMinutes = config.property("sota.game_teams_save_minutes").getString().toLong(),
                gameLineup = config.property("sota.game_lineup").getString(),
                gameLineupSaveMinutes = config.property("sota.game_lineup_save_minutes").getString().toLong(),
            )
        }
    }


}