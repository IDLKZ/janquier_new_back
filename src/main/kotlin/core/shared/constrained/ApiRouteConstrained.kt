package kz.idl.core.shared.constrained

class ApiRouteConstrained {
    companion object{
        const val API = "/api"
        const val PAGINATE_API = "/paginate"
        const val ALL_API = "/all"
        const val CREATE_API = "/create"
        const val UPDATE_BY_ID_API = "/update/{id}"
        const val GET_BY_ID_API = "/get/{id}"
        const val DELETE_BY_ID_API = "/delete/{id}"
        const val RESTORE_BY_ID_API = "/restore/{id}"

        const val CREATE_BULK_API = "/bulk/create"
        const val UPDATE_BULK_API = "/bulk/update"
        const val DELETE_BULK_API = "/bulk/delete"
        const val RESTORE_BULK_API = "/bulk/restore"

        const val SIGN_IN_API = "/sign-in"
        const val SIGN_UP_API = "/sign-up"
        const val REFRESH_API = "/refresh"
        const val GET_ME_API = "/me"

        const val API_ROLES = "/api/roles"
        const val API_PERMISSIONS = "/api/permissions"
        const val API_ROLE_PERMISSIONS = "/api/role-permissions"
        const val API_FILE = "/api/files"
        const val API_USERS = "/users"
        const val API_AUTH_SESSIONS = "/auth-sessions"
        const val API_AUTH = "/auth"

        const val ROLE_TAG = "Roles-Роли"
        const val PERMISSION_TAG = "Permission-Разрешения"
        const val ROLE_PERMISSION_TAG = "Role-Permission-Роли-Разрешения"
        const val FILE_TAG = "File-Файловый сервис"
        const val USER_TAG = "Users-Пользователи"
        const val AUTH_SESSION_TAG = "Auth-Sessions-Сессии"
        const val AUTH_TAG = "Auth-Аутентификация"

        const val SOTA_TAG = "Sota - Сота"
        const val SOTA_URL = "/api/sota"
        const val SOTA_TOKEN_URL ="/auth/token"
        const val SOTA_TOURNAMENT_URL ="/registers/tournaments"
        const val SOTA_SCORE_TABLE_URL ="/public/v1/seasons/{seasonId}/score_table"
        const val SOTA_GAMES_URL ="/public/v1/games"

        const val SOTA_GAME_PLAYERS_URL = "/public/v1/games/{gameId}/players"
        const val SOTA_GAME_TEAMS_URL = "/public/v1/games/{gameId}/teams"
        const val SOTA_GAME_LINEUP_URL = "/public/v1/games/{gameId}/pre_game_lineup"

        //KFF API
        const val KFF_API_TAG = "Kff - КФФ"
        const val KFF_API_URL = "/api/kff"
        const val KFF_LEAGUE_URL = "/leagues"
        const val KFF_FUTURE_MATCHES_URL = "/future-matches/{leagueId}"
        const val KFF_PAST_MATCHES_URL = "/past-matches/{leagueId}"
        const val KFF_LEAGUE_COACHES_URL = "/leagues/{leagueId}/coaches"
        const val KFF_LEAGUE_PLAYERS_URL = "/leagues/{leagueId}/players"
        const val KFF_NEWS_URL = "/news"
        const val KFF_SINGLE_NEWS_URL = "/news/{newsId}"

    }
}