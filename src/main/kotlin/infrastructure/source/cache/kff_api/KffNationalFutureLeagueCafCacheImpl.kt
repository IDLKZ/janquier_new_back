package kz.idl.infrastructure.source.cache.kff_api

import com.github.benmanes.caffeine.cache.Caffeine
import kz.idl.core.config.AppConfig
import kz.idl.core.shared.logger.AppLogger
import kz.idl.domain.dto.kff_api.KffNationalFutureMatchDTO
import kz.idl.domain.source.cache.kff_api.KffNationalFutureLeagueCafCache
import java.time.Duration

class KffNationalFutureLeagueCafCacheImpl(
    private val appConfig: AppConfig
) : KffNationalFutureLeagueCafCache {

    private val cache = Caffeine.newBuilder()
        .expireAfterWrite(Duration.ofMinutes(appConfig.kffApi.leagueFutureMatchesSavesMinutes))
        .maximumSize(500)
        .build<String, List<KffNationalFutureMatchDTO>>()

    override fun generateToken(locale: String, leagueId: Long): String =
        "kff_league_future_matches_$locale-$leagueId"

    override fun get(key: String): List<KffNationalFutureMatchDTO>? =
        AppLogger.logCache(this::class.java, "get", key) {
            cache.getIfPresent(key)
        }

    override fun set(key: String, value: List<KffNationalFutureMatchDTO>) =
        AppLogger.logCache(this::class.java, "set", key) {
            cache.put(key, value)
        }

    override fun remove(key: String) =
        AppLogger.logCache(this::class.java, "remove", key) {
            cache.invalidate(key)
        }
}