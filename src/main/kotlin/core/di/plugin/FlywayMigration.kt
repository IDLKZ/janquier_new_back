package kz.idl.core.di.plugin

import kz.idl.core.config.AppConfig
import kz.idl.core.db.migration.FlywayMigration

fun flywayMigrationModule(appConfig: AppConfig) {
    FlywayMigration(appConfig).migrate()
}