package kz.idl.core.di.koin.cache

import kz.idl.domain.source.cache.kff_api.KffNationalFutureLeagueCafCache
import kz.idl.domain.source.cache.kff_api.KffNationalLeagueCafCache
import kz.idl.domain.source.cache.kff_api.KffNationalLeagueCoachCafCache
import kz.idl.domain.source.cache.kff_api.KffNationalLeaguePlayerCafCache
import kz.idl.domain.source.cache.kff_api.KffNationalPastLeagueCafCache
import kz.idl.infrastructure.source.cache.kff_api.KffNationalFutureLeagueCafCacheImpl
import kz.idl.infrastructure.source.cache.kff_api.KffNationalLeagueCafCacheImpl
import kz.idl.infrastructure.source.cache.kff_api.KffNationalLeagueCoachCafCacheImpl
import kz.idl.infrastructure.source.cache.kff_api.KffNationalLeaguePlayerCafCacheImpl
import kz.idl.infrastructure.source.cache.kff_api.KffNationalPastLeagueCafCacheImpl
import org.koin.dsl.module

val kffApiCacheModule = module  {
    //KffApi
    single<KffNationalFutureLeagueCafCache> {
        KffNationalFutureLeagueCafCacheImpl(
            appConfig = get()
        )
    }

    single<KffNationalPastLeagueCafCache> {
        KffNationalPastLeagueCafCacheImpl(
            appConfig = get()
        )
    }

    single<KffNationalLeagueCafCache> {
        KffNationalLeagueCafCacheImpl(
            appConfig = get()
        )
    }

    single<KffNationalLeagueCoachCafCache> {
        KffNationalLeagueCoachCafCacheImpl(
            appConfig = get()
        )
    }

    single<KffNationalLeaguePlayerCafCache>{
        KffNationalLeaguePlayerCafCacheImpl(
            appConfig = get()
        )
    }
}