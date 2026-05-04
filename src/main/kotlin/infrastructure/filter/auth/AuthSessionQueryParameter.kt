package kz.idl.infrastructure.filter.auth

import kz.idl.core.db.table.auth_session.AuthSessionTable
import kz.idl.domain.filter.BaseQueryParameter
import kotlin.reflect.KClass

class AuthSessionQueryParameter(filterClass: KClass<AuthSessionFilter> = AuthSessionFilter::class) :
    BaseQueryParameter<AuthSessionTable, AuthSessionFilter>(filterClass) {}
