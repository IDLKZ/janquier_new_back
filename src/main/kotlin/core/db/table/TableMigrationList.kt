package kz.idl.core.db.table
import kz.idl.core.db.table.file.FileTable
import kz.idl.core.db.table.permission.PermissionTable
import kz.idl.core.db.table.role.RoleTable
import kz.idl.core.db.table.auth_session.AuthSessionTable
import kz.idl.core.db.table.role_permission.RolePermissionTable
import kz.idl.core.db.table.user.UserTable
import org.jetbrains.exposed.v1.jdbc.SchemaUtils
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import java.io.File

object MigrationGenerator {

    private val migrations = listOf(
        Triple(1, "create_roles", RoleTable),
        Triple(2, "create_permissions", PermissionTable),
        Triple(3, "create_role_permissions", RolePermissionTable),
        Triple(4, "create_files", FileTable),
        Triple(5, "create_users", UserTable),
        Triple(6, "create_auth_sessions", AuthSessionTable),
    )

    fun generate(outputDir: String) {
        File(outputDir).mkdirs()

        migrations.forEach { (version, name, table) ->
            val statements = transaction {
                SchemaUtils.createStatements(table)
            }.filter { sql ->
                sql.contains(table.tableName, ignoreCase = true)
            }

            if (statements.isEmpty()) return@forEach

            val fileName = "V${version}__${name}.sql"
            val file = File("$outputDir/$fileName")

            if (file.exists()) {
                println("⚠️ Пропущен $fileName — уже существует")
                return@forEach
            }

            file.writeText(statements.joinToString(";\n\n") + ";")
            println("✅ Сгенерирован $fileName")
        }
    }
}