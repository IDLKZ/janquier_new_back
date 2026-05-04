package kz.idl.domain.filter

import io.ktor.http.Parameters
import kotlin.reflect.KClass
import kotlin.reflect.KParameter
import kotlin.reflect.KType
import kotlin.reflect.full.primaryConstructor

/**
 * Универсальный парсер для удаленных фильтров (Remote).
 * Работает через рефлексию, преобразуя строковые параметры Ktor в типы данных Kotlin.
 */
abstract class BaseRemoteQueryParameter<F : Any>(
    private val filterClass: KClass<F>
) {

    open fun fromParameter(parameters: Parameters): F {
        val ctor = filterClass.primaryConstructor
            ?: error("Фильтр ${filterClass.simpleName} должен иметь первичный конструктор")

        val args = mutableMapOf<KParameter, Any?>()

        ctor.parameters.forEach { param ->
            val name = param.name ?: return@forEach

            val rawValue = parameters[name]
            val converted = convertValue(rawValue, param.type)

            // Если значение есть ИЛИ параметр обязательный (нет дефолтного значения), добавляем в аргументы
            if (converted != null || !param.isOptional) {
                args[param] = converted
            }
        }

        return ctor.callBy(args)
    }

    private fun convertValue(value: String?, type: KType): Any? {
        if (value == null) return null

        return when (type.classifier) {
            String::class -> value
            Int::class -> value.toIntOrNull()
            Long::class -> value.toLongOrNull()
            Double::class -> value.toDoubleOrNull()
            Float::class -> value.toFloatOrNull()
            Boolean::class -> value.toBooleanStrictOrNull()
            List::class -> parseList(value, type)
            else -> parseEnum(value, type.classifier)
        }
    }

    private fun parseList(value: String, type: KType): List<Any?> {
        val argType = type.arguments.firstOrNull()?.type?.classifier
        return value.split(",").map { it.trim() }.mapNotNull {
            when (argType) {
                Long::class -> it.toLongOrNull()
                Int::class -> it.toIntOrNull()
                String::class -> it
                else -> null
            }
        }
    }

    private fun parseEnum(value: String, classifier: Any?): Any? {
        if (classifier !is KClass<*>) return null
        val javaClass = classifier.java

        if (!javaClass.isEnum) return null

        return javaClass.enumConstants?.firstOrNull {
            (it as Enum<*>).name.equals(value, ignoreCase = true)
        }
    }
}