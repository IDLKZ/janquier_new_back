package kz.idl.domain.openapi

import io.ktor.http.Parameters
import io.ktor.server.plugins.BadRequestException
import kz.idl.core.shared.constrained.SharedLocalizedKeys
import kotlin.text.split
import kotlin.text.toBooleanStrictOrNull
import kotlin.text.toLongOrNull

class ParameterConfiguration {
    companion object {
        // ── Path параметры ────────────────────────────────────────────────────────────

        /**
         * Извлекает Long ID из path параметра.
         * @throws BadRequestException если параметр отсутствует или не является числом
         */
        fun Parameters.getId(name: String = ApiQueryParameter.ID): Long =
            this[name]?.toLongOrNull()
                ?: throw BadRequestException(SharedLocalizedKeys.RequestInvalidIdErrorMessage)

        fun Parameters.getCustomId(name: String): String =
            this[name]?.toString()
                ?: throw BadRequestException(SharedLocalizedKeys.RequestInvalidIdErrorMessage)

        fun Parameters.getUserId(name: String = ApiQueryParameter.USER_ID): Long =
            this[name]?.toLongOrNull()
                ?: throw BadRequestException(SharedLocalizedKeys.RequestInvalidIdErrorMessage)

        fun Parameters.getGameId(name: String = "gameId"): String =
            this[name]?.toString()
                ?: throw BadRequestException(SharedLocalizedKeys.RequestInvalidIdErrorMessage)

        /**
         * Извлекает список Long ID из query параметра.
         * Поддерживает формат: ?ids=1,2,3 или ?ids=1, 2, 3
         * @throws BadRequestException если параметр отсутствует или содержит невалидные значения
         */
        fun Parameters.getIds(name: String = ApiQueryParameter.IDS): List<Long> =
            this[name]
                ?.split(",")
                ?.map { it.trim().toLong() }
                ?: throw BadRequestException(SharedLocalizedKeys.RequestInvalidIdsErrorMessage)

        // ── Query флаги ───────────────────────────────────────────────────────────────

        /** ?hardDelete=true — физическое удаление, default: false */
        fun Parameters.getHardDelete(name: String = ApiQueryParameter.HARD_DELETE): Boolean =
            this[name]?.toBooleanStrictOrNull() ?: false

        fun Parameters.getHardDeleteNotStricted(name: String = ApiQueryParameter.HARD_DELETE): Boolean? =
            this[name]?.toBooleanStrictOrNull()

        /** ?includeJoin=true — подгружать связанные сущности, default: false */
        fun Parameters.getIncludeJoin(name: String = ApiQueryParameter.INCLUDE_JOIN): Boolean =
            this[name]?.toBooleanStrictOrNull() ?: false
        /**
         * ?showDeleted=true/false — фильтр по удалённым записям.
         * null означает "показать все" (без фильтрации)
         */
        fun Parameters.getShowDeleted(name: String = ApiQueryParameter.SHOW_DELETED): Boolean? =
            this[name]?.toBooleanStrictOrNull()

        fun Parameters.getRefreshBoolean(name: String = ApiQueryParameter.REFRESH): Boolean =
            this[name]?.toBooleanStrictOrNull() ?: false


        /** ?skipIfNotValidate=false — пропустить если файл невалиден, default: true */
        fun Parameters.getSkipIfNotValidate(name: String = ApiQueryParameter.SKIP_IF_FILE_NOT_VALIDATE): Boolean =
            this[name]?.toBooleanStrictOrNull() ?: true

        /** ?deleteOldFile=true — удалить старый файл при обновлении, default: false */
        fun Parameters.getDeleteOldFile(name: String = ApiQueryParameter.DELETE_OLD_FILE): Boolean =
            this[name]?.toBooleanStrictOrNull() ?: false

        /** ?folder=uploads/tournaments — папка для загрузки файла */
        fun Parameters.getFolder(name: String = ApiQueryParameter.FOLDER): String =
            this[name] ?: "others"
    }
}