package kz.idl.infrastructure.source.cache.sota

import com.github.benmanes.caffeine.cache.Caffeine
import kz.idl.core.shared.logger.AppLogger
import kz.idl.domain.source.cache.sota.SotaMatchLineupCafCache
import kz.idl.infrastructure.filter.sota.sota_match.SotaMatchLineupResponseDTO
import kz.idl.core.config.AppConfig
import java.time.Duration

class SotaMatchLineupCafCacheImpl(
    private val appConfig: AppConfig
) : SotaMatchLineupCafCache {

    private val cache = Caffeine.newBuilder()
        .expireAfterWrite(Duration.ofMinutes(appConfig.sota.gameLineupSaveMinutes))
        .maximumSize(1)
        .build<String, SotaMatchLineupResponseDTO>()

    override fun get(key: String): SotaMatchLineupResponseDTO? =
        AppLogger.logCache(this::class.java, "get", key) {
            cache.getIfPresent(key)
        }

    override fun set(key: String, dto: SotaMatchLineupResponseDTO) =
        AppLogger.logCache(this::class.java, "set", key) {
            cache.put(key, dto)
        }

    override fun invalidate(key: String) =
        AppLogger.logCache(this::class.java, "invalidate", key) {
            cache.invalidate(key)
        }

    override fun generateToken(lang: String, gameId: String): String {
        return "sota_match_lineup_${lang}_${gameId}"
    }
}
