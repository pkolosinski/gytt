package dev.pkolosinski.gyst.server.task.dto

import arrow.core.None
import arrow.core.Option
import arrow.core.Some
import dev.pkolosinski.gyst.core.task.TaskPatch
import dev.pkolosinski.gyst.server.shared.LocalDateSerializer
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject

/**
 * Parsed from a raw [JsonObject] because a patch must tell an absent property (unchanged) from an
 * explicit `null` (cleared).
 */
object TaskPatchDto {
    fun toDomain(body: JsonObject): TaskPatch {
        fun <T> field(name: String, read: (JsonElement) -> T): Option<T> =
            body[name]?.let { Some(read(it)) } ?: None

        fun <T> nullableField(
            name: String,
            read: (JsonElement) -> T,
        ): Option<T?> = field(name) { if (it is JsonNull) null else read(it) }

        return TaskPatch(
            title = field("title") { Json.decodeFromJsonElement(String.serializer(), it) },
            description = nullableField("description") {
                Json.decodeFromJsonElement(String.serializer(), it)
            },
            status = field("status") {
                Json.decodeFromJsonElement(TaskStatusDto.serializer(), it).toDomain()
            },
            steps = field("steps") {
                Json.decodeFromJsonElement(ListSerializer(TaskStepDto.serializer()), it)
                    .map(TaskStepDto::toDomain)
            },
            startedOn = field("startedOn") {
                Json.decodeFromJsonElement(LocalDateSerializer, it)
            },
            completedOn = nullableField("completedOn") {
                Json.decodeFromJsonElement(LocalDateSerializer, it)
            },
        )
    }
}
