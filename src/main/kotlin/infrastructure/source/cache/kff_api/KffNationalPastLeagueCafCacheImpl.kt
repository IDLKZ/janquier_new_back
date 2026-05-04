package kz.idl.infrastructure.source.cache.kff_api

import com.github.benmanes.caffeine.cache.Caffeine
import kz.idl.core.shared.logger.AppLogger
import kz.idl.domain.source.cache.kff_api.KffNationalPastLeagueCafCache
import kz.idl.core.config.AppConfig
import kz.idl.domain.dto.kff_api.KffNationalPastMatchDTO
import java.time.Duration

class KffNationalPastLeagueCafCacheImpl(
    private val appConfig: AppConfig
): KffNationalPastLeagueCafCache {

    private val cache = Caffeine.newBuilder()
        .expireAfterWrite(Duration.ofMinutes(appConfig.kffApi.leaguePastMatchesSavesMinutes))
        .maximumSize(500)
        .build<String, List<KffNationalPastMatchDTO>>()

    override fun generateToken(locale: String, leagueId: Long): String {
        return "kff_league_past_matches_$locale-$leagueId"
    }

    override fun get(key: String): List<KffNationalPastMatchDTO>? =
        AppLogger.logCache(this::class.java, "get", key) {
            cache.getIfPresent(key)
        }

    override fun set(
        key: String,
        value: List<KffNationalPastMatchDTO>
    ) =
        AppLogger.logCache(this::class.java, "set", key) {
            cache.put(key, value)
        }

    override fun remove(key: String) =
        AppLogger.logCache(this::class.java, "remove", key) {
            cache.invalidate(key)
        }
}