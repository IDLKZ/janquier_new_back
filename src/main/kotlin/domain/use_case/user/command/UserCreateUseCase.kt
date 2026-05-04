package kz.idl.domain.use_case.user.command

import io.ktor.http.content.MultiPartData
import jakarta.validation.Validator
import kz.idl.core.db.table.file.FileTable
import kz.idl.core.db.table.user.UserTable
import kz.idl.core.failures.ApiBadRequestException
import kz.idl.core.failures.ApiInternalException
import kz.idl.core.shared.constrained.SharedLocalizedKeys
import kz.idl.core.shared.utils.SharedValidator
import kz.idl.domain.dto.user.UserCDTO
import kz.idl.domain.dto.user.UserDTO
import kz.idl.domain.mapper.file.toFileDTO
import kz.idl.domain.mapper.role.toRoleRDTOList
import kz.idl.domain.mapper.user.toUserDTO
import kz.idl.domain.openapi.receiveMultipartWithDto
import kz.idl.domain.source.db.file.FileDbSource
import kz.idl.domain.source.db.role.RoleDbSource
import kz.idl.domain.source.db.user.UserDbSource
import kz.idl.domain.source.service.file.FileService
import kz.idl.domain.source.service.jwt.AppJwtService
import kz.idl.domain.use_case.base.UseCaseTransaction
import kz.idl.infrastructure.filter.user.UserFilter
import org.slf4j.LoggerFactory

class UserCreateUseCase(
    private val userDbSource: UserDbSource,
    private val roleDbSource: RoleDbSource,
    private val fileDbSource: FileDbSource,
    private val fileService: FileService,
    private val jwtService: AppJwtService,
    private val validator: Validator,
) : UseCaseTransaction() {

    private val log = LoggerFactory.getLogger(this::class.java)

    suspend operator fun invoke(multiPartData: MultiPartData): UserDTO = tx {

        // Один проход — читаем поля и файл одновременно
        val (dto, fileCDTO) = receiveMultipartWithDto(
            multipart = multiPartData,
            dtoClass = UserCDTO::class,
            fileService = fileService,
            filePartName = "file",
            subFolder = { FileService.getUserPhoto(it.username) },
        )

        validate(dto)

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

        // Хешируем пароль перед сохранением
        dto.passwordHash = dto.passwordHash?.let { jwtService.hashPassword(it) }

        userDbSource.create(
            insertBlock = dto.createEntity(UserTable),
            mapper = { it.toUserDTO() }
        ) ?: throw ApiInternalException()
    }

    private suspend fun validate(dto: UserCDTO) {
        SharedValidator.commonValidate(validator, dto)

        if (userDbSource.findOneByFilter(UserFilter(username = dto.username), mapper = { it.toUserDTO() }) != null)
            throw ApiBadRequestException(SharedLocalizedKeys.ValidationUniqueUsernameExistMessage)

        if (userDbSource.findOneByFilter(UserFilter(email = dto.email), mapper = { it.toUserDTO() }) != null)
            throw ApiBadRequestException(SharedLocalizedKeys.ValidationUniqueEmailExistMessage)

        if (userDbSource.findOneByFilter(UserFilter(phone = dto.phone), mapper = { it.toUserDTO() }) != null)
            throw ApiBadRequestException(SharedLocalizedKeys.ValidationUniquePhoneExistMessage)

        if (roleDbSource.findByLongId(dto.roleId, mapper = { it.toRoleRDTOList() }) == null)
            throw ApiBadRequestException(SharedLocalizedKeys.ErrorNotFoundMessage)
    }
}