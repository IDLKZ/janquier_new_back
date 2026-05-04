package kz.idl.domain.mapper.file

import kz.idl.core.db.table.file.FileTable
import kz.idl.domain.dto.file.FileDTO
import org.jetbrains.exposed.v1.core.ResultRow
import kotlin.String

fun ResultRow.toFileDTO() = FileDTO(
    id = this[FileTable.id].value,
    filename = this[FileTable.filename],
    filePath = this[FileTable.filePath],
    fileSize = this[FileTable.fileSize],
    contentType = this[FileTable.contentType],
    isRemote = this[FileTable.isRemote],
    createdAt = this[FileTable.createdAt],
    updatedAt = this[FileTable.updatedAt],
)


fun Iterable<ResultRow>.toFileDtoList() = map { it.toFileDTO() }
