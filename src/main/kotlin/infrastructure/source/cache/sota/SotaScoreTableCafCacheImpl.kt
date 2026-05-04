package kz.idl.infrastructure.source.cache.sota

import com.github.benmanes.caffeine.cache.Caffeine
import kz.idl.core.shared.logger.AppLogger
import kz.idl.domain.source.cache.sota.SotaScoreTableCafCache
import kz.idl.infrastructure.filter.sota.sota_score_table.SotaScoreTableResponseDTO
import kz.idl.core.config.AppConfig
import kz.idl.domain.dto.sota.SotaTournamentDTO
import java.time.Duration

class SotaScoreTableCafCacheImpl (
    private val appConfig: AppConfig
): SotaScoreTableCafCache {

    private val cache = Caffeine.newBuilder()
        .expireAfterWrite(Duration.ofMinutes(appConfig.sota.scoreTableSaveMinute))
        .maximumSize(100)
        .build<String, SotaScoreTableResponseDTO>()

    override fun get(key: String): SotaScoreTableResponseDTO? =
        AppLogger.logCache(this::class.java, "get", key) {
            cache.getIfPresent(key)
        }

    override fun set(key: String, dto: SotaScoreTableResponseDTO) =
        AppLogger.logCache(this::class.java, "set", key) {
            cache.put(key, dto)
        }

    override fun invalidate(key: String) =
        AppLogger.logCache(this::class.java, "invalidate", key) {
            cache.invalidate(key)
        }

    override fun generateToken(lang: String, seasonId: Long): String {
        return "sota_score_table_${lang}_${seasonId}"
    }
}