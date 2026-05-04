package kz.idl.core.config

import io.ktor.server.application.ApplicationEnvironment

data class DbPoolConfig(
    val maximumPoolSize: Int,
    val minimumIdle: Int,
    val idleTimeout: Long,
    val connectionTimeout: Long,
    val maxLifetime: Long,
    val validationTimeout: Long,
    val poolName: String,
    val autoCommit: Boolean,
    val connectionTestQuery: String,
) {
    init {
        require(maximumPoolSize >= 1) { "maximumPoolSize должен быть >= 1" }
        require(minimumIdle >= 1) { "minimumIdle должен быть >= 1" }
        require(idleTimeout >= 1) { "idleTimeout должен быть >= 1" }
        require(connectionTimeout >= 1) { "connectionTimeout должен быть >= 1" }
        require(maxLifetime >= 1) { "maxLifetime должен быть >= 1" }
        require(validationTimeout >= 1) { "validationTimeout должен быть >= 1" }
        require(poolName.isNotBlank()) { "poolName не должен быть пустым" }
        require(connectionTestQuery.isNotBlank()) { "connectionTestQuery не должен быть пустым" }
    }

    companion object {
        fun from(environment: ApplicationEnvironment): DbPoolConfig {
            val config = environment.config
            return DbPoolConfig(
                maximumPoolSize = config.property("dbPool.maximumPoolSize").getString().toInt(),
                minimumIdle = config.property("dbPool.minimumIdle").getString().toInt(),
                idleTimeout = config.property("dbPool.idleTimeout").getString().toLong(),
                connectionTimeout = config.property("dbPool.connectionTimeout").getString().toLong(),
                maxLifetime = config.property("dbPool.maxLifetime").getString().toLong(),
                validationTimeout = config.property("dbPool.validationTimeout").getString().toLong(),
                poolName = config.property("dbPool.poolName").getString(),
                autoCommit = config.property("dbPool.autoCommit").getString().toBooleanStrict(),
                connectionTestQuery = config.property("dbPool.connectionTestQuery").getString()
            )
        }
    }
}