package kz.idl.core.config

import io.ktor.server.application.ApplicationEnvironment

data class AppConfig(
    val ktor: KtorConfig,
    val db: DatabaseConfig,
    val dbPool: DbPoolConfig,
    val flyway: FlywayConfig,
    val jwt: JwtConfig,
    val storage: StorageConfig,
    val swagger: SwaggerConfig,
    val cors: CorsConfig,
    val sota: SotaConfig,
    val kffApi: KffApiConfig,
) {
    companion object {
        fun from(environment: ApplicationEnvironment): AppConfig = AppConfig(
            ktor = KtorConfig.from(environment),
            db = DatabaseConfig.from(environment),
            dbPool = DbPoolConfig.from(environment),
            flyway = FlywayConfig.from(environment),
            jwt = JwtConfig.from(environment),
            storage = StorageConfig.from(environment),
            swagger = SwaggerConfig.from(environment),
            cors = CorsConfig.from(environment),
            sota = SotaConfig.from(environment),
            kffApi = KffApiConfig.from(environment),
        )
    }
}