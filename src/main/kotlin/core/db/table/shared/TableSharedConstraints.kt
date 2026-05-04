package kz.idl.core.db.table.shared

import kz.idl.core.db.table.role.RoleTable.varchar
import org.jetbrains.exposed.v1.core.Column

class TableNameSharedConstraints {
    companion object {
        public const val ROLE_TABLE_NAME: String = "roles"
        public const val PERMISSIONS_TABLE_NAME : String = "permissions"
        public const val ROLE_PERMISSIONS_TABLE_NAME : String = "role_permissions"
        public const val FILE_TABLE_NAME : String = "files"
        public const val USERS_TABLE_NAME : String = "users"
        public const val AUTH_SESSION_TABLE_NAME : String = "auth_sessions"
    }
}


class TableFieldSharedConstraints {
    companion object {
        public const val VARCHAR_SIZE : Int = 256;
        public const val UNIQUE_VALUE_SIZE : Int = 350;
        public const val PRICE_PRECISION : Int = 20;
        public const val PRICE_SCALE : Int = 2;
        public const val IIN_LENGTH : Int = 12;
        public const val BIN_LENGTH : Int = 12;
        public const val ORDER_LENGTH_MIN : Int = 6
        public const val ORDER_LENGTH_MAX: Int = 22;

        public const val TITLE_RU:String = "title_ru";
        public const val TITLE_KK:String = "title_kk";
        public const val TITLE_EN:String = "title_en";
        public const val DESCRIPTION_RU:String = "description_ru";
        public const val DESCRIPTION_KK:String = "description_kk";
        public const val DESCRIPTION_EN:String = "description_en";
        public const val VALUE:String = "value";
    }
}
