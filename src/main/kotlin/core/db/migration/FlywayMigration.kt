package kz.idl.core.db.migration

import kz.idl.core.config.AppConfig
import kz.idl.core.config.AppStatus
import kz.idl.core.db.table.MigrationGenerator
import org.flywaydb.core.Flyway
import org.slf4j.LoggerFactory

class FlywayMigration(private val appConfig: AppConfig) {

    private val logger = LoggerFactory.getLogger(FlywayMigration::class.java)

    private var flyway: Flyway? = null

    fun migrate() {
        if (!appConfig.flyway.enabled) {
            logger.info("Flyway миграции отключены")
            return
        }

        if (appConfig.ktor.status == AppStatus.DEV) {
            logger.info("🚀 Автогенерация миграций (DEV)")
            generateMigrationSQL()
        }

        logger.info("🚀 Запускаем миграции")
        this.flyway = Flyway.configure()
            .dataSource(appConfig.db.jdbcUrl, appConfig.db.username, appConfig.db.password)
            .locations(appConfig.flyway.locations)
            .load()
        try {
            logMigrationStatus(this.flyway!!)
            val result = flyway!!.migrate()

            if (result.migrationsExecuted > 0) {
                logger.info("✅ Применено миграций: ${result.migrationsExecuted}")
                logger.info("📦 Текущая версия: ${result.targetSchemaVersion}")
            } else {
                logger.info("✅ БД актуальна, миграций нет")
            }
        } catch (e: Exception) {
            logger.error("❌ Ошибка миграции: ${e.message}", e)
            throw e
        }
    }

    private fun generateMigrationSQL() {
        try {
            MigrationGenerator.generate(appConfig.flyway.physicalLocations)
        } catch (e: Exception) {
            logger.error("❌ Ошибка генерации .sql: ${e.message}", e)
            throw e  // ← лучше пробросить, чтобы не стартовать с неполными миграциями
        }
    }

    private fun logMigrationStatus(flyway: Flyway) {
        val migrations = flyway.info().all()
        if (migrations.isNotEmpty()) {
            logger.info("📊 Статус миграций:")
            migrations.forEach { migration ->
                logger.info("  - ${migration.version}: ${migration.description} [${migration.state}]")
            }
        }
    }
}