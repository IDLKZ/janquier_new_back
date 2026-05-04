package kz.idl.core.di.db

import io.ktor.server.application.Application
import kz.idl.core.db.DatabaseClient
import org.koin.dsl.module
import org.koin.dsl.onClose

val databaseModule = module {
        single(createdAtStart = true){
            DatabaseClient(get()).apply { init() }
        }.onClose { it?.close() }
        single {
            get<DatabaseClient>().getDatabase()
        }

}