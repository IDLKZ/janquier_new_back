package kz.idl.infrastructure.filter.role
import kz.idl.core.db.table.role.RoleTable
import kz.idl.domain.filter.BaseQueryParameter
import kotlin.reflect.KClass

class RoleQueryParameter(filterClass: KClass<RoleFilter> = RoleFilter::class) : BaseQueryParameter<RoleTable, RoleFilter>(filterClass) {}