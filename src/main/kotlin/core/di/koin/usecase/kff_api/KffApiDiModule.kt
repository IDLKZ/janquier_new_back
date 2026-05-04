package kz.idl.core.di.koin.usecase.kff_api

import kz.idl.domain.use_case.kff_api.GetKffNationalFutureLeagueUseCase
import kz.idl.domain.use_case.kff_api.GetKffNationalLeagueCoachUseCase
import kz.idl.domain.use_case.kff_api.GetKffNationalLeaguePlayerUseCase
import kz.idl.domain.use_case.kff_api.GetKffNationalLeagueUseCase
import kz.idl.domain.use_case.kff_api.GetKffNationalNewsUseCase
import kz.idl.domain.use_case.kff_api.GetKffNationalPastLeagueUseCase
import kz.idl.domain.use_case.kff_api.GetKffSingleNewsUseCase
import org.koin.core.module.Module

fun Module.kffApiDiModule() {
    factory { GetKffNationalFutureLeagueUseCase(get()) }
    factory { GetKffNationalPastLeagueUseCase(get()) }
    factory { GetKffNationalLeagueUseCase(get()) }
    factory { GetKffNationalLeagueCoachUseCase(get()) }
    factory { GetKffNationalLeaguePlayerUseCase(get()) }
    factory { GetKffNationalNewsUseCase(get()) }
    factory { GetKffSingleNewsUseCase(get()) }
}