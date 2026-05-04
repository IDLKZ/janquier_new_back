package kz.idl.infrastructure.filter.file

import kz.idl.core.db.table.file.FileTable
import kz.idl.domain.filter.BasePaginationFilter
import org.jetbrains.exposed.v1.core.Column
import org.jetbrains.exposed.v1.core.Op
import org.jetbrains.exposed.v1.core.and
import org.jetbrains.exposed.v1.core.greaterEq
import org.jetbrains.exposed.v1.core.inList
import org.jetbrains.exposed.v1.core.lessEq

open class FileFilter(
    table: FileTable = FileTable,
    override val orderBy: String = "id",
    override val orderDirection: String = "desc",
    override val showDeleted: Boolean? = null,
    override val search: String? = null,
    override val includeJoin: Boolean = false,
    override val useCached: Boolean = false,
    //Pagination
    override val perPage: Int = 20,
    override val page: Int = 1,
    //Ids, SizeBetween
    val ids: List<Long>? = null,
    val minSize: Int? = null,
    val maxSize: Int? = null,
    ) : BasePaginationFilter<FileTable>(table) {
    override fun getSearchColumns(): List<Column<*>> {
        return listOf(
            table.filename,
            table.filePath,
        )
    }

    override fun applyFilters(): Op<Boolean>? {
        val conditions = mutableListOf<Op<Boolean>>()
        ids?.let {
            conditions.add(
                table.id.inList(ids)
            )
        }
        minSize?.let {
            conditions.add(
                table.fileSize.greaterEq(minSize),
            )
        }
        maxSize?.let {
            conditions.add(
                table.fileSize.lessEq(maxSize),
            )
        }
        return conditions.reduceOrNull { acc, op -> acc and op }
    }
}