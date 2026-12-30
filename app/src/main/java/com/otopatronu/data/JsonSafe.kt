package com.otopatronu.data

import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.SerializationStrategy
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

object JsonSafe {
    val json: Json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        coerceInputValues = true
        isLenient = true
    }

    fun <T> encode(serializer: SerializationStrategy<T>, value: T): String =
        json.encodeToString(serializer, value)

    fun <T> decodeOrNull(serializer: DeserializationStrategy<T>, raw: String?): T? {
        if (raw.isNullOrBlank()) return null
        return runCatching { json.decodeFromString(serializer, raw) }.getOrNull()
    }

    fun parseElementOrNull(raw: String?): JsonElement? {
        if (raw.isNullOrBlank()) return null
        return runCatching { json.parseToJsonElement(raw) }.getOrNull()
    }

    fun asObjectOrNull(element: JsonElement?): JsonObject? =
        runCatching { element?.jsonObject }.getOrNull()

    fun asArrayOrNull(element: JsonElement?): JsonArray? =
        runCatching { element?.jsonArray }.getOrNull()

    fun asPrimitiveOrNull(element: JsonElement?): JsonPrimitive? =
        runCatching { element?.jsonPrimitive }.getOrNull()

    fun stringField(obj: JsonObject?, key: String, default: String = ""): String =
        asPrimitiveOrNull(obj?.get(key))?.content ?: default

    fun intField(obj: JsonObject?, key: String, default: Int = 0): Int =
        asPrimitiveOrNull(obj?.get(key))?.content?.toIntOrNull() ?: default

    fun longField(obj: JsonObject?, key: String, default: Long = 0L): Long =
        asPrimitiveOrNull(obj?.get(key))?.content?.toLongOrNull() ?: default

    fun validateGameStateJson(raw: String?): Boolean {
        val obj = asObjectOrNull(parseElementOrNull(raw)) ?: return false
        return obj.containsKey("cash") && obj.containsKey("day") && obj.containsKey("tier")
    }
}
