package kz.idl.core.db.table.permission

import kz.idl.core.db.table.SoftDeleteAtTable
import kz.idl.core.db.table.shared.TableNameSharedConstraints
import org.jetbrains.exposed.v1.core.Column
import kz.idl.core.db.table.shared.TableFieldSharedConstraints as t

object PermissionTable : SoftDeleteAtTable(TableNameSharedConstraints.PERMISSIONS_TABLE_NAME) {
    //Titles
    val titleRu : Column<String> = varchar(t.TITLE_RU, t.VARCHAR_SIZE);
    val titleKk : Column<String?> = varchar(t.TITLE_KK, t.VARCHAR_SIZE).nullable();
    val titleEn : Column<String?> = varchar(t.TITLE_EN, t.VARCHAR_SIZE).nullable();
    val value : Column<String> = varchar(t.VALUE, t.UNIQUE_VALUE_SIZE).uniqueIndex("idx_permissions_value");
}