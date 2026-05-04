package kz.idl.presentation.controller.auth_session

import io.github.smiley4.ktoropenapi.delete
import io.github.smiley4.ktoropenapi.get
import io.github.smiley4.ktoropenapi.post
import io.github.smiley4.ktoropenapi.put
import io.ktor.server.request.receive
import io.ktor.server.routing.Route
import io.ktor.server.routing.route
import kz.idl.core.shared.constrained.ApiRouteConstrained
import kz.idl.core.shared.utils.ApiResponseHelper.created
import kz.idl.core.shared.utils.ApiResponseHelper.success
import kz.idl.domain.dto.auth.AuthSessionCDTO
import kz.idl.domain.dto.auth.AuthSessionDTO
import kz.idl.domain.dto.auth.AuthSessionWithRelationsDTO
import kz.idl.domain.openapi.ParameterConfiguration.Companion.getHardDelete
import kz.idl.domain.openapi.ParameterConfiguration.Companion.getId
import kz.idl.domain.openapi.ParameterConfiguration.Companion.getIncludeJoin
import kz.idl.domain.openapi.ParameterConfiguration.Companion.getUserId
import kz.idl.domain.openapi.badRequest
import kz.idl.domain.openapi.fromFilter
import kz.idl.domain.openapi.internalError
import kz.idl.domain.openapi.okPaginationWrapped
import kz.idl.domain.openapi.okWrapped
import kz.idl.domain.openapi.onlyIdPath
import kz.idl.domain.openapi.toDeleteParams
import kz.idl.domain.openapi.withIdAndFlags
import kz.idl.domain.openapi.withLocaleHeader
import kz.idl.domain.openapi.withUserIdPath
import kz.idl.domain.use_case.auth_session.command.AuthSessionCreateUseCase
import kz.idl.domain.use_case.auth_session.command.AuthSessionDeleteByIdUseCase
import kz.idl.domain.use_case.auth_session.command.AuthSessionUpdateUseCase
import kz.idl.domain.use_case.auth_session.query.AuthSessionGetByIdUseCase
import kz.idl.domain.use_case.auth_session.query.AuthSessionPaginationUseCase
import kz.idl.infrastructure.filter.auth.AuthSessionFilter
import kz.idl.infrastructure.filter.auth.AuthSessionQueryParameter
import kz.idl.presentation.controller.BaseController
import org.koin.core.component.inject

class AuthSessionController : BaseController() {

    private val authSessionCreateUseCase by inject<AuthSessionCreateUseCase>()
    private val authSessionUpdateUseCase by inject<AuthSessionUpdateUseCase>()
    private val authSessionDeleteByIdUseCase by inject<AuthSessionDeleteByIdUseCase>()
    private val authSessionPaginationUseCase by inject<AuthSessionPaginationUseCase>()
    private val authSessionGetByIdUseCase by inject<AuthSessionGetByIdUseCase>()

    override fun register(route: Route, routeName: String) {
        route.route(routeName) {
            // Paginate
            get(
                path = ApiRouteConstrained.PAGINATE_API,
                builder = {
                    tags(ApiRouteConstrained.AUTH_SESSION_TAG)
                    summary = "Получить пагинацию сессий"
                    description = "Пагинация сессий с фильтрами"
                    request {
                        withLocaleHeader()
                        fromFilter(AuthSessionFilter::class)
                    }
                    response {
                        okPaginationWrapped<AuthSessionWithRelationsDTO>()
                        internalError()
                    }
                },
                body = {
                    val filter = AuthSessionQueryParameter().fromParameter(call.parameters, table = kz.idl.core.db.table.auth_session.AuthSessionTable)
                    val result = authSessionPaginationUseCase.invoke(filter)
                    call.success(result)
                }
            )

            // Get By Id
            get(
                path = ApiRouteConstrained.GET_BY_ID_API,
                builder = {
                    tags(ApiRouteConstrained.AUTH_SESSION_TAG)
                    summary = "Получить сессию"
                    description = "Получение сессии по ID"
                    request {
                        withLocaleHeader()
                        withIdAndFlags(true)
                    }
                    response {
                        okWrapped<AuthSessionWithRelationsDTO>()
                        internalError()
                    }
                },
                body = {
                    val id = call.parameters.getId()
                    val includeJoin = call.parameters.getIncludeJoin()
                    val result = authSessionGetByIdUseCase.invoke(id = id, includeJoin = includeJoin)
                    call.success(result)
                }
            )

            // Post Create
            post(
                path = ApiRouteConstrained.CREATE_API,
                builder = {
                    tags(ApiRouteConstrained.AUTH_SESSION_TAG)
                    summary = "Создать сессию"
                    description = "Создать новую сессию авторизации"
                    request {
                        withLocaleHeader()
                        withUserIdPath()
                        body<AuthSessionCDTO>()
                    }
                    response {
                        okWrapped<AuthSessionDTO>()
                        badRequest()
                        internalError()
                    }
                },
                body = {
                    val userId = call.parameters.getUserId()
                    val dto = call.receive<AuthSessionCDTO>()
                    val result = authSessionCreateUseCase(
                        userId = userId,
                        dto = dto,
                    )
                    call.created(result)
                }
            )

            // Update
            put(
                path = ApiRouteConstrained.UPDATE_BY_ID_API,
                builder = {
                    tags(ApiRouteConstrained.AUTH_SESSION_TAG)
                    summary = "Обновить сессию"
                    description = "Обновить сессию по ID"
                    request {
                        withLocaleHeader()
                        onlyIdPath()
                        body<AuthSessionCDTO>()
                    }
                    response {
                        okWrapped<AuthSessionDTO>()
                        badRequest()
                        internalError()
                    }
                },
                body = {
                    val id = call.parameters.getId()
                    val dto = call.receive<AuthSessionCDTO>()
                    val result = authSessionUpdateUseCase(
                        id = id,
                        dto = dto,
                    )
                    call.created(result)
                }
            )

            // Delete
            delete(
                path = ApiRouteConstrained.DELETE_BY_ID_API,
                builder = {
                    tags(ApiRouteConstrained.AUTH_SESSION_TAG)
                    summary = "Удалить сессию"
                    description = "Удаление сессии"
                    request {
                        withLocaleHeader()
                        toDeleteParams()
                    }
                    response {
                        okWrapped<Boolean>()
                        internalError()
                        badRequest()
                    }
                },
                body = {
                    val id = call.parameters.getId()
                    val hardDelete = call.parameters.getHardDelete()
                    val result = authSessionDeleteByIdUseCase(id, hardDelete)
                    call.success(result)
                }
            )
        }
    }
}
