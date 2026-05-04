package kz.idl.core.config

import io.ktor.server.application.ApplicationEnvironment

data class CorsConfig(
    val allowedOrigins: List<String>,
    val allowedMethods: List<String>,
    val allowedHeaders: List<String>,
    val exposedHeaders: List<String>,
    val allowCredentials: Boolean,
    val maxAge: Long,
){
    init {
        require(allowedOrigins.isNotEmpty()) { "allowOrigins must not be empty" }
        require(allowedMethods.isNotEmpty()) { "allowMethods must not be empty" }
        require(exposedHeaders.isNotEmpty()) { "exposedHeaders must not be empty" }
        require(allowedHeaders.isNotEmpty()) { "allowedHeaders must not be empty" }
    }
    companion object {
        
        fun from(environment: ApplicationEnvironment): CorsConfig {
            // 1. Сначала получаем доступ к блоку "cors"
            val config = environment.config.config("cors")

            return CorsConfig(
                allowedOrigins = config.property("allowed_origins").getList(),
                allowedMethods = config.property("allowed_methods").getList(),
                allowedHeaders = config.property("allowed_headers").getList(),
                exposedHeaders = config.property("expose_headers").getList(),
                allowCredentials = config.property("allow_credentials").getString().toBoolean(),
                maxAge = config.property("max_age").getString().toLong()
            )
        }
        
    }
}