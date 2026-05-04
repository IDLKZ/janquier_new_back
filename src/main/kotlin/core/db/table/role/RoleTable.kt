package kz.idl.core.db.table.role

import kz.idl.core.db.table.SoftDeleteAtTable
import kz.idl.core.db.table.shared.TableFieldSharedConstraints as t
import kz.idl.core.db.table.shared.TableNameSharedConstraints
import org.jetbrains.exposed.v1.core.Column

object RoleTable : SoftDeleteAtTable(TableNameSharedConstraints.ROLE_TABLE_NAME) {
        //Titles
        val titleRu : Column<String> = varchar(t.TITLE_RU, t.VARCHAR_SIZE);
        val titleKk : Column<String?> = varchar(t.TITLE_KK, t.VARCHAR_SIZE).nullable();
        val titleEn : Column<String?> = varchar(t.TITLE_EN, t.VARCHAR_SIZE).nullable();
        //Description
        val descriptionRu : Column<String?> = text(t.DESCRIPTION_RU).nullable();
        val descriptionKk : Column<String?> = text(t.DESCRIPTION_KK).nullable();
        val descriptionEn : Column<String?> = text(t.DESCRIPTION_EN).nullable();
        //Value
        val value : Column<String> = varchar(t.VALUE, t.UNIQUE_VALUE_SIZE).uniqueIndex("idx_roles_value");
        val isActive: Column<Boolean> = bool("is_active").default(true);
        val canRegister: Column<Boolean> = bool("can_register").default(false);
        val isSystem: Column<Boolean> = bool("is_system").default(false);
        val isAdministrative: Column<Boolean> = bool("is_administrative").default(false);

}