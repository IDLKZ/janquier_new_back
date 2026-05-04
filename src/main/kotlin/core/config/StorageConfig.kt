package kz.idl.core.config

import io.ktor.server.application.ApplicationEnvironment

data class StorageConfig(
    val useStorage: Boolean,
    val uploadDir: String,
    val accessDir: String,
    val maxFileSizeMb: Int,
    val allowedExtensions: List<String>,
    val forbiddenExtensions: List<String>,
) {
    init {
        require(uploadDir.isNotBlank()) { "storage.uploadDir не должен быть пустым" }
        require(accessDir.isNotBlank()) { "storage.accessDir не должен быть пустым" }
        require(maxFileSizeMb > 0) { "storage.maxFileSizeMb должен быть > 0" }
        require(allowedExtensions.isNotEmpty()) { "storage.allowedExtensions не должен быть пустым" }
        val conflict = allowedExtensions.intersect(forbiddenExtensions.toSet())
        require(conflict.isEmpty()) { "Конфликт расширений: $conflict" }
    }

    companion object {
        fun from(environment: ApplicationEnvironment): StorageConfig {
            val config = environment.config
            return StorageConfig(
                useStorage = config.propertyOrNull("storage.useStorage")?.getString()?.toBooleanStrict() ?: true,
                uploadDir = config.property("storage.uploadDir").getString(),
                accessDir = config.property("storage.accessDir").getString(),
                maxFileSizeMb = config.property("storage.maxFileSizeMb").getString().toInt(),
                allowedExtensions = config.property("storage.allowedExtensions").getList(),
                forbiddenExtensions = config.property("storage.forbiddenExtensions").getList(),
            )
        }
    }
}