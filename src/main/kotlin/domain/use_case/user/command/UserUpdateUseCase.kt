package kz.idl.domain.use_case.user.command

import io.ktor.http.content.MultiPartData
import kz.idl.core.db.table.file.FileTable
import kz.idl.core.db.table.user.UserTable
import kz.idl.core.failures.ApiBadRequestException
import kz.idl.core.failures.ApiInternalException
import kz.idl.core.shared.constrained.SharedLocalizedKeys
import kz.idl.domain.dto.user.UserCDTO
import kz.idl.domain.dto.user.UserDTO
import kz.idl.domain.mapper.file.toFileDTO
import kz.idl.domain.mapper.role.toRoleRDTOList
import kz.idl.domain.mapper.user.toListUserDTO
import kz.idl.domain.mapper.user.toUserDTO
import kz.idl.domain.openapi.receiveMultipartWithDto
import kz.idl.domain.source.db.file.FileDbSource
import kz.idl.domain.source.db.role.RoleDbSource
import kz.idl.domain.source.db.user.UserDbSource
import kz.idl.domain.source.service.file.FileService
import kz.idl.domain.use_case.base.UseCaseTransaction
import kz.idl.infrastructure.filter.user.UserFilter
import org.slf4j.LoggerFactory

class UserUpdateUseCase(
    private val userDbSource: UserDbSource,
    private val roleDbSource: RoleDbSource,
    private val fileDbSource: FileDbSource,
    private val fileService: FileService,
): UseCaseTransaction() {

    private val log = LoggerFactory.getLogger(this::class.java)

    suspend operator fun invoke(id:Long,multiPartData: MultiPartData): UserDTO = tx {

        // Один проход — читаем поля и файл одновременно
        val (dto, fileCDTO) = receiveMultipartWithDto(
            multipart = multiPartData,
            dtoClass = kz.idl.domain.dto.user.UserCDTO::class,
            fileService = fileService,
            filePartName = "file",
            subFolder = { FileService.getUserPhoto(it.username) },
        )

        validate(id,dto)

        // Сохраняем файл в БД если он есть
        val imageId: Long? = fileCDTO?.let { cDTO ->
            try {
                fileDbSource.create(
                    insertBlock = cDTO.createEntity(FileTable),
                    mapper = { it.toFileDTO() }
                )?.id
            } catch (ex: Exception) {
                log.warn("File save to DB skipped error=[${ex.message}]")
                null
            }
        }

        dto.imageId = imageId
        userDbSource.update(
            id,
            updateBlock = { dto.applyUpdate(UserTable, this) },
            mapper = {it.toUserDTO()}
        )?: throw ApiInternalException()

    }

    private suspend fun validate(id:Long,dto: UserCDTO) {
        val userDto = userDbSource.findByLongId(id, mapper = {it.toListUserDTO()}, showDeleted = null)
        if(userDto != null) {
           throw ApiBadRequestException(SharedLocalizedKeys.ErrorNotFoundMessage)
        }
        // Проверяем существование других пользователей с такими же данными
        val existingEmail = userDbSource.findOneByFilter(UserFilter(email = dto.email), mapper = { it.toUserDTO() })
        if (existingEmail != null && existingEmail.id != id) {
            throw ApiBadRequestException(SharedLocalizedKeys.ValidationUniqueEmailExistMessage)
        }

        val existingPhone = userDbSource.findOneByFilter(UserFilter(phone = dto.phone), mapper = { it.toUserDTO() })
        if (existingPhone != null && existingPhone.id != id) {
            throw ApiBadRequestException(SharedLocalizedKeys.ValidationUniquePhoneExistMessage)
        }

        // Role Id
        val role = roleDbSource.findByLongId(dto.roleId?:0, mapper = { it.toRoleRDTOList() })
        if (role == null) {
            throw ApiBadRequestException(SharedLocalizedKeys.ErrorNotFoundMessage)
        }
    }
}
