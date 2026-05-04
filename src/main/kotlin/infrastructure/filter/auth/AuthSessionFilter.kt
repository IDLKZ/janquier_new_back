package kz.idl.infrastructure.filter.auth

import kz.idl.core.db.table.auth_session.AuthSessionTable
import kz.idl.domain.filter.BasePaginationFilter
import org.jetbrains.exposed.v1.core.Column
import org.jetbrains.exposed.v1.core.Op
import org.jetbrains.exposed.v1.core.and
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.core.greater
import org.jetbrains.exposed.v1.core.greaterEq
import org.jetbrains.exposed.v1.core.inList
import org.jetbrains.exposed.v1.core.less
import org.jetbrains.exposed.v1.core.lessEq

open class AuthSessionFilter(
    table: AuthSessionTable = AuthSessionTable,
    override val orderBy: String = "id",
    override val orderDirection: String = "desc",
    override val showDeleted: Boolean? = null,
    override val search: String? = null,
    override val includeJoin: Boolean = false,
    override val useCached: Boolean = false,
    override val perPage: Int = 20,
    override val page: Int = 1,
    val userIds: List<Long>? = null,
    val isRevoked: Boolean? = null,
    val expiresAfter: Long? = null,
    val expiresBefore: Long? = null,
    val ipAddress: String? = null,
) : BasePaginationFilter<AuthSessionTable>(table) {

    override fun getSearchColumns(): List<Column<*>> {
        return listOf(
            table.deviceInfo,
            table.ipAddress,
        )
    }

    override fun getJoinSearchColumns(): List<Column<*>> = emptyList()

    override fun applyFilters(): Op<Boolean>? {
        val conditions = mutableListOf<Op<Boolean>>()

        userIds?.let {
            conditions.add(table.userId.inList(it))
        }
        isRevoked?.let {
            conditions.add(table.isRevoked eq it)
        }
        expiresAfter?.let {
            conditions.add(table.expiresAt greaterEq it)
        }
        expiresBefore?.let {
            conditions.add(table.expiresAt lessEq it)
        }
        ipAddress?.let {
            conditions.add(table.ipAddress eq it)
        }

        return conditions.reduceOrNull { acc, op -> acc and op }
    }

    companion object {
        fun byUserIds(userIds: List<Long>, table: AuthSessionTable = AuthSessionTable): AuthSessionFilter {
            return AuthSessionFilter(table, userIds = userIds)
        }

        fun byUserId(userId: Long, table: AuthSessionTable = AuthSessionTable): AuthSessionFilter {
            return AuthSessionFilter(table, userIds = listOf(userId))
        }

        fun activeOnly(table: AuthSessionTable = AuthSessionTable): AuthSessionFilter {
            return AuthSessionFilter(table, isRevoked = false)
        }
    }
}
