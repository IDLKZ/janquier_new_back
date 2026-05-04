package kz.idl.domain.use_case.file.command

import io.ktor.http.content.MultiPartData
import io.ktor.http.content.PartData
import io.ktor.http.content.forEachPart
import kz.idl.core.db.table.file.FileTable
import kz.idl.core.failures.ApiBadRequestException
import kz.idl.core.shared.constrained.SharedLocalizedKeys
import kz.idl.domain.dto.file.FileDTO
import kz.idl.domain.mapper.file.toFileDTO
import kz.idl.domain.mapper.file.toFileDtoList
import kz.idl.domain.source.db.file.FileDbSource
import kz.idl.domain.source.service.file.FileService
import kz.idl.domain.use_case.base.UseCaseTransaction

class FileUpdateUseCase(
    private val fileService: FileService,
    private val fileDbSource: FileDbSource,
): UseCaseTransaction() {
    operator suspend fun invoke(
        id:Long,
        multiPartData: MultiPartData,
        subFolder: String,
        deleteOldFile: Boolean = false,
        partFileName: String = "file",
    ): FileDTO = tx(
        before = {
            if(subFolder.isNullOrEmpty()){
                throw ApiBadRequestException(
                    messageKey = SharedLocalizedKeys.SubFolderCannotBeEmpty
                )
            }
            if(id < 1){
                throw ApiBadRequestException(
                    messageKey = SharedLocalizedKeys.RequestInvalidIdErrorMessage
                )
            }
        }
    ){
        var result: FileDTO? = null
        val fileDto: FileDTO? = fileDbSource.findByLongId(id, mapper = {it.toFileDtoList()})
        if(fileDto == null){
            throw ApiBadRequestException(
                messageKey = SharedLocalizedKeys.ErrorNotFoundMessage
            )
        }
        multiPartData.forEachPart { part ->
            try {
                if (part is PartData.FileItem && part.name == partFileName) {
                    val fileCDTO = fileService.update(oldFilePath = fileDto?.filePath?:"",part, subFolder)
                    result = fileDbSource.update(
                        id = id,
                        updateBlock = {fileCDTO.applyUpdate(FileTable,this)},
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