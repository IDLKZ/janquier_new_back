package kz.idl.infrastructure.source.db.file

import kz.idl.core.db.table.file.FileTable
import kz.idl.domain.source.db.file.FileDbSource
import kz.idl.infrastructure.source.db.BaseDbDatasourceImpl

class FileDbSourceImpl(table: FileTable = FileTable) : BaseDbDatasourceImpl<FileTable>(table), FileDbSource {
}