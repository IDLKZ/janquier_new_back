package kz.idl.core.config

import io.ktor.server.application.ApplicationEnvironment

data class JwtConfig(
    val secret: String,
    val issuer: String,
    val audience: String,
    val accessExpiration: Long,
    val refreshExpiration: Long,
) {
    init {
        require(secret.isNotBlank()) { "jwt.secret не должен быть пустым" }
        require(issuer.isNotBlank()) { "jwt.issuer не должен быть пустым" }
        require(audience.isNotBlank()) { "jwt.audience не должен быть пустым" }
        require(accessExpiration > 0) { "jwt.access_expiration должен быть > 0" }
        require(refreshExpiration > 0) { "jwt.refresh_expiration должен быть > 0" }
        require(refreshExpiration > accessExpiration) { "refresh_expiration должен быть больше access_expiration" }
    }

    companion object {
        fun from(environment: ApplicationEnvironment): JwtConfig {
            val config = environment.config
            return JwtConfig(
                secret = config.property("jwt.secret").getString(),
                issuer = config.property("jwt.issuer").getString(),
                audience = config.property("jwt.audience").getString(),
                accessExpiration = config.property("jwt.access_expiration").getString().toLong(),
                refreshExpiration = config.property("jwt.refresh_expiration").getString().toLong(),
            )
        }
    }
}