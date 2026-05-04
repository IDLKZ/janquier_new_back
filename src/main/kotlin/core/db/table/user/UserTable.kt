package kz.idl.core.db.table.user

import kotlinx.datetime.LocalDate
import kz.idl.core.db.table.SoftDeleteAtTable
import kz.idl.core.db.table.file.FileTable
import kz.idl.core.db.table.role.RoleTable
import kz.idl.core.db.table.shared.TableNameSharedConstraints
import org.jetbrains.exposed.v1.core.Column
import org.jetbrains.exposed.v1.core.ReferenceOption
import org.jetbrains.exposed.v1.datetime.date
import kz.idl.core.db.table.shared.TableFieldSharedConstraints as t

object UserTable : SoftDeleteAtTable(TableNameSharedConstraints.USERS_TABLE_NAME) {
    val roleId = reference("role_id", RoleTable, onDelete = ReferenceOption.SET_NULL, onUpdate = ReferenceOption.CASCADE).nullable()
    val imageId = reference("image_id", FileTable, onDelete = ReferenceOption.SET_NULL, onUpdate = ReferenceOption.CASCADE).nullable()

    val firstName:Column<String> = varchar("first_name", t.VARCHAR_SIZE)
    val lastName:Column<String> = varchar("last_name", t.VARCHAR_SIZE)
    val patronymic:Column<String?> = varchar("patronomic", t.VARCHAR_SIZE).nullable()

    //Unique Values
    val username: Column<String> = varchar("username", t.VARCHAR_SIZE).uniqueIndex("idx_users_username")
    val phone: Column<String> = varchar("phone", t.VARCHAR_SIZE).uniqueIndex("idx_users_phone")
    val email:Column<String> = varchar("email", t.VARCHAR_SIZE).uniqueIndex("idx_users_email")

    val sex: Column<Int?> = integer("sex").nullable()
    val iin: Column<String?> = varchar("iin",t.VARCHAR_SIZE).uniqueIndex("idx_users_iin").nullable()
    val birthDate: Column<LocalDate?> = date("birthdate").nullable()
    val passwordHash: Column<String?> = text("password_hash").nullable()

    val isActive: Column<Boolean> = bool("is_active").default(false);
    val isVerified: Column<Boolean> = bool("is_verified").default(false);
}