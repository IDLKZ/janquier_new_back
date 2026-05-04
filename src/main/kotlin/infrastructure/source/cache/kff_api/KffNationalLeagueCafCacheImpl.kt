package kz.idl.infrastructure.source.cache.kff_api

import com.github.benmanes.caffeine.cache.Caffeine
import kz.idl.core.config.AppConfig
import kz.idl.core.shared.logger.AppLogger
import kz.idl.domain.dto.kff_api.KffNationalLeagueDTO
import kz.idl.domain.source.cache.kff_api.KffNationalLeagueCafCache
import java.time.Duration

class KffNationalLeagueCafCacheImpl(private val appConfig: AppConfig) : KffNationalLeagueCafCache {

    private val cache = Caffeine.newBuilder()
        .expireAfterWrite(Duration.ofMinutes(appConfig.kffApi.nationalLeagueSaveMinutes))
        .maximumSize(100)
        .build<String, List<KffNationalLeagueDTO>>()

    override fun generateKey(locale: String): String {
        return "kff_national_leagues_$locale"
    }

    override fun get(key: String): List<KffNationalLeagueDTO>? =
        AppLogger.logCache(this::class.java, "get", key) {
            cache.getIfPresent(key)
        }

    override fun set(
        key: String,
        value: List<KffNationalLeagueDTO>
    ) =
        AppLogger.logCache(this::class.java, "set", key) {
            cache.put(key, value)
        }

    override fun remove(key: String) =
        AppLogger.logCache(this::class.java, "remove", key) {
            cache.invalidate(key)
        }

}