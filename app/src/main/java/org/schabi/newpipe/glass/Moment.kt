// SPDX-License-Identifier: GPL-3.0-or-later
package org.schabi.newpipe.glass

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** The service and URL identify the stream. Notes need no remote account or watch history. */
@Serializable
internal data class Moment(
    val service: Int,
    val url: String,
    val title: String,
    val type: String,
    val position: Long,
    val created: Long,
    val note: String = ""
) {
    val key: String get() = "$service:$position:$url"

    fun encode(): String = Json.encodeToString(this)

    companion object {
        fun select(records: Collection<*>, service: Int?, url: String?): List<Moment> {
            val moments = records.mapNotNull { record ->
                if (record !is String) return@mapNotNull null
                runCatching { Json.decodeFromString<Moment>(record) }.getOrNull()
                    ?.takeIf { it.position >= 0 && it.url.isNotBlank() }
            }
            return if (service == null) {
                moments.sortedByDescending { it.created }
            } else {
                moments.filter { it.service == service && it.url == url }.sortedBy { it.position }
            }
        }
    }
}
