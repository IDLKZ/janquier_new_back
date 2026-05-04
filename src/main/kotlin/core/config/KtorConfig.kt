package kz.idl.core.config

import io.ktor.server.application.ApplicationEnvironment

enum class AppStatus {
    DEV, STAGE, PRODUCTION;

    companion object {
        fun from(value: String): AppStatus = entries
            .firstOrNull { it.name.equals(value, ignoreCase = true) }
            ?: throw IllegalArgumentException(
                "Неизвестный статус: '$value'. Допустимые значения: ${entries.map { it.name }}"
            )
    }
}

data class KtorConfig(
    val environment: String,
    val port: Int,
    val host: String,
    val status: AppStatus,
) {
    init {
        require(environment.isNotBlank()) { "ktor.deployment.environment не должен быть пустым" }
        require(port in 1..65535) { "ktor.deployment.port должен быть в диапазоне 1..65535" }
        require(host.isNotBlank()) { "ktor.deployment.host не должен быть пустым" }
    }

    companion object {
        fun from(appEnv: ApplicationEnvironment): KtorConfig {
            val config = appEnv.config
            return KtorConfig(
                environment = config.property("ktor.deployment.environment").getString(),
                port = config.property("ktor.deployment.port").getString().toInt(),
                host = config.property("ktor.deployment.host").getString(),
                status = AppStatus.from(
                    config.propertyOrNull("ktor.deployment.environment")?.getString() ?: "dev"
                ),
            )
        }
    }
}