package kz.idl.infrastructure.source.cache.sota

import com.github.benmanes.caffeine.cache.Caffeine
import kz.idl.core.shared.logger.AppLogger
import kz.idl.domain.dto.sota.SotaGameDTO
import kz.idl.domain.source.cache.sota.SotaGamesCafCache
import kz.idl.infrastructure.filter.sota.sota_games.SotaGameFilter
import kz.idl.core.config.AppConfig
import kz.idl.core.shared.utils.CaffeineCacheKey
import java.time.Duration

class SotaGamesCafCacheImpl(
    private val appConfig: AppConfig
): SotaGamesCafCache {
    private val cache = Caffeine.newBuilder()
        .expireAfterWrite(Duration.ofMinutes(appConfig.sota.gamesSaveMinutes))
        .maximumSize(1000)
        .build<String, List<SotaGameDTO>>()

    override fun get(token: String): List<SotaGameDTO>? =
        AppLogger.logCache(this::class.java, "get", token) {
            cache.getIfPresent(token)
        }

    override fun set(token: String, dto: List<SotaGameDTO>) =
        AppLogger.logCache(this::class.java, "set", token) {
            cache.put(token, dto)
        }

    override fun invalidate(token: String) =
        AppLogger.logCache(this::class.java, "invalidate", token) {
            cache.invalidate(token)
        }

    override fun generateToken(
        lang: String,
        filter: SotaGameFilter
    ): String {
        return "sota_games_${lang}_${CaffeineCacheKey.generateToken(filter)}"
    }
}