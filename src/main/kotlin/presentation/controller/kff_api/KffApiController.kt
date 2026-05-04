package kz.idl.presentation.controller.kff_api

import io.github.smiley4.ktoropenapi.get
import io.github.smiley4.ktoropenapi.route
import io.ktor.server.routing.Route
import io.ktor.server.routing.route
import kz.idl.core.localization.localeFromHeader
import kz.idl.core.shared.constrained.ApiRouteConstrained
import kz.idl.core.shared.constrained.ApiRouteConstrained.Companion.KFF_API_TAG
import kz.idl.core.shared.utils.ApiResponseHelper.success
import kz.idl.domain.dto.kff_api.KffNationalFutureMatchDTO
import kz.idl.domain.dto.kff_api.KffNationalLeagueCoachDTO
import kz.idl.domain.dto.kff_api.KffNationalLeagueDTO
import kz.idl.domain.dto.kff_api.KffNationalNewsResponseDTO
import kz.idl.domain.dto.kff_api.KffNationalPastMatchDTO
import kz.idl.domain.dto.kff_api.KffNationalPlayerDTO
import kz.idl.domain.dto.kff_api.KffSingleNewsDto
import kz.idl.domain.openapi.ParameterConfiguration.Companion.getId
import kz.idl.domain.openapi.ParameterConfiguration.Companion.getRefreshBoolean
import kz.idl.domain.openapi.badRequest
import kz.idl.domain.openapi.customIdPath
import kz.idl.domain.openapi.fromFilter
import kz.idl.domain.openapi.internalError
import kz.idl.domain.openapi.okWrapped
import kz.idl.domain.openapi.refreshQueryParameter
import kz.idl.domain.openapi.withLocaleHeader
import kz.idl.domain.use_case.kff_api.GetKffNationalFutureLeagueUseCase
import kz.idl.domain.use_case.kff_api.GetKffNationalLeagueCoachUseCase
import kz.idl.domain.use_case.kff_api.GetKffNationalLeaguePlayerUseCase
import kz.idl.domain.use_case.kff_api.GetKffNationalLeagueUseCase
import kz.idl.domain.use_case.kff_api.GetKffNationalNewsUseCase
import kz.idl.domain.use_case.kff_api.GetKffNationalPastLeagueUseCase
import kz.idl.domain.use_case.kff_api.GetKffSingleNewsUseCase
import kz.idl.infrastructure.filter.kff_api.KffNationalNewsFilter
import kz.idl.infrastructure.filter.kff_api.KffNationalNewsQueryParameter
import kz.idl.presentation.controller.BaseController
import org.koin.core.component.inject

class KffApiController : BaseController() {

    private val getKffNationalLeagueUseCase by inject<GetKffNationalLeagueUseCase>()
    private val getKffNationalFutureLeagueUseCase by inject<GetKffNationalFutureLeagueUseCase>()
    private val getKffNationalPastLeagueUseCase by inject<GetKffNationalPastLeagueUseCase>()
    private val getKffNationalLeagueCoachUseCase by inject<GetKffNationalLeagueCoachUseCase>()
    private val getKffNationalLeaguePlayerUseCase by inject<GetKffNationalLeaguePlayerUseCase>()
    private val getKffNationalNewsUseCase by inject<GetKffNationalNewsUseCase>()
    private val getKffSingleNewsUseCase by inject<GetKffSingleNewsUseCase>()

    override fun register(route: Route, routeName: String) {

        route.route(routeName) {
            //Все лиги
            get(
                path = ApiRouteConstrained.KFF_LEAGUE_URL,
                builder = {
                    tags(KFF_API_TAG)
                    summary = "Получить все национальные лиги"
                    description = "Получить все национальные лиги"
                    request {
                        withLocaleHeader()
                        refreshQueryParameter()
                    }
                    response {
                        okWrapped<List<KffNationalLeagueDTO>>()
                        badRequest()
                        internalError()
                    }
                },
                body = {
                    val local = call.localeFromHeader().code
                    val refresh = call.parameters.getRefreshBoolean()
                    val response = getKffNationalLeagueUseCase(local, refresh)
                    call.success(response)
                }
            )
            //Будущие матчи
            get(
                path = ApiRouteConstrained.KFF_FUTURE_MATCHES_URL,
                builder = {
                    tags(KFF_API_TAG)
                    summary = "Получить будущие матчи лиги"
                    description = "Получить будущие матчи лиги по ID лиги"
                    request {
                        withLocaleHeader()
                        customIdPath("leagueId", "Идентификатор лиги")
                        refreshQueryParameter()
                    }
                    response {
                        okWrapped<List<KffNationalFutureMatchDTO>>()
                        badRequest()
                        internalError()
                    }
                },
                body = {
                    val local = call.localeFromHeader().code
                    val leagueId = call.parameters.getId("leagueId")
                    val refresh = call.parameters.getRefreshBoolean()
                    val response = getKffNationalFutureLeagueUseCase(local, leagueId, refresh)
                    call.success(response)
                }
            )
            //Прошлые матчи
            get(
                path = ApiRouteConstrained.KFF_PAST_MATCHES_URL,
                builder = {
                    tags(KFF_API_TAG)
                    summary = "Получить прошлые матчи лиги"
                    description = "Получить прошлые матчи лиги по ID лиги"
                    request {
                        withLocaleHeader()
                        customIdPath("leagueId", "Идентификатор лиги")
                        refreshQueryParameter()
                    }
                    response {
                        okWrapped<List<KffNationalPastMatchDTO>>()
                        badRequest()
                        internalError()
                    }
                },
                body = {
                    val local = call.localeFromHeader().code
                    val leagueId = call.parameters.getId("leagueId")
                    val refresh = call.parameters.getRefreshBoolean()
                    val response = getKffNationalPastLeagueUseCase(local, leagueId, refresh)
                    call.success(response)
                }
            )
            //Тренеры лиги
            get(
                path = ApiRouteConstrained.KFF_LEAGUE_COACHES_URL,
                builder = {
                    tags(KFF_API_TAG)
                    summary = "Получить тренеров лиги"
                    description = "Получить список тренеров лиги по ID лиги"
                    request {
                        withLocaleHeader()
                        customIdPath("leagueId", "Идентификатор лиги")
                        refreshQueryParameter()
                    }
                    response {
                        okWrapped<List<KffNationalLeagueCoachDTO>>()
                        badRequest()
                        internalError()
                    }
                },
                body = {
                    val local = call.localeFromHeader().code
                    val leagueId = call.parameters.getId("leagueId")
                    val refresh = call.parameters.getRefreshBoolean()
                    val response = getKffNationalLeagueCoachUseCase(local, leagueId, refresh)
                    call.success(response)
                }
            )
            //Игроки лиги
            get(
                path = ApiRouteConstrained.KFF_LEAGUE_PLAYERS_URL,
                builder = {
                    tags(KFF_API_TAG)
                    summary = "Получить игроков лиги"
                    description = "Получить список игроков лиги по ID лиги"
                    request {
                        withLocaleHeader()
                        customIdPath("leagueId", "Идентификатор лиги")
                        refreshQueryParameter()
                    }
                    response {
                        okWrapped<List<KffNationalPlayerDTO>>()
                        badRequest()
                        internalError()
                    }
                },
                body = {
                    val local = call.localeFromHeader().code
                    val leagueId = call.parameters.getId("leagueId")
                    val refresh = call.parameters.getRefreshBoolean()
                    val response = getKffNationalLeaguePlayerUseCase(local, leagueId, refresh)
                    call.success(response)
                }
            )
            //Новости
            get(
                path = ApiRouteConstrained.KFF_NEWS_URL,
                builder = {
                    tags(KFF_API_TAG)
                    summary = "Получить новости"
                    description = "Получить новости с фильтрацией"
                    request {
                        withLocaleHeader()
                        fromFilter(KffNationalNewsFilter::class)
                    }
                    response {
                        okWrapped<KffNationalNewsResponseDTO>()
                        badRequest()
                        internalError()
                    }
                },
                body = {
                    val local = call.localeFromHeader().code
                    val filter = KffNationalNewsQueryParameter().fromParameter(call.parameters)
                    val response = getKffNationalNewsUseCase(local, filter)
                    call.success(response)
                }
            )
            //Одна новость
            get(
                path = ApiRouteConstrained.KFF_SINGLE_NEWS_URL,
                builder = {
                    tags(KFF_API_TAG)
                    summary = "Получить новость по ID"
                    description = "Получить новость по её идентификатору"
                    request {
                        withLocaleHeader()
                        customIdPath("newsId", "Идентификатор новости")
                    }
                    response {
                        okWrapped<KffSingleNewsDto>()
                        badRequest()
                        internalError()
                    }
                },
                body = {
                    val local = call.localeFromHeader().code
                    val newsId = call.parameters.getId("newsId")
                    val response = getKffSingleNewsUseCase(local, newsId)
                    call.success(response)
                }
            )
        }

    }

}
