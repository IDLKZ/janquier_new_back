package kz.idl.presentation.controller.file

import io.github.smiley4.ktoropenapi.route
import io.ktor.server.http.content.staticFiles
import io.ktor.server.routing.Route
import kz.idl.core.config.AppConfig
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import java.io.File
import kotlin.getValue

class StaticFileController : KoinComponent {
    private val config by inject<AppConfig>()

    fun register(route: Route) {
        route.route {
            //1- IN DB 2 - IN FACT
            staticFiles(config.storage.accessDir, File(config.storage.uploadDir))
        }
    }

}