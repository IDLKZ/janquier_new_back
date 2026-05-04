package kz.idl.infrastructure.filter.user

import kz.idl.core.db.table.role.RoleTable
import kz.idl.core.db.table.user.UserTable
import kz.idl.domain.filter.BasePaginationFilter
import org.jetbrains.exposed.v1.core.Column
import org.jetbrains.exposed.v1.core.Op
import org.jetbrains.exposed.v1.core.and
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.core.inList
import org.jetbrains.exposed.v1.core.lowerCase
import org.jetbrains.exposed.v1.core.or

open class UserFilter (
    table: UserTable = UserTable,
    override val orderBy: String = "id",
    override val orderDirection: String = "desc",
    override val showDeleted: Boolean? = null,
    override val search: String? = null,
    override val includeJoin: Boolean = false,
    override val useCached: Boolean = false,
    //Pagination
    override val perPage: Int = 20,
    override val page: Int = 1,
    //Values
    val roleIds: List<Long>? = null,
    val isActive: Boolean? = null,
    val isVerified: Boolean? = null,
    val uniqueValue: String? = null,
    val username: String? = null,
    val phone: String? = null,
    val email: String? = null,
): BasePaginationFilter<UserTable>(table){


    override fun getSearchColumns(): List<Column<*>> {
        return listOf(
            table.firstName,
            table.lastName,
            table.patronymic,
            table.iin,
            table.email,
            table.username,
            table.phone,
        )
    }

    override fun getJoinSearchColumns(): List<Column<*>> {
        return listOf(
            RoleTable.titleRu,
            RoleTable.titleKk,
            RoleTable.titleEn,
            RoleTable.value,
        )
    }

    override fun applyFilters(): Op<Boolean>? {
        val conditions = mutableListOf<Op<Boolean>>()

        roleIds?.let {
            conditions.add(table.roleId inList(it))
        }
        isActive?.let {
            conditions.add(table.isActive eq it)
        }
        isVerified?.let {
            conditions.add(table.isVerified eq it)
        }
        uniqueValue?.let {
            conditions.add(
                table.username.lowerCase().eq(it.lowercase())
                or
                table.phone.lowerCase().eq(it.lowercase())
                or
                table.email.lowerCase().eq(it.lowercase())
            )
        }
        username?.let {
            conditions.add(table.username.lowerCase().eq(it.lowercase()))
        }
        phone?.let {
            conditions.add(table.phone.lowerCase().eq(it.lowercase()))
        }
        email?.let {
            conditions.add(table.email.lowerCase().eq(it.lowercase()))
        }

        return conditions.reduceOrNull { acc, op -> acc and op }
    }

}
