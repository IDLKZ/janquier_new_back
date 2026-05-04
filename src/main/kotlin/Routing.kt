package kz.idl

import io.ktor.server.application.*
import io.ktor.server.http.content.staticFiles
import io.ktor.server.routing.*
import kz.idl.core.shared.constrained.ApiRouteConstrained
import kz.idl.presentation.controller.auth.AuthController
import kz.idl.presentation.controller.auth_session.AuthSessionController
import kz.idl.presentation.controller.file.FileController
import kz.idl.presentation.controller.file.StaticFileController
import kz.idl.presentation.controller.home.HomeController
import kz.idl.presentation.controller.kff_api.KffApiController
import kz.idl.presentation.controller.permission.PermissionController
import kz.idl.presentation.controller.role.RoleController
import kz.idl.presentation.controller.role_permission.RolePermissionController
import kz.idl.presentation.controller.sota.SotaController
import kz.idl.presentation.controller.swagger.SwaggerController
import kz.idl.presentation.controller.user.UserController

fun Application.configureRouting() {
    routing {
        //Swagger документация
        SwaggerController().register(this,"swagger")
        //Role
        RoleController().register(this, ApiRouteConstrained.API_ROLES)
        //Permission
        PermissionController().register(this, ApiRouteConstrained.API_PERMISSIONS)
        //RolePermission
        RolePermissionController().register(this, ApiRouteConstrained.API_ROLE_PERMISSIONS)
        //Sota Token
        SotaController().register(this, ApiRouteConstrained.SOTA_URL)
        //Kff Api
        KffApiController().register(this, ApiRouteConstrained.KFF_API_URL)
        //File
        FileController().register(this, ApiRouteConstrained.API_FILE)
        StaticFileController().register(this)
        //User
        UserController().register(this, ApiRouteConstrained.API_USERS)
        //AuthSession
        AuthSessionController().register(this, ApiRouteConstrained.API_AUTH_SESSIONS)
        //Auth
        AuthController().register(this, ApiRouteConstrained.API_AUTH)
        //Home
        HomeController().register(this, "")

    }
}
