package kz.idl.core.di.koin.service

import kz.idl.core.config.AppConfig
import kz.idl.domain.source.service.file.FileService
import kz.idl.infrastructure.source.service.file.FileServiceImpl
import org.koin.dsl.module

val fileServiceDiModule = module  {
    single<FileService> {
        FileServiceImpl(config = get<AppConfig>().storage)
    }
}