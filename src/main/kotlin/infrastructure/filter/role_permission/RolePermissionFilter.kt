package kz.idl.infrastructure.filter.role_permission

import kz.idl.core.db.table.role_permission.RolePermissionTable
import kz.idl.domain.filter.BasePaginationFilter
import org.jetbrains.exposed.v1.core.Column
import org.jetbrains.exposed.v1.core.Op
import org.jetbrains.exposed.v1.core.and
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.core.inList

open class RolePermissionFilter(
    table: RolePermissionTable = RolePermissionTable,
    override val orderBy: String = "id",
    override val orderDirection: String = "desc",
    override val includeJoin: Boolean = false,
    override val showDeleted: Boolean? = null,
    override val useCached: Boolean = false,
    override val search: String? = null,
    // Pagination
    override val perPage: Int = 20,
    override val page: Int = 1,
    // Role & Permission filters
    val roleId: Long? = null,
    val permissionId: Long? = null,
    val roleIds: List<Long>? = null,
    val permissionIds: List<Long>? = null,
) : BasePaginationFilter<RolePermissionTable>(table) {

    override fun getSearchColumns(): List<Column<*>> = emptyList()

    override fun applyFilters(): Op<Boolean>? {
        val conditions = mutableListOf<Op<Boolean>>()

        roleId?.let { conditions.add(table.roleId eq it) }
        permissionId?.let { conditions.add(table.permissionId eq it) }
        roleIds?.let { conditions.add(table.roleId.inList(it)) }
        permissionIds?.let { conditions.add(table.permissionId.inList(it)) }

        return conditions.reduceOrNull { acc, op -> acc and op }
    }

    companion object {
        fun byRole(roleId: Long): RolePermissionFilter =
            RolePermissionFilter(roleId = roleId)

        fun byPermission(permissionId: Long): RolePermissionFilter =
            RolePermissionFilter(permissionId = permissionId)

        fun byRoleAndPermission(roleId: Long, permissionId: Long): RolePermissionFilter =
            RolePermissionFilter(roleId = roleId, permissionId = permissionId)
    }
}
