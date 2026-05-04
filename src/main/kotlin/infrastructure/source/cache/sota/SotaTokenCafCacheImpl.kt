package kz.idl.infrastructure.source.cache.sota

import com.github.benmanes.caffeine.cache.Caffeine
import kz.idl.core.config.AppConfig
import kz.idl.core.shared.logger.AppLogger
import kz.idl.domain.dto.sota.SotaTokenDTO
import kz.idl.domain.source.cache.sota.SotaTokenCafCache
import java.time.Duration

class SotaTokenCafCacheImpl(
    private val appConfig: AppConfig
) : SotaTokenCafCache {
    private val token:String = "sota_token"
    private val tokenCache = Caffeine.newBuilder()
        .expireAfterWrite(Duration.ofMinutes(appConfig.sota.tokenSaveMinutes))
        .maximumSize(1)
        .build<String, SotaTokenDTO>()

    override fun getSotaToken(): SotaTokenDTO? =
        AppLogger.logCache(this::class.java, "getSotaToken", token) {
            tokenCache.getIfPresent(token)
        }

    override fun saveSotaToken(dto: SotaTokenDTO) =
        AppLogger.logCache(this::class.java, "saveSotaToken", token) {
            tokenCache.put(token, dto)
        }

    override fun removeSotaToken() =
        AppLogger.logCache(this::class.java, "removeSotaToken", token) {
            tokenCache.invalidate(token)
        }
}