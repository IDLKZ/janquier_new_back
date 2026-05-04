package kz.idl.presentation.controller.role

import io.github.smiley4.ktoropenapi.get
import io.github.smiley4.ktoropenapi.post
import io.github.smiley4.ktoropenapi.put
import io.github.smiley4.ktoropenapi.delete
import io.github.smiley4.ktoropenapi.patch
import io.ktor.client.request.request
import io.ktor.server.request.receive
import io.ktor.server.routing.Route
import io.ktor.server.routing.path
import io.ktor.server.routing.route
import kz.idl.core.db.table.role.RoleTable
import kz.idl.core.shared.constrained.ApiRouteConstrained
import kz.idl.core.shared.utils.ApiResponseHelper.created
import kz.idl.core.shared.utils.ApiResponseHelper.success
import kz.idl.domain.dto.role.RoleCDTO
import kz.idl.domain.dto.role.RoleDTO
import kz.idl.domain.dto.role.RoleUDTO
import kz.idl.domain.dto.role.RoleWithPermissionsDTO
import kz.idl.domain.openapi.ParameterConfiguration.Companion.getHardDelete
import kz.idl.domain.openapi.ParameterConfiguration.Companion.getHardDeleteNotStricted
import kz.idl.domain.openapi.ParameterConfiguration.Companion.getId
import kz.idl.domain.openapi.ParameterConfiguration.Companion.getIds
import kz.idl.domain.openapi.ParameterConfiguration.Companion.getIncludeJoin
import kz.idl.domain.openapi.ParameterConfiguration.Companion.getShowDeleted
import kz.idl.domain.openapi.badRequest
import kz.idl.domain.openapi.fromFilter
import kz.idl.domain.openapi.internalError
import kz.idl.domain.openapi.okPaginationWrapped
import kz.idl.domain.openapi.okWrapped
import kz.idl.domain.openapi.onlyHardDeleteParams
import kz.idl.domain.openapi.onlyIdPath
import kz.idl.domain.openapi.toDeleteParams
import kz.idl.domain.openapi.toMassDeleteQueryWithHardDelete
import kz.idl.domain.openapi.withIdAndFlags
import kz.idl.domain.openapi.withLocaleHeader
import kz.idl.domain.use_case.role.command.RoleBulkCreateUseCase
import kz.idl.domain.use_case.role.command.RoleBulkDeleteUseCase
import kz.idl.domain.use_case.role.command.RoleBulkRestoreUseCase
import kz.idl.domain.use_case.role.command.RoleBulkUpdateUseCase
import kz.idl.domain.use_case.role.command.RoleCreateUseCase
import kz.idl.domain.use_case.role.command.RoleDeleteByIdUseCase
import kz.idl.domain.use_case.role.command.RoleRestoreUseCase
import kz.idl.domain.use_case.role.command.RoleUpdateUseCase
import kz.idl.domain.use_case.role.query.RoleGetAllUseCase
import kz.idl.domain.use_case.role.query.RoleGetByIdUseCase
import kz.idl.domain.use_case.role.query.RolePaginationUseCase
import kz.idl.infrastructure.filter.role.RoleFilter
import kz.idl.infrastructure.filter.role.RoleQueryParameter
import kz.idl.presentation.controller.BaseController
import org.koin.core.component.inject
import redis.clients.jedis.search.querybuilder.Values.tags

class RoleController : BaseController() {

    private val roleCreateUseCase by inject<RoleCreateUseCase>()
    private val roleUpdateUseCase by inject<RoleUpdateUseCase>()
    private val roleDeleteByIdUseCase by inject<RoleDeleteByIdUseCase>()
    private val roleRestoreByIdUseCase by inject<RoleRestoreUseCase>()
    private val rolePaginationUseCase by inject<RolePaginationUseCase>()
    private val roleGetByIdUseCase by inject<RoleGetByIdUseCase>()
    private val roleGetAllUseCase by inject<RoleGetAllUseCase>()
    private val roleBulkCreateUseCase by inject<RoleBulkCreateUseCase>()
    private val roleBulkUpdateUseCase by inject<RoleBulkUpdateUseCase>()
    private val roleBulkDeleteUseCase by inject<RoleBulkDeleteUseCase>()
    private val roleBulkRestoreUseCase by inject<RoleBulkRestoreUseCase>()


    override fun register(route: Route, routeName: String) {

        route.route(routeName) {
            //Paginate
            get(
                path = ApiRouteConstrained.PAGINATE_API,
                builder = {
                    tags(ApiRouteConstrained.ROLE_TAG)
                    summary = "Получить пагинацию роли"
                    description = "Пагинация ролей с фильтрами"
                    request {
                        withLocaleHeader()
                        fromFilter(RoleFilter::class)
                    }
                    response {
                        okPaginationWrapped<RoleWithPermissionsDTO>()
                        internalError()
                    }
                },
                body = {
                    val filter = RoleQueryParameter().fromParameter(call.parameters, table = RoleTable)
                    val result = rolePaginationUseCase.invoke(filter)
                    call.success(result)
                }
            )
            //Get By RoleId
            get(
                path = ApiRouteConstrained.GET_BY_ID_API,
                builder = {
                    tags(ApiRouteConstrained.ROLE_TAG)
                    summary = "Получить роли"
                    description = "Получение ролей"
                    request {
                        withLocaleHeader()
                        withIdAndFlags(true)
                    }
                    response {
                        okWrapped<RoleWithPermissionsDTO>()
                        internalError()
                    }
                },
                body = {
                    val id = call.parameters.getId()
                    val showDeleted = call.parameters.getShowDeleted()
                    val includeJoin = call.parameters.getIncludeJoin()
                    val result = roleGetByIdUseCase.invoke(id=id, showDeleted = showDeleted, includeJoin=includeJoin)
                    call.success(result)
                }
            )
            get(
                path= ApiRouteConstrained.ALL_API,
                builder = {
                    tags(ApiRouteConstrained.ROLE_TAG)
                    summary = "Получить все роли"
                    description="Получение всех ролей"
                    request {
                        withLocaleHeader()
                        fromFilter(RoleFilter::class)
                    }
                    response {
                        okWrapped<List<RoleWithPermissionsDTO>>()
                        internalError()
                    }
                },
                body = {
                    val filter = RoleQueryParameter().fromParameter(call.parameters, table = RoleTable)
                    val result = roleGetAllUseCase(filter)
                    call.success(result)
                }
            )
            //Post Create
            post(
                path = ApiRouteConstrained.CREATE_API,
                builder = {
                    tags(ApiRouteConstrained.ROLE_TAG)
                    summary = "Создать роль"
                    description = "Создать новую роль"
                    request {
                        //Локали в заголовках
                        withLocaleHeader()
                        //Тело
                        body<RoleCDTO>()
                    }
                    response {
                        okWrapped<RoleDTO>()
                        badRequest()
                        internalError()
                    }
                },
                body = {
                    val dto = call.receive<RoleCDTO>()
                    val result = roleCreateUseCase(
                        dto = dto,
                    )
                    call.created(result)
                }
            )


            //Обновить
            put(
                path = ApiRouteConstrained.UPDATE_BY_ID_API,
                builder = {
                    tags(ApiRouteConstrained.ROLE_TAG)
                    summary = "Обновить роль по ID"
                    description = "Обновить роль по Id"
                    request {
                        withLocaleHeader()
                        onlyIdPath()
                        body<RoleCDTO>()
                    }
                    response {
                        okWrapped<RoleDTO>()
                        badRequest()
                        internalError()
                    }
                },
                body = {
                    val id = call.parameters.getId()
                    val dto = call.receive<RoleCDTO>()
                    val result = roleUpdateUseCase(
                        id = id,
                        dto = dto,
                    )
                    call.created(result)
                }
            )

            //Delete
            delete(
                path = ApiRouteConstrained.DELETE_BY_ID_API,
                builder = {
                    tags(ApiRouteConstrained.ROLE_TAG)
                    summary = "Удалить роль"
                    description = "Удаление ролей"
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
                    val result = roleDeleteByIdUseCase(id, hardDelete)
                    call.success(result)
                }
            )
            //Patch Restore
            patch(
                path = ApiRouteConstrained.RESTORE_BY_ID_API,
                builder = {
                    tags(ApiRouteConstrained.ROLE_TAG)
                    summary = "Восстановить роль"
                    description = "Восстановление ролей"
                    request {
                        withLocaleHeader()
                        onlyIdPath()
                    }
                    response {
                        okWrapped<Boolean>()
                        internalError()
                        badRequest()
                    }
                },
                body = {
                    val id = call.parameters.getId()
                    val result = roleRestoreByIdUseCase(id)
                    call.success(result)
                }
            )

            //Bulk Create
            post(
                path = ApiRouteConstrained.CREATE_BULK_API,
                builder = {
                    tags(ApiRouteConstrained.ROLE_TAG)
                    summary = "Массовое создание"
                    description = "Массовое создание ролей"
                    request {
                        withLocaleHeader()
                        body<List<RoleCDTO>>()
                    }
                    response {
                        okWrapped<List<RoleDTO>>()
                        badRequest()
                        internalError()
                    }
                },
                body = {
                    val dtoList = call.receive<List<RoleCDTO>>()
                    val result = roleBulkCreateUseCase(dtoList)
                    call.created(result)
                }
            )

            //Bulk Update
            put(
                path = ApiRouteConstrained.UPDATE_BULK_API,
                builder = {
                    tags(ApiRouteConstrained.ROLE_TAG)
                    summary="Массовое обновление"
                    description="Массовое обновление по ключу и телу"
                    request {
                        withLocaleHeader()
                        body<List<RoleUDTO>>()
                    }
                    response{
                        okWrapped<List<RoleDTO>>()
                        badRequest()
                        internalError()
                    }
                },
                body = {
                    val dtoList = call.receive<List<RoleUDTO>>()
                    val result = roleBulkUpdateUseCase(dtoList)
                    call.success(result)
                }
            )
            //Bulk Restore
            patch(
                path = ApiRouteConstrained.RESTORE_BULK_API,
                builder = {
                    tags(ApiRouteConstrained.ROLE_TAG)
                    summary="Восстановление мягко удаленных данных"
                    description="Восстановить данные массивом данных"
                    request {
                        withLocaleHeader()
                        body<List<Long>>()
                    }
                    response {
                        okWrapped<Int>()
                        badRequest()
                        internalError()
                    }
                },
                body = {
                    val ids = call.receive<List<Long>>()
                    val result = roleBulkRestoreUseCase(ids)
                    call.success(result)
                }
            )

            //Bulk Delete
            delete(
                path = ApiRouteConstrained.DELETE_BULK_API,
                builder = {
                    tags(ApiRouteConstrained.ROLE_TAG)
                    summary="Массовое удаление"
                    description="Массовое удаление данных"
                    request {
                        withLocaleHeader()
                        toMassDeleteQueryWithHardDelete()
                    }
                    response {
                        okWrapped<Int>()
                        badRequest()
                        internalError()
                    }
                },
                body = {
                    val ids = call.parameters.getIds()
                    val hardDelete = call.parameters.getHardDelete()
                    val result = roleBulkDeleteUseCase(ids,hardDelete)
                    call.success(result)
                }
            )


        }
    }

}