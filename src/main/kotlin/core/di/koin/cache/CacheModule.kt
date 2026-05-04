package kz.idl.core.di.koin.cache

import org.koin.dsl.module

val cacheModule = module {
    includes(
        sotaCacheModule,
        kffApiCacheModule,
    )
}