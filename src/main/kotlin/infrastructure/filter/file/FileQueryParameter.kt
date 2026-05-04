package kz.idl.infrastructure.filter.file

import kz.idl.core.db.table.file.FileTable
import kz.idl.domain.filter.BaseQueryParameter
import kotlin.reflect.KClass

class FileQueryParameter(filter: KClass<FileFilter> = FileFilter::class) : BaseQueryParameter<FileTable, FileFilter>(filter){
}