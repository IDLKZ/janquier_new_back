package kz.idl.core.db.table.file

import kz.idl.core.db.table.BasicLongTable
import kz.idl.core.db.table.shared.TableNameSharedConstraints
import org.jetbrains.exposed.v1.core.Column
import org.jetbrains.exposed.v1.core.dao.id.LongIdTable
import kz.idl.core.db.table.shared.TableFieldSharedConstraints as t

object FileTable: BasicLongTable(TableNameSharedConstraints.FILE_TABLE_NAME) {
    val filename: Column<String> = varchar("filename", length = t.VARCHAR_SIZE)
    val filePath: Column<String> = text("file_path")
    val fileSize: Column<Int> = integer("file_size")
    val contentType: Column<String> =  varchar("content_type", length = t.VARCHAR_SIZE)
    val isRemote: Column<Boolean> =  bool("is_remote").default(false)
}