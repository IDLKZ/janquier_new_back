package kz.idl.core.di.koin.remote

import kz.idl.domain.source.cache.kff_api.KffNationalFutureLeagueCafCache
import kz.idl.domain.source.cache.kff_api.KffNationalLeagueCafCache
import kz.idl.domain.source.cache.kff_api.KffNationalLeagueCoachCafCache
import kz.idl.domain.source.cache.kff_api.KffNationalLeaguePlayerCafCache
import kz.idl.domain.source.cache.kff_api.KffNationalPastLeagueCafCache
import kz.idl.domain.source.remote.kff_api.KffNationalFutureLeagueRemoteService
import kz.idl.domain.source.remote.kff_api.KffNationalLeagueCoachRemoteService
import kz.idl.domain.source.remote.kff_api.KffNationalLeaguePlayerRemoteService
import kz.idl.domain.source.remote.kff_api.KffNationalLeagueRemoteService
import kz.idl.domain.source.remote.kff_api.KffNationalNewsRemoteService
import kz.idl.domain.source.remote.kff_api.KffNationalPastLeagueRemoteService
import kz.idl.domain.source.remote.kff_api.KffSingleNewsRemoteService
import kz.idl.infrastructure.source.remote.kff_api.KffNationalFutureLeagueRemoteServiceImpl
import kz.idl.infrastructure.source.remote.kff_api.KffNationalLeagueCoachRemoteServiceImpl
import kz.idl.infrastructure.source.remote.kff_api.KffNationalLeaguePlayerRemoteServiceImpl
import kz.idl.infrastructure.source.remote.kff_api.KffNationalLeagueRemoteServiceImpl
import kz.idl.infrastructure.source.remote.kff_api.KffNationalNewsRemoteServiceImpl
import kz.idl.infrastructure.source.remote.kff_api.KffNationalPastLeagueRemoteServiceImpl
import kz.idl.infrastructure.source.remote.kff_api.KffSingleNewsRemoteServiceImpl
import org.koin.core.qualifier.named
import org.koin.dsl.module

val kffApiDiModule = module  {
    //Future Match
    single<KffNationalFutureLeagueRemoteService> {
        KffNationalFutureLeagueRemoteServiceImpl(
            appConfig = get(),
            httpClient = get(named("kffApiClient")),
            caffeine = get<KffNationalFutureLeagueCafCache>()
        )
    }
    //Past Match
    single<KffNationalPastLeagueRemoteService> {
        KffNationalPastLeagueRemoteServiceImpl(
            appConfig = get(),
            httpClient = get(named("kffApiClient")),
            caffeine = get<KffNationalPastLeagueCafCache>()
        )
    }
    //Leagues
    single<KffNationalLeagueRemoteService> {
        KffNationalLeagueRemoteServiceImpl(
            appConfig = get(),
            httpClient = get(named("kffApiClient")),
            caffeine = get<KffNationalLeagueCafCache>()
        )
    }
    //Coach
    single<KffNationalLeagueCoachRemoteService> {
        KffNationalLeagueCoachRemoteServiceImpl(
            appConfig = get(),
            httpClient = get(named("kffApiClient")),
            caffeine = get<KffNationalLeagueCoachCafCache>()
        )
    }
    //Player
    single<KffNationalLeaguePlayerRemoteService> {
        KffNationalLeaguePlayerRemoteServiceImpl(
            appConfig = get(),
            httpClient = get(named("kffApiClient")),
            caffeine = get<KffNationalLeaguePlayerCafCache>()
        )
    }
    //News
    single<KffNationalNewsRemoteService> {
        KffNationalNewsRemoteServiceImpl(
            appConfig = get(),
            httpClient = get(named("kffApiClient")),
            validator = get()
        )
    }
    //Single News
    single<KffSingleNewsRemoteService> {
        KffSingleNewsRemoteServiceImpl(
            appConfig = get(),
            httpClient = get(named("kffApiClient")),
        )
    }
}