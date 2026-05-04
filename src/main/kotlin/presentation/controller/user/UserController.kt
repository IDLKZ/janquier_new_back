package kz.idl.presentation.controller.user

import io.ktor.server.routing.Route
import io.ktor.server.routing.post
import io.github.smiley4.ktoropenapi.get
import io.github.smiley4.ktoropenapi.post
import io.github.smiley4.ktoropenapi.put
import io.github.smiley4.ktoropenapi.delete
import io.github.smiley4.ktoropenapi.patch
import io.ktor.server.request.receiveMultipart
import io.ktor.server.routing.path
import io.ktor.server.routing.route
import io.micrometer.core.instrument.Metrics.summary
import kz.idl.core.db.table.user.UserTable
import kz.idl.core.shared.constrained.ApiRouteConstrained
import kz.idl.core.shared.utils.ApiResponseHelper.created
import kz.idl.core.shared.utils.ApiResponseHelper.success
import kz.idl.domain.dto.user.UserCDTO
import kz.idl.domain.dto.user.UserDTO
import kz.idl.domain.dto.user.UserWithRelationsDTO
import kz.idl.domain.openapi.ParameterConfiguration.Companion.getHardDelete
import kz.idl.domain.openapi.ParameterConfiguration.Companion.getId
import kz.idl.domain.openapi.ParameterConfiguration.Companion.getIncludeJoin
import kz.idl.domain.openapi.ParameterConfiguration.Companion.getShowDeleted
import kz.idl.domain.openapi.fromFilter
import kz.idl.domain.openapi.fromFormField
import kz.idl.domain.openapi.internalError
import kz.idl.domain.openapi.okPaginationWrapped
import kz.idl.domain.openapi.okWrapped
import kz.idl.domain.openapi.onlyIdPath
import kz.idl.domain.openapi.toDeleteParams
import kz.idl.domain.openapi.uploadOneFilePart
import kz.idl.domain.openapi.withIdAndFlags
import kz.idl.domain.openapi.withLocaleHeader
import kz.idl.domain.use_case.user.command.UserCreateUseCase
import kz.idl.domain.use_case.user.command.UserDeleteByIdUseCase
import kz.idl.domain.use_case.user.command.UserUpdateUseCase
import kz.idl.domain.use_case.user.query.UserGetByIdUseCase
import kz.idl.domain.use_case.user.query.UserPaginateUseCase
import kz.idl.infrastructure.filter.user.UserFilter
import kz.idl.infrastructure.filter.user.UserQueryParameter
import kz.idl.presentation.controller.BaseController
import org.koin.core.component.inject
import redis.clients.jedis.search.querybuilder.Values.tags

class UserController : BaseController() {

    private val userCreateUseCase: UserCreateUseCase by inject<UserCreateUseCase>()
    private val userUpdateUseCase: UserUpdateUseCase by inject<UserUpdateUseCase>()
    private val userPaginateUseCase: UserPaginateUseCase by inject<UserPaginateUseCase>()
    private val userGetByIdUseCase: UserGetByIdUseCase by inject<UserGetByIdUseCase>()
    private val userDeleteByIdUseCase: UserDeleteByIdUseCase by inject<UserDeleteByIdUseCase>()

    override fun register(route: Route, routeName: String) {
        route.route(routeName){
            //Paginate
            get(
                path = ApiRouteConstrained.PAGINATE_API,
                builder = {
                    tags(ApiRouteConstrained.USER_TAG)
                    summary = "Получить пагинацию пользователей"
                    description = "Пагинация пользователей с фильтрами"
                    request {
                        withLocaleHeader()
                        fromFilter(UserFilter::class)
                    }
                    response {
                        okPaginationWrapped<UserWithRelationsDTO>()
                        internalError()
                    }
                },
                body = {
                    val filter = UserQueryParameter().fromParameter(call.parameters, table = UserTable)
                    val result = userPaginateUseCase.invoke(filter)
                    call.success(result)
                }
            )
            get(
                path = ApiRouteConstrained.GET_BY_ID_API,
                builder = {
                    tags(ApiRouteConstrained.USER_TAG)
                    summary = "Получить пользователя"
                    description = "Получить пользователя"
                    request {
                        withLocaleHeader()
                        withIdAndFlags()
                    }
                    response {
                        okPaginationWrapped<UserWithRelationsDTO>()
                        internalError()
                    }
                },
                body = {
                    val id = call.parameters.getId()
                    val showDeleted = call.parameters.getShowDeleted()
                    val includeJoin = call.parameters.getIncludeJoin()
                    val result = userGetByIdUseCase(id, showDeleted = showDeleted, includeJoin = includeJoin)
                    call.success(result)
                }
            )
            post(
                path = ApiRouteConstrained.CREATE_API,
                builder = {
                    tags(ApiRouteConstrained.USER_TAG)
                    summary="Создать пользователя"
                    description="Создание пользователя с аватаркой"
                    request {
                        withLocaleHeader()
                        fromFormField(
                            dtoClass = UserCDTO::class,
                            block = { uploadOneFilePart() }
                        )
                    }
                    response {
                        okWrapped<UserDTO>()
                        internalError()
                    }
                },
                body = {
                    val multipart = call.receiveMultipart()
                    val result = userCreateUseCase(multipart)
                    call.created(result)
                }
            )

            put(
                path = ApiRouteConstrained.UPDATE_BY_ID_API,
                builder = {
                    tags(ApiRouteConstrained.USER_TAG)
                    summary="Обновить пользователя"
                    description="Обновление пользователя с аватаркой"
                    request {
                        withLocaleHeader()
                        onlyIdPath()
                        fromFormField(
                            dtoClass = UserCDTO::class,
                            block = { uploadOneFilePart() }
                        )
                    }
                    response {
                        okWrapped<UserDTO>()
                        internalError()
                    }
                },
                body = {
                    val id = call.parameters.getId()
                    val multipart = call.receiveMultipart()
                    val response = userUpdateUseCase(id, multipart)
                    call.success(response)
                }
            )

            delete(
                path = ApiRouteConstrained.DELETE_BY_ID_API,
                builder = {
                    tags(ApiRouteConstrained.USER_TAG)
                    summary="Удалить пользователя"
                    description="Удаление пользователя с аватаркой"
                    request {
                        withLocaleHeader()
                        toDeleteParams()
                    }
                    response {
                        okWrapped<Boolean>()
                        internalError()
                    }
                },
                body = {
                    val id = call.parameters.getId()
                    val hardDelete = call.parameters.getHardDelete()
                    val response = userDeleteByIdUseCase(id, hardDelete)
                    call.success(response)
                }
            )

        }
    }


}