package kz.idl.infrastructure.source.cache.sota

import com.github.benmanes.caffeine.cache.Caffeine
import kz.idl.core.shared.logger.AppLogger
import kz.idl.domain.source.cache.sota.SotaTeamStatsCafCache
import kz.idl.infrastructure.filter.sota.sota_match.SotaTeamStatsResponseDTO
import kz.idl.core.config.AppConfig
import java.time.Duration

class SotaTeamStatsCafCacheImpl(
    private val appConfig: AppConfig
) : SotaTeamStatsCafCache {

    private val cache = Caffeine.newBuilder()
        .expireAfterWrite(Duration.ofMinutes(appConfig.sota.gameTeamsSaveMinutes))
        .maximumSize(1)
        .build<String, SotaTeamStatsResponseDTO>()

    override fun get(key: String): SotaTeamStatsResponseDTO? =
        AppLogger.logCache(this::class.java, "get", key) {
            cache.getIfPresent(key)
        }

    override fun set(key: String, dto: SotaTeamStatsResponseDTO) =
        AppLogger.logCache(this::class.java, "set", key) {
            cache.put(key, dto)
        }

    override fun invalidate(key: String) =
        AppLogger.logCache(this::class.java, "invalidate", key) {
            cache.invalidate(key)
        }

    override fun generateToken(lang: String, gameId: String): String {
        return "sota_team_stats_${lang}_${gameId}"
    }
}
