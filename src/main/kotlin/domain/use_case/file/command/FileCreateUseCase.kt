package kz.idl.domain.use_case.file.command

import io.ktor.http.content.MultiPartData
import io.ktor.http.content.PartData
import io.ktor.http.content.forEachPart
import kz.idl.core.db.table.file.FileTable
import kz.idl.core.failures.ApiBadRequestException
import kz.idl.core.shared.constrained.SharedLocalizedKeys
import kz.idl.domain.dto.file.FileDTO
import kz.idl.domain.mapper.file.toFileDTO
import kz.idl.domain.source.db.file.FileDbSource
import kz.idl.domain.source.service.file.FileService
import kz.idl.domain.use_case.base.UseCaseTransaction

class FileCreateUseCase(
    private val fileService: FileService,
    private val dbSource: FileDbSource,
) : UseCaseTransaction() {

    suspend operator fun invoke(
        multiPartData: MultiPartData,
        subFolder: String,
        partFileName: String = "file",
    ): FileDTO = tx(
        before = {
            if(subFolder.isNullOrEmpty()){
                throw ApiBadRequestException(
                    messageKey = SharedLocalizedKeys.SubFolderCannotBeEmpty
                )
            }
        }
    ) {

        var result: FileDTO? = null

        multiPartData.forEachPart { part ->
            try {
                if (part is PartData.FileItem && part.name == partFileName) {
                    val fileCDTO = fileService.save(part, subFolder)
                    result = dbSource.create(
                        insertBlock = fileCDTO.createEntity(FileTable),
                        mapper = { it.toFileDTO() }
                    )
                }
            } finally {
                part.dispose()
            }
        }

        result ?: throw ApiBadRequestException(SharedLocalizedKeys.FileNotFoundInMultipart)
    }
}