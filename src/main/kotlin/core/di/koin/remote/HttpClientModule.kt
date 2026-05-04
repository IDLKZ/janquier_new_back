package kz.idl.core.di.koin.remote

import io.ktor.client.HttpClient
import kz.idl.infrastructure.http.KffApiClient
import kz.idl.infrastructure.http.SotaHttpClient
import org.koin.core.qualifier.named
import org.koin.dsl.module

val httpClientModule = module   {
    single<HttpClient>(named("sotaClient")) {
        SotaHttpClient(appConfig = get()).create()
    }
    single<HttpClient>(named("kffApiClient")){
        KffApiClient(appConfig = get()).create()
    }
}