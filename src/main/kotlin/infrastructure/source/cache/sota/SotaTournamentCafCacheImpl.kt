package kz.idl.infrastructure.source.cache.sota

import com.github.benmanes.caffeine.cache.Caffeine
import kz.idl.core.shared.logger.AppLogger
import kz.idl.core.shared.utils.CaffeineCacheKey
import kz.idl.domain.dto.sota.SotaTournamentDTO
import kz.idl.domain.source.cache.sota.SotaTournamentCafCache
import kz.idl.infrastructure.filter.sota.SotaTournamentFilter
import java.time.Duration

class SotaTournamentCafCacheImpl : SotaTournamentCafCache {

    private val cache = Caffeine.newBuilder()
        .expireAfterWrite(Duration.ofMinutes(60))
        .maximumSize(100)
        .build<String, List<SotaTournamentDTO>>()

    override fun saveTournaments(
        key: String,
        dtos: List<SotaTournamentDTO>
    ) =
        AppLogger.logCache(this::class.java, "saveTournaments", key) {
            cache.put(key, dtos)
        }

    override fun removeTournaments(key: String) =
        AppLogger.logCache(this::class.java, "removeTournaments", key) {
            cache.invalidate(key)
        }

    override fun getTournaments(key: String): List<SotaTournamentDTO>? =
        AppLogger.logCache(this::class.java, "getTournaments", key) {
            cache.getIfPresent(key)
        }

    override fun generateToken(
        filter: SotaTournamentFilter,
        lang: String
    ): String {
        return "$lang-${CaffeineCacheKey.generateToken(filter)}"
    }


}