package kz.idl.domain.openapi

import io.github.smiley4.ktoropenapi.config.MultipartBodyConfig
import io.github.smiley4.ktoropenapi.config.RequestConfig
import io.ktor.http.ContentType
import java.io.File
import kotlin.jvm.java
import kotlin.reflect.KClass
import kotlin.reflect.full.primaryConstructor

/**
 * Автоматически генерирует OpenAPI query параметры из data class фильтра.
 * Использует рефлексию над primary constructor — каждый параметр становится query param.
 *
 * Пример:
 * ```
 * data class TournamentFilter(
 *     val lang: String,
 *     val status: TournamentStatus? = null,
 *     val table: String = "tournaments"  // игнорируется
 * )
 * request { fromFilter(TournamentFilter::class) }
 * ```
 */
fun <F : Any> RequestConfig.fromFilter(filterClass: KClass<F>) {

    val ctor = filterClass.primaryConstructor
        ?: error("Filter must have primary constructor")

    ctor.parameters.forEach { param ->

        val name = param.name ?: return@forEach

        // Служебное поле для Exposed — не выставляем в API
        if (name == "table") return@forEach

        val type = param.type
        val classifier = type.classifier
        // Параметр обязателен если не optional и не nullable
        val required = !param.isOptional && !type.isMarkedNullable

        when (classifier) {

            String::class -> queryParameter<String>(name) {
                this.required = required
            }

            Int::class -> queryParameter<Int>(name) {
                this.required = required
            }

            Long::class -> queryParameter<Long>(name) {
                this.required = required
            }

            Double::class -> queryParameter<Double>(name) {
                this.required = required
            }

            Float::class -> queryParameter<Float>(name) {
                this.required = required
            }

            Boolean::class -> queryParameter<Boolean>(name) {
                this.required = required
            }

            // List<T> — массив query параметров (?ids=1&ids=2)
            // Всегда optional так как пустой список валиден
            List::class -> {
                val argType = type.arguments.firstOrNull()?.type?.classifier

                when (argType) {
                    String::class -> queryParameter<List<String>>(name) { this.required = false }
                    Int::class    -> queryParameter<List<Int>>(name)    { this.required = false }
                    Long::class   -> queryParameter<List<Long>>(name)   { this.required = false }
                }
            }

            else -> {
                val kClass = classifier as? KClass<*>

                // Enum → документируем как String с перечислением допустимых значений
                if (kClass?.java?.isEnum == true) {
                    queryParameter<String>(name) {
                        this.required = required
                        description =
                            "Допустимы следующие значения: ${kClass.java.enumConstants.joinToString()}"
                    }
                }
            }
        }
    }
}

/**
 * Стандартные параметры для GET /{id} эндпоинтов.
 *
 * @param useSoftDelete добавляет ?showDeleted=true если модель поддерживает soft delete
 */
fun RequestConfig.withIdAndFlags(useSoftDelete: Boolean = false) {
    pathParameter<Long>(ApiQueryParameter.ID) {
        description = "ID"
    }
    if (useSoftDelete) {
        queryParameter<Boolean>(ApiQueryParameter.SHOW_DELETED) {
            description = "Если true - показывать только удаленные, false - только не удаленные, null - не имеет значения"
            required = false
        }
    }
    queryParameter<Boolean>(ApiQueryParameter.INCLUDE_JOIN) {
        description = "Include linked"
        required = false
    }
}

/** Только path параметр /{id} без дополнительных флагов */
fun RequestConfig.onlyIdPath() {
    pathParameter<Long>(ApiQueryParameter.ID) {
        description = "ID"
    }
}

fun RequestConfig.withUserIdPath() {
    queryParameter<Long>(ApiQueryParameter.USER_ID) {
        description = "User ID"
        required = true
    }
}

fun RequestConfig.customIdPath(idName:String, apiDesc:String) {
    pathParameter<Long>(idName) {
        description = apiDesc
    }
}

fun RequestConfig.getStringId(idName:String, apiDesc:String) {
    pathParameter<String>(idName) {
        description = apiDesc
    }
}

/**
 * Параметры для DELETE /{id}.
 * hardDelete=true — физическое удаление из БД,
 * hardDelete=false (default) — soft delete (is_deleted = true)
 */
fun RequestConfig.toDeleteParams() {
    pathParameter<Long>(ApiQueryParameter.ID) {
        description = "ID"
    }
    queryParameter<Boolean>(ApiQueryParameter.HARD_DELETE) {
        description = "Удалить навсегда * true - удалить навсегда false - удалить мягко (default)"
        required = false
    }
}

/** Только флаг hard delete без path параметра — для bulk операций */
fun RequestConfig.onlyHardDeleteParams() {
    queryParameter<Boolean>(ApiQueryParameter.HARD_DELETE) {
        description = "Флаг безвозратного удаления"
        required = false
    }
}

fun RequestConfig.toMassDeleteQueryWithHardDelete() {
    queryParameter<List<Long>>(ApiQueryParameter.IDS) {
        description = "IDS"
    }
    queryParameter<Boolean>(ApiQueryParameter.HARD_DELETE) {
        description = "Удалить навсегда * true - удалить навсегда false - удалить мягко (default)"
        required = false
    }
}

/** Только список IDs для массового удаления без hardDelete */
fun RequestConfig.toMassDeleteQuery() {
    queryParameter<List<Long>>(ApiQueryParameter.IDS) {
        description = "IDs"
    }
}

/**
 * Заголовок Accept-Language для трёхязычных эндпоинтов (ru / en / kk).
 * Если не передан — сервер использует дефолтный язык из конфига.
 */
fun RequestConfig.withLocaleHeader() {
    headerParameter<String>("Accept-Language") {
        description = "Preferred response language (ru, en, kk)"
        required = false
    }
}

/**
 * Генерирует OpenAPI multipart/form-data схему из DTO класса.
 * Аналог [fromFilter] но для form полей вместо query параметров.
 *
 * @param block дополнительная конфигурация — например добавить file part
 *
 * Пример:
 * ```
 * request {
 *     fromFormField(CreateTournamentDto::class) {
 *         uploadOneFilePart("logo")
 *     }
 * }
 * ```
 */
fun <D : Any> RequestConfig.fromFormField(
    dtoClass: KClass<D>,
    block: MultipartBodyConfig.() -> Unit = {}
) {
    multipartBody {
        mediaTypes(ContentType.MultiPart.FormData)

        val ctor = dtoClass.primaryConstructor
            ?: error("DTO must have primary constructor")

        ctor.parameters.forEach { param ->
            val name = param.name ?: return@forEach
            val type = param.type
            val classifier = type.classifier
            val required = !param.isOptional && !type.isMarkedNullable

            when (classifier) {
                String::class  -> part<String>(name)  { this.required = required }
                Int::class     -> part<Int>(name)      { this.required = required }
                Long::class    -> part<Long>(name)     { this.required = required }
                Double::class  -> part<Double>(name)   { this.required = required }
                Float::class   -> part<Float>(name)    { this.required = required }
                Boolean::class -> part<Boolean>(name)  { this.required = required }
                List::class -> {
                    val argType = type.arguments.firstOrNull()?.type?.classifier
                    when (argType) {
                        String::class -> part<List<String>>(name) { this.required = false }
                        Int::class    -> part<List<Int>>(name)    { this.required = false }
                        Long::class   -> part<List<Long>>(name)   { this.required = false }
                    }
                }
                else -> {
                    val kClass = classifier as? KClass<*>
                    if (kClass?.java?.isEnum == true) {
                        part<String>(name) { this.required = required }
                    }
                }
            }
        }

        // Вызываем пользовательский блок — например добавить file part
        block()
    }
}

// ── Файловые параметры ────────────────────────────────────────────────────────

/** Query параметры для upload эндпоинтов */
fun RequestConfig.uploadFile() {
    queryParameter<Boolean>(ApiQueryParameter.SKIP_IF_FILE_NOT_VALIDATE) {
        description = "Skip if file not valid"
        required = false
    }
    queryParameter<String?>(ApiQueryParameter.FOLDER) {
        description = "Upload folder"
        required = false
    }
}

/** Параметры для PUT /files/{id} — обновление существующего файла */
fun RequestConfig.updateFileParams() {
    pathParameter<Long>(ApiQueryParameter.ID) { description = "ID" }
    queryParameter<Boolean>(ApiQueryParameter.SKIP_IF_FILE_NOT_VALIDATE) {
        description = "Skip if file not valid"
        required = false
    }
    queryParameter<Boolean>(ApiQueryParameter.DELETE_OLD_FILE) {
        description = "Delete old file"
        required = false
    }
    queryParameter<String?>(ApiQueryParameter.FOLDER) {
        description = "Upload folder"
        required = false
    }
}

/** Параметры для DELETE /files/{id} с опциональным удалением физического файла */
fun RequestConfig.deleteFileParams() {
    pathParameter<Long>(ApiQueryParameter.ID) { description = "ID" }
    queryParameter<Boolean>(ApiQueryParameter.DELETE_OLD_FILE) {
        description = "Delete old file"
        required = false
    }
}

fun RequestConfig.refreshQueryParameter() {
    queryParameter<Boolean>(ApiQueryParameter.REFRESH) {
        description = "Получить свежие данные"
        required = false
    }
}

// ── Multipart хелперы ─────────────────────────────────────────────────────────

/** Один файл в multipart — используется внутри [fromFormField] или самостоятельно */
fun MultipartBodyConfig.uploadOneFilePart(name: String = ApiQueryParameter.FILE) {
    part<File>(name) {
        mediaTypes(ContentType.Application.OctetStream)
    }
}

/** Несколько файлов в одном multipart запросе */
fun MultipartBodyConfig.uploadMultipleFilesPart(name: String = ApiQueryParameter.FILES) {
    part<List<File>>(name) {
        mediaTypes(ContentType.Application.OctetStream)
    }
}

/** Shortcut для эндпоинтов загружающих один файл без дополнительных полей */
fun RequestConfig.oneFileUpload() {
    multipartBody {
        mediaTypes(ContentType.MultiPart.FormData)
        uploadOneFilePart()
    }
}

/** Shortcut для эндпоинтов загружающих несколько файлов без дополнительных полей */
fun RequestConfig.listFileUpload() {
    multipartBody {
        mediaTypes(ContentType.MultiPart.FormData)
        uploadMultipleFilesPart()
    }
}

fun RequestConfig.folderUpload() {
    queryParameter<String>(ApiQueryParameter.FOLDER) {
        description = "Upload folder"
        required = true
    }
}

fun RequestConfig.onlyDeleteOldFileQueryParameter() {
    queryParameter<Boolean>(ApiQueryParameter.DELETE_OLD_FILE) {
        description = "Delete old file"
        required = false
    }
}
