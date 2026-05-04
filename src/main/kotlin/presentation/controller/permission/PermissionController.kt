package kz.idl.presentation.controller.permission

import io.github.smiley4.ktoropenapi.get
import io.github.smiley4.ktoropenapi.post
import io.github.smiley4.ktoropenapi.put
import io.github.smiley4.ktoropenapi.delete
import io.github.smiley4.ktoropenapi.patch
import io.ktor.server.request.receive
import io.ktor.server.routing.Route
import io.ktor.server.routing.route
import kz.idl.core.db.table.permission.PermissionTable
import kz.idl.core.shared.constrained.ApiRouteConstrained
import kz.idl.core.shared.utils.ApiResponseHelper.created
import kz.idl.core.shared.utils.ApiResponseHelper.success
import kz.idl.domain.dto.permission.PermissionCDTO
import kz.idl.domain.dto.permission.PermissionDTO
import kz.idl.domain.dto.permission.PermissionUDTO
import kz.idl.domain.dto.permission.PermissionWithRoleDTO
import kz.idl.domain.openapi.ParameterConfiguration.Companion.getHardDelete
import kz.idl.domain.openapi.ParameterConfiguration.Companion.getId
import kz.idl.domain.openapi.ParameterConfiguration.Companion.getIds
import kz.idl.domain.openapi.ParameterConfiguration.Companion.getIncludeJoin
import kz.idl.domain.openapi.ParameterConfiguration.Companion.getShowDeleted
import kz.idl.domain.openapi.badRequest
import kz.idl.domain.openapi.fromFilter
import kz.idl.domain.openapi.internalError
import kz.idl.domain.openapi.okPaginationWrapped
import kz.idl.domain.openapi.okWrapped
import kz.idl.domain.openapi.onlyIdPath
import kz.idl.domain.openapi.toDeleteParams
import kz.idl.domain.openapi.toMassDeleteQueryWithHardDelete
import kz.idl.domain.openapi.withIdAndFlags
import kz.idl.domain.openapi.withLocaleHeader
import kz.idl.domain.use_case.permission.command.PermissionBulkCreateUseCase
import kz.idl.domain.use_case.permission.command.PermissionBulkDeleteUseCase
import kz.idl.domain.use_case.permission.command.PermissionBulkRestoreUseCase
import kz.idl.domain.use_case.permission.command.PermissionBulkUpdateUseCase
import kz.idl.domain.use_case.permission.command.PermissionCreateUseCase
import kz.idl.domain.use_case.permission.command.PermissionDeleteByIdUseCase
import kz.idl.domain.use_case.permission.command.PermissionRestoreUseCase
import kz.idl.domain.use_case.permission.command.PermissionUpdateUseCase
import kz.idl.domain.use_case.permission.query.PermissionGetAllUseCase
import kz.idl.domain.use_case.permission.query.PermissionGetByIdUseCase
import kz.idl.domain.use_case.permission.query.PermissionPaginationUseCase
import kz.idl.infrastructure.filter.permission.PermissionFilter
import kz.idl.infrastructure.filter.permission.PermissionQueryParameter
import kz.idl.presentation.controller.BaseController
import org.koin.core.component.inject

class PermissionController : BaseController() {

    private val permissionCreateUseCase by inject<PermissionCreateUseCase>()
    private val permissionUpdateUseCase by inject<PermissionUpdateUseCase>()
    private val permissionDeleteByIdUseCase by inject<PermissionDeleteByIdUseCase>()
    private val permissionRestoreByIdUseCase by inject<PermissionRestoreUseCase>()
    private val permissionPaginationUseCase by inject<PermissionPaginationUseCase>()
    private val permissionGetByIdUseCase by inject<PermissionGetByIdUseCase>()
    private val permissionGetAllUseCase by inject<PermissionGetAllUseCase>()
    private val permissionBulkCreateUseCase by inject<PermissionBulkCreateUseCase>()
    private val permissionBulkUpdateUseCase by inject<PermissionBulkUpdateUseCase>()
    private val permissionBulkDeleteUseCase by inject<PermissionBulkDeleteUseCase>()
    private val permissionBulkRestoreUseCase by inject<PermissionBulkRestoreUseCase>()

    override fun register(route: Route, routeName: String) {

        route.route(routeName) {
            // Paginate
            get(
                path = ApiRouteConstrained.PAGINATE_API,
                builder = {
                    tags(ApiRouteConstrained.PERMISSION_TAG)
                    summary = "Получить пагинацию разрешений"
                    description = "Пагинация разрешений с фильтрами"
                    request {
                        withLocaleHeader()
                        fromFilter(PermissionFilter::class)
                    }
                    response {
                        okPaginationWrapped<PermissionWithRoleDTO>()
                        internalError()
                    }
                },
                body = {
                    val filter = PermissionQueryParameter().fromParameter(call.parameters, table = PermissionTable)
                    val result = permissionPaginationUseCase.invoke(filter)
                    call.success(result)
                }
            )
            // Get By PermissionId
            get(
                path = ApiRouteConstrained.GET_BY_ID_API,
                builder = {
                    tags(ApiRouteConstrained.PERMISSION_TAG)
                    summary = "Получить разрешение"
                    description = "Получение разрешения по ID"
                    request {
                        withLocaleHeader()
                        withIdAndFlags(true)
                    }
                    response {
                        okWrapped<PermissionWithRoleDTO>()
                        internalError()
                    }
                },
                body = {
                    val id = call.parameters.getId()
                    val showDeleted = call.parameters.getShowDeleted()
                    val includeJoin = call.parameters.getIncludeJoin()
                    val result = permissionGetByIdUseCase.invoke(id = id, showDeleted = showDeleted, includeJoin = includeJoin)
                    call.success(result)
                }
            )
            get(
                path = ApiRouteConstrained.ALL_API,
                builder = {
                    tags(ApiRouteConstrained.PERMISSION_TAG)
                    summary = "Получить все разрешения"
                    description = "Получение всех разрешений"
                    request {
                        withLocaleHeader()
                        fromFilter(PermissionFilter::class)
                    }
                    response {
                        okWrapped<List<PermissionWithRoleDTO>>()
                        internalError()
                    }
                },
                body = {
                    val filter = PermissionQueryParameter().fromParameter(call.parameters, table = PermissionTable)
                    val result = permissionGetAllUseCase(filter)
                    call.success(result)
                }
            )
            // Post Create
            post(
                path = ApiRouteConstrained.CREATE_API,
                builder = {
                    tags(ApiRouteConstrained.PERMISSION_TAG)
                    summary = "Создать разрешение"
                    description = "Создать новое разрешение"
                    request {
                        withLocaleHeader()
                        body<PermissionCDTO>()
                    }
                    response {
                        okWrapped<PermissionDTO>()
                        badRequest()
                        internalError()
                    }
                },
                body = {
                    val dto = call.receive<PermissionCDTO>()
                    val result = permissionCreateUseCase(dto)
                    call.created(result)
                }
            )

            // Update
            put(
                path = ApiRouteConstrained.UPDATE_BY_ID_API,
                builder = {
                    tags(ApiRouteConstrained.PERMISSION_TAG)
                    summary = "Обновить разрешение по ID"
                    description = "Обновить разрешение по ID"
                    request {
                        withLocaleHeader()
                        onlyIdPath()
                        body<PermissionCDTO>()
                    }
                    response {
                        okWrapped<PermissionDTO>()
                        badRequest()
                        internalError()
                    }
                },
                body = {
                    val id = call.parameters.getId()
                    val dto = call.receive<PermissionCDTO>()
                    val result = permissionUpdateUseCase(id = id, dto = dto)
                    call.created(result)
                }
            )

            // Delete
            delete(
                path = ApiRouteConstrained.DELETE_BY_ID_API,
                builder = {
                    tags(ApiRouteConstrained.PERMISSION_TAG)
                    summary = "Удалить разрешение"
                    description = "Удаление разрешения"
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
                    val result = permissionDeleteByIdUseCase(id, hardDelete)
                    call.success(result)
                }
            )
            // Patch Restore
            patch(
                path = ApiRouteConstrained.RESTORE_BY_ID_API,
                builder = {
                    tags(ApiRouteConstrained.PERMISSION_TAG)
                    summary = "Восстановить разрешение"
                    description = "Восстановление разрешения"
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
                    val result = permissionRestoreByIdUseCase(id)
                    call.success(result)
                }
            )

            // Bulk Create
            post(
                path = ApiRouteConstrained.CREATE_BULK_API,
                builder = {
                    tags(ApiRouteConstrained.PERMISSION_TAG)
                    summary = "Массовое создание"
                    description = "Массовое создание разрешений"
                    request {
                        withLocaleHeader()
                        body<List<PermissionCDTO>>()
                    }
                    response {
                        okWrapped<List<PermissionDTO>>()
                        badRequest()
                        internalError()
                    }
                },
                body = {
                    val dtoList = call.receive<List<PermissionCDTO>>()
                    val result = permissionBulkCreateUseCase(dtoList)
                    call.created(result)
                }
            )

            // Bulk Update
            put(
                path = ApiRouteConstrained.UPDATE_BULK_API,
                builder = {
                    tags(ApiRouteConstrained.PERMISSION_TAG)
                    summary = "Массовое обновление"
                    description = "Массовое обновление по ключу и телу"
                    request {
                        withLocaleHeader()
                        body<List<PermissionUDTO>>()
                    }
                    response {
                        okWrapped<List<PermissionDTO>>()
                        badRequest()
                        internalError()
                    }
                },
                body = {
                    val dtoList = call.receive<List<PermissionUDTO>>()
                    val result = permissionBulkUpdateUseCase(dtoList)
                    call.success(result)
                }
            )
            // Bulk Restore
            patch(
                path = ApiRouteConstrained.RESTORE_BULK_API,
                builder = {
                    tags(ApiRouteConstrained.PERMISSION_TAG)
                    summary = "Восстановление мягко удаленных данных"
                    description = "Восстановить данные массивом данных"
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
                    val result = permissionBulkRestoreUseCase(ids)
                    call.success(result)
                }
            )

            // Bulk Delete
            delete(
                path = ApiRouteConstrained.DELETE_BULK_API,
                builder = {
                    tags(ApiRouteConstrained.PERMISSION_TAG)
                    summary = "Массовое удаление"
                    description = "Массовое удаление данных"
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
                    val result = permissionBulkDeleteUseCase(ids, hardDelete)
                    call.success(result)
                }
            )
        }
    }
}
