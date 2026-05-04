package kz.idl.core.di.koin.usecase.file

import kz.idl.domain.use_case.file.command.FileCreateUseCase
import kz.idl.domain.use_case.file.command.FileDeleteUseCase
import kz.idl.domain.use_case.file.command.FileUpdateUseCase
import kz.idl.domain.use_case.file.query.FileGetByIdUseCase
import kz.idl.domain.use_case.file.query.FilePaginateUseCase
import org.koin.core.module.Module

fun Module.fileUseCaseDiModule() {
    factory { FileCreateUseCase(get(), get()) }
    factory { FileUpdateUseCase(get(), get()) }
    factory { FileDeleteUseCase(get(), get()) }
    factory { FilePaginateUseCase(get()) }
    factory { FileGetByIdUseCase(get()) }
}