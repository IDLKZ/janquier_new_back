package kz.idl.core.shared.utils

import kotlin.reflect.full.memberProperties

class CaffeineCacheKey {
    companion object{
        fun generateToken(obj: Any): String {
            val kClass = obj::class
            val props = kClass.memberProperties
                .map { it.name to it.getter.call(obj) }
                .filter { it.second != null }
                .sortedBy { it.first }
                .joinToString(",") { "${it.first}=${it.second}" }

            return "${kClass.simpleName ?: "Unknown"}($props)"
        }
    }
}