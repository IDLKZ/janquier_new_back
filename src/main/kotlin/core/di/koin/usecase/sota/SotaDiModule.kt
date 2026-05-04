package kz.idl.core.di.koin.usecase.sota

import kz.idl.domain.use_case.sota.query.GetSotaGamesUseCase
import kz.idl.domain.use_case.sota.query.GetSotaMatchLineupUseCase
import kz.idl.domain.use_case.sota.query.GetSotaPlayerStatsUseCase
import kz.idl.domain.use_case.sota.query.GetSotaScoreTablesUseCase
import kz.idl.domain.use_case.sota.query.GetSotaTeamStatsUseCase
import kz.idl.domain.use_case.sota.query.SotaGetTokenUseCase
import kz.idl.domain.use_case.sota.query.SotaTournamentUseCase
import org.koin.core.module.Module

fun Module.sotaModule() {
    factory { SotaGetTokenUseCase(get()) }
    factory { SotaTournamentUseCase(get()) }
    factory { GetSotaScoreTablesUseCase(get()) }
    factory { GetSotaGamesUseCase(get()) }
    factory { GetSotaPlayerStatsUseCase(get()) }
    factory { GetSotaTeamStatsUseCase(get()) }
    factory { GetSotaMatchLineupUseCase(get()) }
}