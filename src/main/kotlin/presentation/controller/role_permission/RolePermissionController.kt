package kz.idl.presentation.controller.role_permission

import io.github.smiley4.ktoropenapi.get
import io.github.smiley4.ktoropenapi.post
import io.github.smiley4.ktoropenapi.delete
import io.ktor.server.request.receive
import io.ktor.server.routing.Route
import io.ktor.server.routing.route
import kz.idl.core.db.table.role_permission.RolePermissionTable
import kz.idl.core.shared.constrained.ApiRouteConstrained
import kz.idl.core.shared.utils.ApiResponseHelper.created
import kz.idl.core.shared.utils.ApiResponseHelper.success
import kz.idl.domain.dto.role_permission.RolePermissionCDTO
import kz.idl.domain.dto.role_permission.RolePermissionDTO
import kz.idl.domain.dto.role_permission.RolePermissionWithRelationDTO
import kz.idl.domain.openapi.ParameterConfiguration.Companion.getId
import kz.idl.domain.openapi.ParameterConfiguration.Companion.getIds
import kz.idl.domain.openapi.badRequest
import kz.idl.domain.openapi.fromFilter
import kz.idl.domain.openapi.internalError
import kz.idl.domain.openapi.okPaginationWrapped
import kz.idl.domain.openapi.okWrapped
import kz.idl.domain.openapi.onlyIdPath
import kz.idl.domain.openapi.toMassDeleteQuery
import kz.idl.domain.openapi.withIdAndFlags
import kz.idl.domain.openapi.withLocaleHeader
import kz.idl.domain.use_case.role_permission.command.RolePermissionBulkCreateUseCase
import kz.idl.domain.use_case.role_permission.command.RolePermissionBulkDeleteUseCase
import kz.idl.domain.use_case.role_permission.command.RolePermissionCreateUseCase
import kz.idl.domain.use_case.role_permission.command.RolePermissionDeleteByIdUseCase
import kz.idl.domain.use_case.role_permission.query.RolePermissionGetAllUseCase
import kz.idl.domain.use_case.role_permission.query.RolePermissionGetByIdUseCase
import kz.idl.domain.use_case.role_permission.query.RolePermissionPaginationUseCase
import kz.idl.infrastructure.filter.role_permission.RolePermissionFilter
import kz.idl.infrastructure.filter.role_permission.RolePermissionQueryParameter
import kz.idl.presentation.controller.BaseController
import org.koin.core.component.inject

class RolePermissionController : BaseController() {

    private val rolePermissionCreateUseCase by inject<RolePermissionCreateUseCase>()
    private val rolePermissionDeleteByIdUseCase by inject<RolePermissionDeleteByIdUseCase>()
    private val rolePermissionPaginationUseCase by inject<RolePermissionPaginationUseCase>()
    private val rolePermissionGetByIdUseCase by inject<RolePermissionGetByIdUseCase>()
    private val rolePermissionGetAllUseCase by inject<RolePermissionGetAllUseCase>()
    private val rolePermissionBulkCreateUseCase by inject<RolePermissionBulkCreateUseCase>()
    private val rolePermissionBulkDeleteUseCase by inject<RolePermissionBulkDeleteUseCase>()

    override fun register(route: Route, routeName: String) {

        route.route(routeName) {
            // Paginate
            get(
                path = ApiRouteConstrained.PAGINATE_API,
                builder = {
                    tags(ApiRouteConstrained.ROLE_PERMISSION_TAG)
                    summary = "Получить пагинацию связей ролей и разрешений"
                    description = "Пагинация связей ролей и разрешений с фильтрами"
                    request {
                        withLocaleHeader()
                        fromFilter(RolePermissionFilter::class)
                    }
                    response {
                        okPaginationWrapped<RolePermissionWithRelationDTO>()
                        internalError()
                    }
                },
                body = {
                    val filter = RolePermissionQueryParameter().fromParameter(call.parameters, table = RolePermissionTable)
                    val result = rolePermissionPaginationUseCase.invoke(filter)
                    call.success(result)
                }
            )
            // Get By RolePermissionId
            get(
                path = ApiRouteConstrained.GET_BY_ID_API,
                builder = {
                    tags(ApiRouteConstrained.ROLE_PERMISSION_TAG)
                    summary = "Получить связь роли и разрешения"
                    description = "Получение связи роли и разрешения по ID"
                    request {
                        withLocaleHeader()
                        withIdAndFlags(false)
                    }
                    response {
                        okWrapped<RolePermissionWithRelationDTO>()
                        internalError()
                    }
                },
                body = {
                    val id = call.parameters.getId()
                    val result = rolePermissionGetByIdUseCase.invoke(id = id)
                    call.success(result)
                }
            )
            get(
                path = ApiRouteConstrained.ALL_API,
                builder = {
                    tags(ApiRouteConstrained.ROLE_PERMISSION_TAG)
                    summary = "Получить все связи ролей и разрешений"
                    description = "Получение всех связей ролей и разрешений"
                    request {
                        withLocaleHeader()
                        fromFilter(RolePermissionFilter::class)
                    }
                    response {
                        okWrapped<List<RolePermissionWithRelationDTO>>()
                        internalError()
                    }
                },
                body = {
                    val filter = RolePermissionQueryParameter().fromParameter(call.parameters, table = RolePermissionTable)
                    val result = rolePermissionGetAllUseCase(filter)
                    call.success(result)
                }
            )
            // Post Create
            post(
                path = ApiRouteConstrained.CREATE_API,
                builder = {
                    tags(ApiRouteConstrained.ROLE_PERMISSION_TAG)
                    summary = "Создать связь роли и разрешения"
                    description = "Создать новую связь роли и разрешения"
                    request {
                        withLocaleHeader()
                        body<RolePermissionCDTO>()
                    }
                    response {
                        okWrapped<RolePermissionDTO>()
                        badRequest()
                        internalError()
                    }
                },
                body = {
                    val dto = call.receive<RolePermissionCDTO>()
                    val result = rolePermissionCreateUseCase(dto)
                    call.created(result)
                }
            )

            // Delete
            delete(
                path = ApiRouteConstrained.DELETE_BY_ID_API,
                builder = {
                    tags(ApiRouteConstrained.ROLE_PERMISSION_TAG)
                    summary = "Удалить связь роли и разрешения"
                    description = "Удаление связи роли и разрешения"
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
                    val result = rolePermissionDeleteByIdUseCase(id)
                    call.success(result)
                }
            )

            // Bulk Create
            post(
                path = ApiRouteConstrained.CREATE_BULK_API,
                builder = {
                    tags(ApiRouteConstrained.ROLE_PERMISSION_TAG)
                    summary = "Массовое создание связей"
                    description = "Массовое создание связей ролей и разрешений"
                    request {
                        withLocaleHeader()
                        body<List<RolePermissionCDTO>>()
                    }
                    response {
                        okWrapped<List<RolePermissionDTO>>()
                        badRequest()
                        internalError()
                    }
                },
                body = {
                    val dtoList = call.receive<List<RolePermissionCDTO>>()
                    val result = rolePermissionBulkCreateUseCase(dtoList)
                    call.created(result)
                }
            )

            // Bulk Delete
            delete(
                path = ApiRouteConstrained.DELETE_BULK_API,
                builder = {
                    tags(ApiRouteConstrained.ROLE_PERMISSION_TAG)
                    summary = "Массовое удаление"
                    description = "Массовое удаление связей"
                    request {
                        withLocaleHeader()
                        toMassDeleteQuery()
                    }
                    response {
                        okWrapped<Int>()
                        badRequest()
                        internalError()
                    }
                },
                body = {
                    val ids = call.parameters.getIds()
                    val result = rolePermissionBulkDeleteUseCase(ids)
                    call.success(result)
                }
            )
        }
    }
}
