package kz.idl.core.config

import io.ktor.server.application.ApplicationEnvironment

data class SwaggerConfig(
    val title: String,
    val description: String,
    val enabled: Boolean,
    val version: String,
    val path: String,
    val openApiPath: String,
    val authEnabled: Boolean,
    val username: String,
    val password: String,
) {
    companion object {
        fun from(environment: ApplicationEnvironment): SwaggerConfig {
            val config = environment.config
            return SwaggerConfig(
                title = config.propertyOrNull("swagger.title")?.getString() ?: "Swagger",
                description = config.propertyOrNull("swagger.description")?.getString() ?: "Swagger App Description",
                enabled = config.propertyOrNull("swagger.enabled")?.getString()?.toBooleanStrict() ?: false,
                version = config.propertyOrNull("swagger.version")?.getString() ?: "0.0.0",
                path = config.propertyOrNull("swagger.path")?.getString() ?: "swagger-ui",
                openApiPath = config.propertyOrNull("swagger.openapi_path")?.getString() ?: "api.json",
                authEnabled = config.propertyOrNull("swagger.auth_enabled")?.getString()?.toBooleanStrict()?:false,
                username = config.propertyOrNull("swagger.username")?.getString() ?: "root",
                password = config.propertyOrNull("swagger.password")?.getString() ?: "secret123",
            )
        }
    }
}