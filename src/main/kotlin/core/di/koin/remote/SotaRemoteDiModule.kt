package kz.idl.core.di.koin.remote

import kz.idl.domain.source.remote.sota.SotaGamesRemoteService
import kz.idl.domain.source.remote.sota.SotaMatchLineupRemoteService
import kz.idl.domain.source.remote.sota.SotaPlayerStatsRemoteService
import kz.idl.domain.source.remote.sota.SotaScoreTableRemoteService
import kz.idl.domain.source.remote.sota.SotaTeamStatsRemoteService
import kz.idl.domain.source.remote.sota.SotaTokenRemoteService
import kz.idl.domain.source.remote.sota.SotaTournamentRemoteService
import kz.idl.infrastructure.source.remote.sota.SotaGamesRemoteServiceImpl
import kz.idl.infrastructure.source.remote.sota.SotaMatchLineupRemoteServiceImpl
import kz.idl.infrastructure.source.remote.sota.SotaPlayerStatsRemoteServiceImpl
import kz.idl.infrastructure.source.remote.sota.SotaScoreTableRemoteServiceImpl
import kz.idl.infrastructure.source.remote.sota.SotaTeamStatsRemoteServiceImpl
import kz.idl.infrastructure.source.remote.sota.SotaTokenRemoteServiceImpl
import kz.idl.infrastructure.source.remote.sota.SotaTournamentRemoteServiceImpl
import org.koin.core.qualifier.named
import org.koin.dsl.module

val sotaRemoteDiModule = module  {
    //1.Remote Services in Sota
    //1.Sota Token
    single<SotaTokenRemoteService>{
        SotaTokenRemoteServiceImpl(
            appConfig = get(),
            sotaHttpClient = get(named("sotaClient")),
            sotaTokenCafCache = get()
        )
    }
    //2. Sota Tournaments
    single<SotaTournamentRemoteService>{
        SotaTournamentRemoteServiceImpl(
            appConfig = get(),
            validator = get(),
            cache = get(),
            httpClient = get(named("sotaClient")),
            sotaTokenService = get()
        )
    }

    //3. Sota Score Tables
    single<SotaScoreTableRemoteService>{
        SotaScoreTableRemoteServiceImpl(
            appConfig = get(),
            sotaScoreTableCaffeine = get(),
            sotaTokenRemoteService = get(),
            sotaHttpClient = get(named("sotaClient")),
        )
    }

    //4. Sota Games
    single<SotaGamesRemoteService>{
        SotaGamesRemoteServiceImpl(
            appConfig = get(),
            caffeine = get(),
            sotaTokenRemoteService = get(),
            sotaHttpClient = get(named("sotaClient")),
        )
    }

    //5. Game Player
    single<SotaPlayerStatsRemoteService>{
        SotaPlayerStatsRemoteServiceImpl(
            appConfig = get(),
            sotaPlayerStatsCaffeine = get(),
            sotaTokenRemoteService = get(),
            sotaHttpClient = get(named("sotaClient")),
        )
    }

    //6. Game Team
    single<SotaTeamStatsRemoteService>{
        SotaTeamStatsRemoteServiceImpl(
            appConfig = get(),
            sotaTeamStatsCaffeine = get(),
            sotaTokenRemoteService = get(),
            sotaHttpClient = get(named("sotaClient"))
        )
    }

    //7. Game Match Line Up
    single<SotaMatchLineupRemoteService>{
        SotaMatchLineupRemoteServiceImpl(
            appConfig = get(),
            sotaMatchLineupCaffeine = get(),
            sotaTokenRemoteService = get(),
            sotaHttpClient = get(named("sotaClient")),
        )
    }
}