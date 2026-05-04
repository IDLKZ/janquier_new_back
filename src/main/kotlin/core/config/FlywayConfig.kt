package kz.idl.core.config

import io.ktor.server.application.ApplicationEnvironment

data class FlywayConfig(
    val enabled: Boolean,
    val locations: String,
    val physicalLocations: String,
    val baselineOnMigrate: Boolean,
    val validateOnMigrate: Boolean,
) {
    companion object {
        fun from(environment: ApplicationEnvironment): FlywayConfig {
            val config = environment.config
            return FlywayConfig(
                enabled = config.propertyOrNull("flyway.enabled")?.getString()?.toBooleanStrict() ?: true,
                locations = config.propertyOrNull("flyway.locations")?.getString() ?: "classpath:db/migration",
                physicalLocations = config.propertyOrNull("flyway.physicalLocations")?.getString() ?: "src/main/resources/db/migrations",
                baselineOnMigrate = config.propertyOrNull("flyway.baselineOnMigrate")?.getString()?.toBooleanStrict() ?: true,
                validateOnMigrate = config.propertyOrNull("flyway.validateOnMigrate")?.getString()?.toBooleanStrict() ?: true,
            )
        }
    }
}