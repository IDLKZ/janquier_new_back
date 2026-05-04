package kz.idl.infrastructure.filter.role_permission

import kz.idl.core.db.table.role_permission.RolePermissionTable
import kz.idl.domain.filter.BaseQueryParameter
import kotlin.reflect.KClass

class RolePermissionQueryParameter(filter: KClass<RolePermissionFilter> = RolePermissionFilter::class) :
    BaseQueryParameter<RolePermissionTable, RolePermissionFilter>(filter) {
}
