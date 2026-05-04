package kz.idl.core.config

import io.ktor.server.application.ApplicationEnvironment

data class DatabaseConfig(
    val jdbcUrl: String,
    val username: String,
    val password: String,
    val driverClassName: String,
) {
    init {
        require(jdbcUrl.isNotBlank()) { "jdbcUrl не должен быть пустым" }
        require(username.isNotBlank()) { "username не должен быть пустым" }
        require(driverClassName.isNotBlank()) { "driverClassName не должен быть пустым" }
    }

    companion object {
        fun from(environment: ApplicationEnvironment): DatabaseConfig {
            val config = environment.config
            return DatabaseConfig(
                jdbcUrl = config.property("database.jdbcUrl").getString(),
                username = config.property("database.username").getString(),
                password = config.property("database.password").getString(),
                driverClassName = config.property("database.driverClassName").getString()
            )
        }
    }
}