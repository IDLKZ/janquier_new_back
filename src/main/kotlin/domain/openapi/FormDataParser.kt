package kz.idl.domain.openapi

import io.ktor.http.content.MultiPartData
import io.ktor.http.content.PartData
import io.ktor.http.content.forEachPart
import kotlinx.datetime.LocalDate
import kz.idl.core.failures.ApiBadRequestException
import kz.idl.core.shared.constrained.SharedLocalizedKeys
import kz.idl.domain.dto.file.FileCDTO
import kz.idl.domain.source.service.file.FileService
import kotlin.reflect.KClass
import kotlin.reflect.KParameter
import kotlin.reflect.KType
import kotlin.reflect.full.primaryConstructor

suspend fun <T : Any> receiveMultipartWithDto(
    multipart: MultiPartData,
    dtoClass: KClass<T>,
    fileService: FileService,
    filePartName: String = "file",
    subFolder: (T) -> String,  // ← лямбда вместо String
): Pair<T, FileCDTO?> {
    val formFields = mutableMapOf<String, String>()
    var fileItem: PartData.FileItem? = null

    multipart.forEachPart { part ->
        try {
            when {
                part is PartData.FormItem -> {
                    part.name?.let { formFields[it] = part.value }
                }
                part is PartData.FileItem && part.name == filePartName -> {
                    fileItem = part
                }
            }
        } finally {
            if (part !is PartData.FileItem) part.dispose()
        }
    }

    val dto = buildDtoFromMap(dtoClass, formFields)

    // Теперь dto известен — вычисляем subFolder и сохраняем файл
    val fileCDTO = fileItem?.let { item ->
        try {
            fileService.save(item, subFolder(dto))
        } finally {
            item.dispose()
        }
    }

    return dto to fileCDTO
}

/**
 * Конструирует DTO из Map<name, value> через primary constructor + рефлексию.
 * Типы конвертируются из строк автоматически.
 */

suspend fun <T:Any> getOnlyDTOFromMap(multipart: MultiPartData,dtoClass: KClass<T>): T{
    val formFields = mutableMapOf<String, String>()
    multipart.forEachPart { part ->
        try {
            when {
                part is PartData.FormItem -> {
                    part.name?.let { formFields[it] = part.value }
                }
            }
        } finally {
            part.dispose()
        }
    }
    val dto = buildDtoFromMap(dtoClass, formFields)
    return buildDtoFromMap(dtoClass, formFields)
}

suspend fun uploadOnlyFile(
    multipart: MultiPartData,
    fileService: FileService,
    subFolder: String,
    filePartName: String = "file",
): FileCDTO {
    var fileCDTO: FileCDTO? = null

    multipart.forEachPart { part ->
        try {
            if (part is PartData.FileItem && part.name == filePartName) {
                fileCDTO = fileService.save(part, subFolder)
            }
        } finally {
            part.dispose()
        }
    }

    return fileCDTO
        ?: throw ApiBadRequestException(SharedLocalizedKeys.FileNotFoundInMultipart)
}

fun <T : Any> buildDtoFromMap(dtoClass: KClass<T>, fields: Map<String, String>): T {
    val ctor = dtoClass.primaryConstructor
        ?: error("DTO must have primary constructor: ${dtoClass.simpleName}")

    val args = mutableMapOf<KParameter, Any?>()

    ctor.parameters.forEach { param ->
        val name = param.name ?: return@forEach
        val rawValue = fields[name]
        val converted = convertFormValue(rawValue, param.type)
        if (converted != null || !param.isOptional) {
            args[param] = converted
        }
    }

    return ctor.callBy(args)
}

private fun convertFormValue(value: String?, type: KType): Any? {
    if (value.isNullOrBlank()) return null
    return when (type.classifier) {
        String::class    -> value
        Int::class       -> value.toIntOrNull()
        Long::class      -> value.toLongOrNull()
        Double::class    -> value.toDoubleOrNull()
        Float::class     -> value.toFloatOrNull()
        Boolean::class   -> value.toBooleanStrictOrNull()
        LocalDate::class -> runCatching { LocalDate.parse(value) }.getOrNull()
        else             -> null
    }
}
