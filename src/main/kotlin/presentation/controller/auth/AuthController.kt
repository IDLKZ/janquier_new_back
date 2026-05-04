package kz.idl.presentation.controller.auth

import io.github.smiley4.ktoropenapi.get
import io.github.smiley4.ktoropenapi.post
import io.ktor.server.request.receive
import io.ktor.server.routing.Route
import io.ktor.server.routing.route
import kz.idl.core.secure.authenticated
import kz.idl.core.secure.authenticatedRefresh
import kz.idl.core.secure.appPrincipal
import kz.idl.core.shared.constrained.ApiRouteConstrained
import kz.idl.core.shared.utils.ApiResponseHelper.success
import kz.idl.domain.dto.auth.RefreshDTO
import kz.idl.domain.dto.auth.SignInDTO
import kz.idl.domain.dto.auth.TokenDTO
import kz.idl.domain.dto.user.UserWithRelationsDTO
import kz.idl.domain.openapi.MetaDataHelper
import kz.idl.domain.openapi.badRequest
import kz.idl.domain.openapi.internalError
import kz.idl.domain.openapi.okWrapped
import kz.idl.domain.openapi.withLocaleHeader
import kz.idl.domain.use_case.auth.command.RefreshTokenUseCase
import kz.idl.domain.use_case.auth.command.SignInUseCase
import kz.idl.domain.use_case.auth.query.GetMeUseCase
import kz.idl.presentation.controller.BaseController
import org.koin.core.component.inject

class AuthController : BaseController() {

    private val signInUseCase by inject<SignInUseCase>()
    private val refreshTokenUseCase by inject<RefreshTokenUseCase>()
    private val getMeUseCase by inject<GetMeUseCase>()

    override fun register(route: Route, routeName: String) {
        route.route(routeName) {
            post(
                path = ApiRouteConstrained.SIGN_IN_API,
                builder = {
                    tags(ApiRouteConstrained.AUTH_TAG)
                    summary = "Вход"
                    description = "Аутентификация по логину и паролю"
                    request {
                        withLocaleHeader()
                        body<SignInDTO>()
                    }
                    response {
                        okWrapped<TokenDTO>()
                        badRequest()
                        internalError()
                    }
                },
                body = {
                    val dto = call.receive<SignInDTO>()
                    val metaData = MetaDataHelper.getMetaDataDTO(call.request)
                    val result = signInUseCase(dto, metaData)
                    call.success(result)
                }
            )
            authenticatedRefresh {
                post(
                    path = ApiRouteConstrained.REFRESH_API,
                    builder = {
                        tags(ApiRouteConstrained.AUTH_TAG)
                        summary = "Обновление токена"
                        description = "Обновление access токена через refresh токен"
                        request {
                            withLocaleHeader()
                            body<RefreshDTO>()
                        }
                        response {
                            okWrapped<TokenDTO>()
                            badRequest()
                            internalError()
                        }
                    },
                    body = {
                        val dto = call.receive<RefreshDTO>()
                        val result = refreshTokenUseCase(dto)
                        call.success(result)
                    }
                )
            }
            authenticated {
                get(
                    path = ApiRouteConstrained.GET_ME_API,
                    builder = {
                        tags(ApiRouteConstrained.AUTH_TAG)
                        summary = "Получить текущего пользователя"
                        description = "Получение информации о текущем авторизованном пользователе"
                        request {
                            withLocaleHeader()
                        }
                        response {
                            okWrapped<UserWithRelationsDTO>()
                            internalError()
                        }
                    },
                    body = {
                        val principal = call.appPrincipal()
                        val result = getMeUseCase(principal.userId)
                        call.success(result)
                    }
                )
            }
        }
    }
}
