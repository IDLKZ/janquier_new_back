package kz.idl.infrastructure.filter.permission

import kz.idl.core.db.table.permission.PermissionTable
import kz.idl.domain.filter.BaseQueryParameter
import kotlin.reflect.KClass

class PermissionQueryParameter (filter: KClass<PermissionFilter> = PermissionFilter::class) : BaseQueryParameter<PermissionTable, PermissionFilter>(filter) {
}