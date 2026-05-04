package kz.idl.core.di.koin.remote
import org.koin.dsl.module

val remoteClientModules = module{
    includes(
        httpClientModule,
        sotaRemoteDiModule,
        kffApiDiModule,
    )
}