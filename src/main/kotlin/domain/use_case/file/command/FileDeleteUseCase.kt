package kz.idl.domain.use_case.file.command

import kz.idl.core.failures.ApiBadRequestException
import kz.idl.core.shared.constrained.SharedLocalizedKeys
import kz.idl.domain.dto.file.FileDTO
import kz.idl.domain.mapper.file.toFileDtoList
import kz.idl.domain.source.db.file.FileDbSource
import kz.idl.domain.source.service.file.FileService
import kz.idl.domain.use_case.base.UseCaseTransaction

class FileDeleteUseCase(
    private val fileService: FileService,
    private val fileDbSource: FileDbSource,
) : UseCaseTransaction() {

    operator suspend fun invoke(
        id: Long,
        deleteOldFile: Boolean = false,
    ): Boolean = tx(
        before = {
            if (id < 1) {
                throw ApiBadRequestException(
                    messageKey = SharedLocalizedKeys.RequestInvalidIdErrorMessage
                )
            }
        }
    ) {
        val fileDto: FileDTO? = fileDbSource.findByLongId(id, mapper = { it.toFileDtoList() })

        if (fileDto != null) {
            if (deleteOldFile) {
                fileService.delete(fileDto.filePath)
            }
            fileDbSource.delete(id)
        } else {
            throw ApiBadRequestException(
                messageKey = SharedLocalizedKeys.ErrorNotFoundMessage
            )
        }
    }

}