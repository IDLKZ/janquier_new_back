package kz.idl.domain.source.service.file

import io.ktor.http.content.PartData
import kz.idl.domain.dto.file.FileCDTO

interface FileService {
    suspend fun save(file: PartData.FileItem, subFolder: String): FileCDTO
    suspend fun saveFromBytes(bytes: ByteArray, filename: String, subFolder: String): FileCDTO
    suspend fun delete(filePath: String): Boolean
    suspend fun update(oldFilePath: String, newFile: PartData.FileItem, subFolder: String): FileCDTO
    fun validateExtension(filename: String)
    fun validateSize(sizeBytes: Long)

    companion object{
        fun getUserPhoto(username:String):String {
            return "users/photo/$username"
        }
    }
}