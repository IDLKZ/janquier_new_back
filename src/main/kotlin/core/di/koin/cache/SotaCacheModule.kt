package kz.idl.core.di.koin.cache

import kz.idl.domain.source.cache.sota.SotaGamesCafCache
import kz.idl.domain.source.cache.sota.SotaMatchLineupCafCache
import kz.idl.domain.source.cache.sota.SotaPlayerStatsCafCache
import kz.idl.domain.source.cache.sota.SotaScoreTableCafCache
import kz.idl.domain.source.cache.sota.SotaTeamStatsCafCache
import kz.idl.domain.source.cache.sota.SotaTokenCafCache
import kz.idl.domain.source.cache.sota.SotaTournamentCafCache
import kz.idl.infrastructure.source.cache.sota.SotaGamesCafCacheImpl
import kz.idl.infrastructure.source.cache.sota.SotaMatchLineupCafCacheImpl
import kz.idl.infrastructure.source.cache.sota.SotaPlayerStatsCafCacheImpl
import kz.idl.infrastructure.source.cache.sota.SotaScoreTableCafCacheImpl
import kz.idl.infrastructure.source.cache.sota.SotaTeamStatsCafCacheImpl
import kz.idl.infrastructure.source.cache.sota.SotaTokenCafCacheImpl
import kz.idl.infrastructure.source.cache.sota.SotaTournamentCafCacheImpl
import org.koin.dsl.module

val sotaCacheModule = module {
    //Sota
    single<SotaTokenCafCache> {
        SotaTokenCafCacheImpl(
            get()
        )
    }
    single<SotaTournamentCafCache> {
        SotaTournamentCafCacheImpl()
    }

    single<SotaScoreTableCafCache> {
        SotaScoreTableCafCacheImpl(
            appConfig = get()
        )
    }

    single<SotaGamesCafCache> {
        SotaGamesCafCacheImpl(
            appConfig = get()
        )
    }

    single<SotaPlayerStatsCafCache> {
        SotaPlayerStatsCafCacheImpl(
            appConfig = get()
        )
    }

    single<SotaTeamStatsCafCache> {
        SotaTeamStatsCafCacheImpl(
            appConfig = get()
        )
    }

    single<SotaMatchLineupCafCache> {
        SotaMatchLineupCafCacheImpl(
            appConfig = get()
        )
    }
}