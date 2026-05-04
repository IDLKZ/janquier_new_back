package kz.idl.infrastructure.filter.permission

import kz.idl.core.db.table.permission.PermissionTable
import kz.idl.domain.filter.BasePaginationFilter
import org.jetbrains.exposed.v1.core.Column
import org.jetbrains.exposed.v1.core.Op
import org.jetbrains.exposed.v1.core.and
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.core.inList
import org.jetbrains.exposed.v1.core.lowerCase

open class PermissionFilter(
    table: PermissionTable = PermissionTable,
    override val orderBy: String = "id",
    override val orderDirection: String = "desc",
    override val includeJoin: Boolean = false,
    override val showDeleted: Boolean? = null,
    override val useCached: Boolean = false,
    override val search: String? = null,
    //Pagination
    override val perPage: Int = 20,
    override val page: Int = 1,
    //Ids и Values
    val value : String? = null,
    val ids : List<Long>? = null,
    val values: List<String>? = null,
    ): BasePaginationFilter<PermissionTable>(table) {
    override fun getSearchColumns(): List<Column<*>> {
        return listOf(
            table.titleRu,
            table.titleEn,
            table.titleKk,
        )
    }

    override fun applyFilters(): Op<Boolean>? {
        val conditions = mutableListOf<Op<Boolean>>()
        value?.let {
            conditions.add(
                table.value.lowerCase().eq(value.lowercase())
            )
        }
        ids?.let {
            conditions.add(
                table.id.inList(ids)
            )
        }
        values?.let {
            val lowerValues = it.map { value -> value.lowercase() }
            conditions.add(
                table.value.lowerCase().inList(lowerValues)
            )
        }
        return conditions.reduceOrNull { acc, op -> acc and op }
    }

    companion object {
        fun byValue(value: String): PermissionFilter =
            PermissionFilter(value = value)

        fun byValueAndExcludeId(value: String, excludeId: Long): PermissionFilter =
            PermissionFilter(value = value, ids = listOf(excludeId))
    }
}