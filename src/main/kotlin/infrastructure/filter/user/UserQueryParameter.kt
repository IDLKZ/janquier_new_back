package kz.idl.infrastructure.filter.user

import kz.idl.core.db.table.user.UserTable
import kz.idl.domain.filter.BaseQueryParameter
import kotlin.reflect.KClass

class UserQueryParameter(filterClass: KClass<UserFilter> = UserFilter::class) : BaseQueryParameter<UserTable, UserFilter>(filterClass) {}