package kz.idl.domain.use_case.file.query

import kz.idl.domain.dto.PaginationMetaDTO
import kz.idl.domain.dto.file.FileDTO
import kz.idl.domain.mapper.file.toFileDtoList
import kz.idl.domain.source.db.file.FileDbSource
import kz.idl.domain.use_case.base.UseCaseTransaction
import kz.idl.infrastructure.filter.file.FileFilter

class FilePaginateUseCase(
    private val fileDbSource: FileDbSource
): UseCaseTransaction() {

    operator suspend fun invoke(
        filter: FileFilter,
    ): PaginationMetaDTO<FileDTO> = tx{
        fileDbSource.paginate(
            filter = filter,
            mapper = {it.toFileDtoList()}
        )
    }

}