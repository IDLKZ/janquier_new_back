package kz.idl.infrastructure.source.cache.kff_api

import com.github.benmanes.caffeine.cache.Caffeine
import kz.idl.core.config.AppConfig
import kz.idl.core.shared.logger.AppLogger
import kz.idl.domain.dto.kff_api.KffNationalPlayerDTO
import kz.idl.domain.source.cache.kff_api.KffNationalLeaguePlayerCafCache
import java.time.Duration

class KffNationalLeaguePlayerCafCacheImpl(
    private val appConfig: AppConfig
) : KffNationalLeaguePlayerCafCache {
    private val cache = Caffeine.newBuilder()
        .expireAfterWrite(Duration.ofMinutes(appConfig.kffApi.leaguePlayersSaveMinutes))
        .maximumSize(100)
        .build<String, List<KffNationalPlayerDTO>>()

    override fun generateToken(locale: String, leagueId: Long): String {
        return "kff_national_league_player_$locale-$leagueId"
    }

    override fun get(key: String): List<KffNationalPlayerDTO>? =
        AppLogger.logCache(this::class.java, "get", key) {
            cache.getIfPresent(key)
        }

    override fun set(
        key: String,
        value: List<KffNationalPlayerDTO>
    ) =
        AppLogger.logCache(this::class.java, "set", key) {
            cache.put(key, value)
        }

    override fun remove(key: String) =
        AppLogger.logCache(this::class.java, "remove", key) {
            cache.invalidate(key)
        }
}