package kz.idl.domain.use_case.user.command

import kz.idl.core.failures.ApiBadRequestException
import kz.idl.core.shared.constrained.SharedLocalizedKeys
import kz.idl.domain.dto.user.UserWithRelationsDTO
import kz.idl.domain.mapper.user.toUserWithRelationsGrouped
import kz.idl.domain.source.db.file.FileDbSource
import kz.idl.domain.source.db.user.UserDbSource
import kz.idl.domain.source.service.file.FileService
import kz.idl.domain.use_case.base.UseCaseTransaction

class UserDeleteByIdUseCase(
    private val userDbSource: UserDbSource,
    private val fileDbSource: FileDbSource,
    private val fileService: FileService,
): UseCaseTransaction() {

    operator suspend fun invoke(
        id: Long,
        hardDelete: Boolean = false,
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
        val userDTO: UserWithRelationsDTO? = userDbSource.findByLongId(
            id = id,
            includeJoin = true,
            mapper = { it.toUserWithRelationsGrouped() }
        )

        if (userDTO != null) {
            if (deleteOldFile) {
                userDTO.image?.filePath?.let { filePath ->
                    fileService.delete(filePath)
                    fileDbSource.delete(userDTO.imageId?:0)
                }
            }
            userDbSource.delete(id,hardDelete)
        } else {
            throw ApiBadRequestException(
                messageKey = SharedLocalizedKeys.ErrorNotFoundMessage
            )
        }
    }
}
