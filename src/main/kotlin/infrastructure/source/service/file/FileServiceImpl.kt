package kz.idl.infrastructure.source.service.file

import io.ktor.http.content.PartData
import io.ktor.http.content.streamProvider
import kz.idl.core.config.StorageConfig
import kz.idl.core.failures.ApiBadRequestException
import kz.idl.core.shared.constrained.SharedLocalizedKeys
import kz.idl.domain.source.service.file.FileService
import kz.idl.domain.dto.file.FileCDTO
import org.slf4j.LoggerFactory
import java.io.File
import java.util.UUID

class FileServiceImpl(
    private val config: StorageConfig
) : FileService {

    private val log = LoggerFactory.getLogger(this::class.java)

    // ─── Validation ───────────────────────────────────────────────────────────

    override fun validateExtension(filename: String) {
        if (filename.isBlank()) return  // ← файл без имени — пропускаем
        val ext = filename.substringAfterLast(".", "").lowercase()
        if (ext.isEmpty()) return       // ← нет расширения — пропускаем
        if (ext in config.forbiddenExtensions || ext !in config.allowedExtensions) {
            log.warn("Blocked file extension=[$ext] filename=[$filename]")
            throw ApiBadRequestException(SharedLocalizedKeys.FileInvalidExtension)
        }
    }

    override fun validateSize(sizeBytes: Long) {
        val maxBytes = config.maxFileSizeMb * 1024L * 1024L
        if (sizeBytes > maxBytes) {
            log.warn("File too large size=[${sizeBytes / 1024 / 1024}MB] max=[${config.maxFileSizeMb}MB]")
            throw ApiBadRequestException(SharedLocalizedKeys.FileTooLarge)
        }
    }

    // ─── Save ─────────────────────────────────────────────────────────────────

    override suspend fun save(file: PartData.FileItem, subFolder: String): FileCDTO {
        val originalName = file.originalFileName ?: "unknown"
        validateExtension(originalName)

        val bytes = file.streamProvider().readBytes()
        validateSize(bytes.size.toLong())

        return writeFile(bytes, originalName, subFolder, file.contentType?.toString() ?: "application/octet-stream")
    }

    override suspend fun saveFromBytes(bytes: ByteArray, filename: String, subFolder: String): FileCDTO {
        validateExtension(filename)
        validateSize(bytes.size.toLong())
        val contentType = when (filename.substringAfterLast(".").lowercase()) {
            "pdf"  -> "application/pdf"
            "png"  -> "image/png"
            "jpg", "jpeg" -> "image/jpeg"
            else   -> "application/octet-stream"
        }
        return writeFile(bytes, filename, subFolder, contentType)
    }

    // ─── Delete ───────────────────────────────────────────────────────────────

    override suspend fun delete(filePath: String): Boolean {
        val file = File(filePath)
        return if (file.exists()) {
            val deleted = file.delete()
            if (deleted) log.info("File deleted path=[$filePath]")
            else log.warn("File delete failed path=[$filePath]")
            deleted
        } else {
            log.warn("File not found for delete path=[$filePath]")
            false
        }
    }

    // ─── Update ───────────────────────────────────────────────────────────────

    override suspend fun update(oldFilePath: String, newFile: PartData.FileItem, subFolder: String): FileCDTO {
        delete(oldFilePath)
        return save(newFile, subFolder)
    }

    // ─── Private ──────────────────────────────────────────────────────────────

    private fun writeFile(
        bytes: ByteArray,
        originalName: String,
        subFolder: String,
        contentType: String,
    ): FileCDTO {
        val dir = File("${config.uploadDir}/$subFolder").also { it.mkdirs() }
        val uniqueName = "${UUID.randomUUID().hex()}_$originalName"
        val file = File(dir, uniqueName)

        file.writeBytes(bytes)

        log.info("File saved path=[${file.path}] size=[${bytes.size}B] type=[$contentType]")
        var filePath = file.path.replace("\\", "/")
        return FileCDTO(
            filename = originalName,
            fileSize = bytes.size,
            contentType = contentType,
            filePath = filePath,
            isRemote = false,
        )
    }
}

// UUID extension чтобы не тянуть лишнее
private fun UUID.hex(): String = toString().replace("-", "")