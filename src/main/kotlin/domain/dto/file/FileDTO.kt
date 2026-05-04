package kz.idl.domain.dto.file

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.serializers.LocalDateTimeIso8601Serializer
import kotlinx.serialization.Serializable
import kz.idl.core.db.table.file.FileTable
import kz.idl.core.shared.constrained.SharedLocalizedKeys
import kz.idl.domain.dto.BaseCreateDTO
import kz.idl.domain.dto.BaseOneCreateDTO
import kz.idl.domain.dto.BaseUpdateDTO
import kz.idl.core.db.table.shared.TableFieldSharedConstraints as t

@Serializable
data class FileDTO(
    val id : Long,
    val filename:String,
    val filePath:String,
    val fileSize:Int,
    val contentType:String,
    val isRemote:Boolean,
    @Serializable(with = LocalDateTimeIso8601Serializer::class)
    val createdAt: LocalDateTime,
    @Serializable(with = LocalDateTimeIso8601Serializer::class)
    val updatedAt: LocalDateTime,
)

@Serializable
data class FileCDTO(
    @field:NotBlank(message = SharedLocalizedKeys.ValidationFieldRequiredMessage)
    @field:NotNull(message = SharedLocalizedKeys.ValidationFieldRequiredMessage)
    @field:Size(max = t.VARCHAR_SIZE, message = SharedLocalizedKeys.ValidationFieldMaxSizeMessage)
    val filename:String,
    @field:NotBlank(message = SharedLocalizedKeys.ValidationFieldRequiredMessage)
    val filePath:String,
    val fileSize:Int,
    @field:NotBlank(message = SharedLocalizedKeys.ValidationFieldRequiredMessage)
    @field:NotNull(message = SharedLocalizedKeys.ValidationFieldRequiredMessage)
    @field:Size(max = t.VARCHAR_SIZE, message = SharedLocalizedKeys.ValidationFieldMaxSizeMessage)
    val contentType:String,
    val isRemote:Boolean,
): BaseCreateDTO<FileTable>, BaseUpdateDTO<FileTable>, BaseOneCreateDTO<FileTable> {}