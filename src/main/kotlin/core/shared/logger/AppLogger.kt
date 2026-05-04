package kz.idl.core.shared.logger

import org.slf4j.LoggerFactory
import org.slf4j.MDC
import kotlin.time.measureTimedValue

object AppLogger {

    enum class Layer(val key: String) {
        CACHE("cache"),
        REMOTE("remote"),
        DB("db"),
        USE_CASE("use_case")
    }

    // ─── Cache (sync) ─────────────────────────────────────────────────────────
    fun <T> logCache(
        clazz: Class<*>,
        method: String,
        cacheKey: String,
        block: () -> T
    ): T {
        val log = LoggerFactory.getLogger(clazz)
        return try {
            MDC.put("layer", Layer.CACHE.key)
            MDC.put("method", method)
            MDC.put("cacheKey", cacheKey)
            val (result, duration) = measureTimedValue { block() }
            MDC.put("cacheHit", (result != null).toString())
            MDC.put("durationMs", duration.inWholeMilliseconds.toString())
            if (result != null) log.debug("Cache HIT  key=[$cacheKey]")
            else log.debug("Cache MISS key=[$cacheKey]")
            result
        } catch (e: Exception) {
            log.error("Cache ERROR method=[$method] key=[$cacheKey]", e)
            throw e
        } finally {
            MDC.clear()
        }
    }

    // ─── Remote (suspend) ─────────────────────────────────────────────────────
    suspend fun <T> logRemote(
        clazz: Class<*>,
        method: String,
        url: String = "",
        block: suspend () -> T
    ): T {
        val log = LoggerFactory.getLogger(clazz)
        return try {
            MDC.put("layer", Layer.REMOTE.key)
            MDC.put("method", method)
            MDC.put("url", url)
            val (result, duration) = measureTimedValue { block() }
            MDC.put("durationMs", duration.inWholeMilliseconds.toString())
            MDC.put("status", "success")
            log.debug("Remote OK method=[$method] duration=[${duration.inWholeMilliseconds}ms]")
            result
        } catch (e: Exception) {
            MDC.put("status", "error")
            log.error("Remote ERROR method=[$method]", e)
            throw e
        } finally {
            MDC.clear()
        }
    }

    // ─── DB (suspend — Exposed newSuspendedTransaction) ───────────────────────
    suspend fun <T> logDb(
        clazz: Class<*>,
        method: String,
        entityId: Any? = null,
        block: suspend () -> T
    ): T {
        val log = LoggerFactory.getLogger(clazz)
        return try {
            MDC.put("layer", Layer.DB.key)
            MDC.put("method", method)
            entityId?.let { MDC.put("entityId", it.toString()) }
            val (result, duration) = measureTimedValue { block() }
            MDC.put("durationMs", duration.inWholeMilliseconds.toString())
            MDC.put("status", "success")
            log.debug("DB OK method=[$method] duration=[${duration.inWholeMilliseconds}ms]")
            result
        } catch (e: Exception) {
            MDC.put("status", "error")
            log.error("DB ERROR method=[$method] entityId=[$entityId]", e)
            throw e
        } finally {
            MDC.clear()
        }
    }
}

// Suspend-версии для remote/use_case
suspend fun <T> AppLogger.logRemoteSuspend(
    clazz: Class<*>,
    method: String,
    url: String = "",
    block: suspend () -> T
): T {
    val log = LoggerFactory.getLogger(clazz)
    return try {
        MDC.put("layer", AppLogger.Layer.REMOTE.key)
        MDC.put("method", method)
        MDC.put("url", url)
        val start = System.currentTimeMillis()
        val result = block()
        val duration = System.currentTimeMillis() - start
        MDC.put("durationMs", duration.toString())
        MDC.put("status", "success")
        log.debug("Remote OK method=[$method] duration=[${duration}ms]")
        result
    } catch (e: Exception) {
        MDC.put("status", "error")
        log.error("Remote ERROR method=[$method]", e)
        throw e
    } finally {
        MDC.clear()
    }
}