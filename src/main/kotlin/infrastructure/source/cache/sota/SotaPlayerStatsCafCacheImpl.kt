package kz.idl.infrastructure.source.cache.sota

import com.github.benmanes.caffeine.cache.Caffeine
import kz.idl.core.shared.logger.AppLogger
import kz.idl.domain.source.cache.sota.SotaPlayerStatsCafCache
import kz.idl.infrastructure.filter.sota.sota_match.SotaPlayerStatsResponseDTO
import kz.idl.core.config.AppConfig
import java.time.Duration

class SotaPlayerStatsCafCacheImpl(
    private val appConfig: AppConfig
) : SotaPlayerStatsCafCache {

    private val cache = Caffeine.newBuilder()
        .expireAfterWrite(Duration.ofMinutes(appConfig.sota.gamePlayersSaveMinutes))
        .maximumSize(1)
        .build<String, SotaPlayerStatsResponseDTO>()

    override fun get(key: String): SotaPlayerStatsResponseDTO? =
        AppLogger.logCache(this::class.java, "get", key) {
            cache.getIfPresent(key)
        }

    override fun set(key: String, dto: SotaPlayerStatsResponseDTO) =
        AppLogger.logCache(this::class.java, "set", key) {
            cache.put(key, dto)
        }

    override fun invalidate(key: String) =
        AppLogger.logCache(this::class.java, "invalidate", key) {
            cache.invalidate(key)
        }

    override fun generateToken(lang: String, gameId: String): String {
        return "sota_player_stats_${lang}_${gameId}"
    }
}
