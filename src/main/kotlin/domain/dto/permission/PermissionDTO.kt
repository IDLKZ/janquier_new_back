package kz.idl.domain.dto.permission

import com.github.slugify.Slugify
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.serializers.LocalDateTimeIso8601Serializer
import kotlinx.serialization.Serializable
import kz.idl.core.db.table.permission.PermissionTable
import kz.idl.core.db.table.shared.TableFieldSharedConstraints as t
import kz.idl.core.shared.constrained.SharedLocalizedKeys
import kz.idl.domain.dto.BaseCreateDTO
import kz.idl.domain.dto.BaseOneCreateDTO
import kz.idl.domain.dto.BaseUpdateDTO
import kz.idl.domain.dto.role.RoleDTO

@Serializable
data class PermissionDTO(
    val id : Long,
    val titleRu:String,
    val titleKk:String? = null,
    val titleEn:String? = null,
    val value:String,
    @Serializable(with = LocalDateTimeIso8601Serializer::class)
    val createdAt: LocalDateTime,
    @Serializable(with = LocalDateTimeIso8601Serializer::class)
    val updatedAt: LocalDateTime,
    @Serializable(with = LocalDateTimeIso8601Serializer::class)
    val deletedAt: LocalDateTime? = null,
)

@Serializable
data class PermissionWithRoleDTO(
    val id : Long,
    val titleRu:String,
    val titleKk:String? = null,
    val titleEn:String? = null,
    val value:String,
    val roles:List<RoleDTO>? = null,
    @Serializable(with = LocalDateTimeIso8601Serializer::class)
    val createdAt: LocalDateTime,
    @Serializable(with = LocalDateTimeIso8601Serializer::class)
    val updatedAt: LocalDateTime,
    @Serializable(with = LocalDateTimeIso8601Serializer::class)
    val deletedAt: LocalDateTime? = null,
)

@Serializable
data class PermissionUDTO(
    val id: Long,
    val data:PermissionCDTO
)


@Serializable
data class PermissionCDTO(
    @field:NotBlank(message = SharedLocalizedKeys.ValidationFieldRequiredMessage)
    @field:NotNull(message = SharedLocalizedKeys.ValidationFieldRequiredMessage)
    @field:Size(max = t.VARCHAR_SIZE, message = SharedLocalizedKeys.ValidationFieldMaxSizeMessage)
    val titleRu: String,
    @field:Size(max = t.VARCHAR_SIZE,message = SharedLocalizedKeys.ValidationFieldMaxSizeMessage)
    val titleKk: String? = null,
    @field:Size(max = t.VARCHAR_SIZE,message = SharedLocalizedKeys.ValidationFieldMaxSizeMessage)
    val titleEn: String? = null,
    @field:Size(max = t.UNIQUE_VALUE_SIZE, message = SharedLocalizedKeys.ValidationFieldMaxSizeMessage)
    var value: String? = null,
): BaseCreateDTO<PermissionTable>, BaseUpdateDTO<PermissionTable>, BaseOneCreateDTO<PermissionTable>{
    val resolvedValue: String
        get() = value?.takeIf { it.isNotBlank() } ?: generateUniqueValue()
    private fun generateUniqueValue(): String =
        Slugify.builder().underscoreSeparator(true).build().slugify(titleRu)
}