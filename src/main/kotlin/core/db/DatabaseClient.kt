package kz.idl.core.db

import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import kz.idl.core.config.AppConfig
import org.jetbrains.exposed.v1.jdbc.Database
import org.slf4j.LoggerFactory
import javax.sql.DataSource

class DatabaseClient(private val appConfig: AppConfig) {

    private var dbPool: HikariDataSource? = null
    private var db: Database? = null
    private val logger = LoggerFactory.getLogger(DatabaseClient::class.java)

    fun init(): Database {
        return try {
            val pool = buildHikariDataSource()
            val database = Database.connect(pool)
            dbPool = pool
            db = database
            logger.info("База данных подключена: ${appConfig.dbPool.poolName}")
            database
        } catch (e: Exception) {
            logger.error("Ошибка подключения к БД: ${e.message}", e)
            throw e
        }
    }

    private fun buildHikariDataSource(): HikariDataSource {
        val dbConfig = appConfig.db
        val dbPoolConfig = appConfig.dbPool
        val hikariConfig = HikariConfig().apply {
            jdbcUrl = dbConfig.jdbcUrl
            username = dbConfig.username
            password = dbConfig.password
            driverClassName = dbConfig.driverClassName
            maximumPoolSize = dbPoolConfig.maximumPoolSize
            minimumIdle = dbPoolConfig.minimumIdle
            idleTimeout = dbPoolConfig.idleTimeout
            connectionTimeout = dbPoolConfig.connectionTimeout
            maxLifetime = dbPoolConfig.maxLifetime
            validationTimeout = dbPoolConfig.validationTimeout
            poolName = dbPoolConfig.poolName
            isAutoCommit = dbPoolConfig.autoCommit
            connectionTestQuery = dbPoolConfig.connectionTestQuery
        }
        return HikariDataSource(hikariConfig)
    }

    fun getDatabase(): Database = db ?: throw IllegalStateException("БД не инициализирована, вызови init()")

    fun getDataSource(): DataSource = dbPool ?: throw IllegalStateException("Пул не инициализирован, вызови init()")

    fun close() {
        dbPool?.takeIf { !it.isClosed }?.let {
            it.close()
            logger.info("Пул соединений закрыт: ${appConfig.dbPool.poolName}")
        }
    }
}