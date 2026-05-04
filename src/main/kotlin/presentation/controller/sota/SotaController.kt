package kz.idl.presentation.controller.sota

import kz.idl.domain.dto.sota.SotaGameDTO
import kz.idl.domain.use_case.sota.query.GetSotaGamesUseCase
import kz.idl.domain.use_case.sota.query.GetSotaMatchLineupUseCase
import kz.idl.domain.use_case.sota.query.GetSotaPlayerStatsUseCase
import kz.idl.domain.use_case.sota.query.GetSotaScoreTablesUseCase
import kz.idl.domain.use_case.sota.query.GetSotaTeamStatsUseCase
import kz.idl.infrastructure.filter.sota.sota_games.SotaGameQueryParameter
import kz.idl.infrastructure.filter.sota.sota_match.SotaMatchLineupResponseDTO
import kz.idl.infrastructure.filter.sota.sota_match.SotaPlayerStatsResponseDTO
import kz.idl.infrastructure.filter.sota.sota_match.SotaTeamStatsResponseDTO
import kz.idl.infrastructure.filter.sota.sota_score_table.SotaScoreTableResponseDTO
import io.ktor.server.routing.Route
import kz.idl.presentation.controller.BaseController
import io.github.smiley4.ktoropenapi.get
import io.ktor.server.routing.route
import kz.idl.infrastructure.filter.sota.sota_games.SotaGameFilter
import kz.idl.core.localization.localeFromHeader
import kz.idl.core.shared.constrained.ApiRouteConstrained
import kz.idl.core.shared.utils.ApiResponseHelper.success
import kz.idl.domain.dto.sota.SotaTokenDTO
import kz.idl.domain.dto.sota.SotaTournamentDTO
import kz.idl.domain.openapi.ParameterConfiguration.Companion.getId
import kz.idl.domain.openapi.ParameterConfiguration.Companion.getGameId
import kz.idl.domain.openapi.ParameterConfiguration.Companion.getRefreshBoolean
import kz.idl.domain.openapi.badRequest
import kz.idl.domain.openapi.customIdPath
import kz.idl.domain.openapi.fromFilter
import kz.idl.domain.openapi.getStringId
import kz.idl.domain.openapi.internalError
import kz.idl.domain.openapi.okWrapped
import kz.idl.domain.openapi.refreshQueryParameter
import kz.idl.domain.openapi.withLocaleHeader
import kz.idl.domain.use_case.sota.query.SotaGetTokenUseCase
import kz.idl.domain.use_case.sota.query.SotaTournamentUseCase
import kz.idl.infrastructure.filter.sota.SotaTournamentFilter
import kz.idl.infrastructure.filter.sota.SotaTournamentQueryParameter
import org.koin.core.component.inject

class SotaController : BaseController() {

    val sotaGetTokenUseCase by inject<SotaGetTokenUseCase>()
    val sotaTournamentUseCase by inject<SotaTournamentUseCase>()
    val getSotaScoreTablesUseCase by inject<GetSotaScoreTablesUseCase>()
    val getSotaGamesUseCase by inject<GetSotaGamesUseCase>()
    val getSotaPlayerStatsUseCase by inject<GetSotaPlayerStatsUseCase>()
    val getSotaTeamStatsUseCase by inject<GetSotaTeamStatsUseCase>()
    val getSotaMatchLineupUseCase by inject<GetSotaMatchLineupUseCase>()

    override fun register(route: Route, routeName: String) {
        route.route(routeName) {
            //Token
            get(
                path = ApiRouteConstrained.SOTA_TOKEN_URL,
                builder = {
                    tags(ApiRouteConstrained.SOTA_TAG)
                    summary = "Получить bearer token"
                    description = "Получение bearer token"
                    request {
                        withLocaleHeader()
                        refreshQueryParameter()
                    }
                    response {
                        okWrapped<SotaTokenDTO>()
                        badRequest()
                        internalError()
                    }
                },
                body = {
                    val refresh = call.parameters.getRefreshBoolean()
                    val result = sotaGetTokenUseCase.invoke(refresh)
                    call.success(result)
                }
            )
            //Tournaments
            get(
                path = ApiRouteConstrained.SOTA_TOURNAMENT_URL,
                builder = {
                    tags(ApiRouteConstrained.SOTA_TAG)
                    summary = "Получить список турниров"
                    description = "Получение всех списков турниров"
                    request {
                        withLocaleHeader()
                        fromFilter(SotaTournamentFilter::class)
                    }
                    response {
                        okWrapped<List<SotaTournamentDTO>>()
                        badRequest()
                        internalError()
                    }
                },
                body = {
                    val local = call.localeFromHeader().code
                    val filter = SotaTournamentQueryParameter().fromParameter(call.parameters)
                    val result = sotaTournamentUseCase(local, filter)
                    call.success(result)
                }
            )
            //Games
            get(
                path = ApiRouteConstrained.SOTA_GAMES_URL,
                builder = {
                    tags(ApiRouteConstrained.SOTA_TAG)
                    summary = "Получить игры"
                    description = "Игры через id сезона и id турнира"
                    request {
                        withLocaleHeader()
                        fromFilter(SotaGameFilter::class)
                    }
                    response {
                        okWrapped<List<SotaGameDTO>>()
                        badRequest()
                        internalError()
                    }
                },
                body = {
                    val local = call.localeFromHeader()
                    val refresh = call.parameters.getRefreshBoolean()
                    val filter = SotaGameQueryParameter().fromParameter(call.parameters)
                    val response = getSotaGamesUseCase(lang = local.code, filter=filter, refresh = refresh)
                    call.success(response)
                }
            )
            //Score Tables
            get(
                path = ApiRouteConstrained.SOTA_SCORE_TABLE_URL,
                builder = {
                    tags(ApiRouteConstrained.SOTA_TAG)
                    summary="Получить турнирную таблицу"
                    description = "Получить турнирную таблицу через id сезона"
                    request {
                        withLocaleHeader()
                        customIdPath("seasonId","Идентификатор сезона Sota")
                        refreshQueryParameter()
                    }
                    response {
                        okWrapped<SotaScoreTableResponseDTO>()
                        badRequest()
                        internalError()
                    }
                },
                body = {
                    val locale = call.localeFromHeader().code
                    val seasonId = call.parameters.getId("seasonId")
                    val refresh = call.parameters.getRefreshBoolean()
                    val response = getSotaScoreTablesUseCase(lang = locale,seasonId = seasonId,refresh = refresh)
                    call.success(response)
                }
            )
            //Game Players
            get(
                path = ApiRouteConstrained.SOTA_GAME_PLAYERS_URL,
                builder = {
                    tags(ApiRouteConstrained.SOTA_TAG)
                    summary = "Получить статистику игроков по матчу"
                    description = "Получить статистику игроков через id игры"
                    request {
                        withLocaleHeader()
                        getStringId("gameId", "Идентификатор игры Sota")
                        refreshQueryParameter()
                    }
                    response {
                        okWrapped<SotaPlayerStatsResponseDTO>()
                        badRequest()
                        internalError()
                    }
                },
                body = {
                    val locale = call.localeFromHeader().code
                    val gameId = call.parameters.getGameId()
                    val refresh = call.parameters.getRefreshBoolean()
                    val response = getSotaPlayerStatsUseCase(lang = locale, gameId = gameId, refresh = refresh)
                    call.success(response)
                }
            )
            //Game Teams
            get(
                path = ApiRouteConstrained.SOTA_GAME_TEAMS_URL,
                builder = {
                    tags(ApiRouteConstrained.SOTA_TAG)
                    summary = "Получить статистику команд по матчу"
                    description = "Получить статистику команд через id игры"
                    request {
                        withLocaleHeader()
                        getStringId("gameId", "Идентификатор игры Sota")
                        refreshQueryParameter()
                    }
                    response {
                        okWrapped<SotaTeamStatsResponseDTO>()
                        badRequest()
                        internalError()
                    }
                },
                body = {
                    val locale = call.localeFromHeader().code
                    val gameId = call.parameters.getGameId()
                    val refresh = call.parameters.getRefreshBoolean()
                    val response = getSotaTeamStatsUseCase(lang = locale, gameId = gameId, refresh = refresh)
                    call.success(response)
                }
            )
            //Game Lineup
            get(
                path = ApiRouteConstrained.SOTA_GAME_LINEUP_URL,
                builder = {
                    tags(ApiRouteConstrained.SOTA_TAG)
                    summary = "Получить состав по матчу"
                    description = "Получить состав игроков через id игры"
                    request {
                        withLocaleHeader()
                        getStringId("gameId", "Идентификатор игры Sota")
                        refreshQueryParameter()
                    }
                    response {
                        okWrapped<SotaMatchLineupResponseDTO>()
                        badRequest()
                        internalError()
                    }
                },
                body = {
                    val locale = call.localeFromHeader().code
                    val gameId = call.parameters.getGameId()
                    val refresh = call.parameters.getRefreshBoolean()
                    val response = getSotaMatchLineupUseCase(lang = locale, gameId = gameId, refresh = refresh)
                    call.success(response)
                }
            )

        }
    }
}