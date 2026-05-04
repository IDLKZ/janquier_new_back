package kz.idl.domain.use_case.file.query

import kz.idl.core.failures.ApiBadRequestException
import kz.idl.core.failures.ApiNotFoundException
import kz.idl.core.shared.constrained.SharedLocalizedKeys
import kz.idl.domain.dto.file.FileDTO
import kz.idl.domain.mapper.file.toFileDtoList
import kz.idl.domain.source.db.file.FileDbSource
import kz.idl.domain.use_case.base.UseCaseTransaction

class FileGetByIdUseCase(
    private val fileDbSource: FileDbSource
): UseCaseTransaction() {

    operator suspend fun invoke(id: Long): FileDTO = tx{
        fileDbSource.findByLongId(
            id=id,
            mapper = {it->it.toFileDtoList()}
        )?:throw ApiNotFoundException(
            SharedLocalizedKeys.ErrorNotFoundMessage
        )
    }
}