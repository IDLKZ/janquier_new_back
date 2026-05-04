package kz.idl.infrastructure.source.cache.kff_api

import com.github.benmanes.caffeine.cache.Caffeine
import kz.idl.core.config.AppConfig
import kz.idl.core.shared.logger.AppLogger
import kz.idl.domain.dto.kff_api.KffNationalLeagueCoachDTO
import kz.idl.domain.source.cache.kff_api.KffNationalLeagueCoachCafCache
import java.time.Duration

class KffNationalLeagueCoachCafCacheImpl (
    private val appConfig: AppConfig
): KffNationalLeagueCoachCafCache {

    private val cache = Caffeine.newBuilder()
        .expireAfterWrite(Duration.ofMinutes(appConfig.kffApi.leagueCoachesSaveMinutes))
        .maximumSize(100)
        .build<String, List<KffNationalLeagueCoachDTO>>()

    override fun generateToken(locale: String, leagueId: Long): String {
        return "kff_national_league_coach_$locale-$leagueId"
    }

    override fun get(key: String): List<KffNationalLeagueCoachDTO>? =
        AppLogger.logCache(this::class.java, "get", key) {
            cache.getIfPresent(key)
        }

    override fun set(
        key: String,
        value: List<KffNationalLeagueCoachDTO>
    ) =
        AppLogger.logCache(this::class.java, "set", key) {
            cache.put(key, value)
        }

    override fun remove(key: String) =
        AppLogger.logCache(this::class.java, "remove", key) {
            cache.invalidate(key)
        }

}