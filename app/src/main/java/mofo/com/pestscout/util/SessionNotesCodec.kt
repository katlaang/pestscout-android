package mofo.com.pestscout.util

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonPrimitive

data class HotspotIssueNote(
    val id: String,
    val title: String,
    val bayTag: String = "",
    val benchTag: String = "",
    val note: String = "",
    val photoIds: List<String> = emptyList(),
    val rawJson: JsonObject? = null
)

data class ParsedSessionNotes(
    val plainText: String? = null,
    val hotspotIssues: List<HotspotIssueNote> = emptyList(),
    val rootObject: JsonObject? = null
)

object SessionNotesCodec {
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        encodeDefaults = true
    }

    private val plainTextKeys = listOf("plainText", "text", "remark", "remarks", "note", "notes")
    private val titleKeys = listOf("title", "name", "issueTitle")
    private val noteKeys = listOf("note", "notes", "description", "comment", "remark", "remarks")
    private val bayKeys = listOf("bayTag", "bay", "bayName")
    private val benchKeys = listOf("benchTag", "bedTag", "bench", "bed", "benchName", "bedName")
    private val photoKeys = listOf("photoIds", "photos")

    fun parse(rawNotes: String?): ParsedSessionNotes {
        if (rawNotes.isNullOrBlank()) {
            return ParsedSessionNotes()
        }

        val root = runCatching { json.parseToJsonElement(rawNotes) }.getOrNull() as? JsonObject
            ?: return ParsedSessionNotes(plainText = rawNotes)

        val hotspotIssues = (root["hotspotIssues"] as? JsonArray)
            ?.mapNotNull(::parseIssue)
            .orEmpty()

        val plainText = plainTextKeys.firstNotNullOfOrNull { key ->
            root[key]?.jsonPrimitive?.contentOrNull?.takeIf { it.isNotBlank() }
        }

        return ParsedSessionNotes(
            plainText = plainText,
            hotspotIssues = hotspotIssues,
            rootObject = root
        )
    }

    fun mergeHotspotIssues(rawNotes: String?, hotspotIssues: List<HotspotIssueNote>): String? {
        val parsed = parse(rawNotes)
        if (parsed.rootObject == null && rawNotes.isNullOrBlank() && hotspotIssues.isEmpty()) {
            return null
        }
        if (parsed.rootObject == null && !rawNotes.isNullOrBlank() && hotspotIssues.isEmpty()) {
            return rawNotes
        }

        val rootMap = parsed.rootObject?.toMutableMap() ?: mutableMapOf()
        if (parsed.rootObject == null && !rawNotes.isNullOrBlank()) {
            rootMap["text"] = JsonPrimitive(rawNotes)
            rootMap["plainText"] = JsonPrimitive(rawNotes)
        }

        if (hotspotIssues.isEmpty()) {
            rootMap.remove("hotspotIssues")
        } else {
            rootMap["hotspotIssues"] = JsonArray(hotspotIssues.map(::toJsonObject))
        }

        return if (rootMap.isEmpty()) null else JsonObject(rootMap).toString()
    }

    private fun parseIssue(element: JsonElement): HotspotIssueNote? {
        val issueObject = element as? JsonObject ?: return null
        val id = issueObject["id"]?.jsonPrimitive?.contentOrNull
            ?: issueObject["issueId"]?.jsonPrimitive?.contentOrNull
            ?: return null
        val title = titleKeys.firstNotNullOfOrNull { key ->
            issueObject[key]?.jsonPrimitive?.contentOrNull?.takeIf { it.isNotBlank() }
        } ?: return null
        val note = noteKeys.firstNotNullOfOrNull { key ->
            issueObject[key]?.jsonPrimitive?.contentOrNull
        }.orEmpty()
        val bayTag = bayKeys.firstNotNullOfOrNull { key ->
            issueObject[key]?.jsonPrimitive?.contentOrNull
        }.orEmpty()
        val benchTag = benchKeys.firstNotNullOfOrNull { key ->
            issueObject[key]?.jsonPrimitive?.contentOrNull
        }.orEmpty()
        val photoIds = photoKeys.firstNotNullOfOrNull { key ->
            when (val value = issueObject[key]) {
                is JsonArray -> value.mapNotNull { item ->
                    when (item) {
                        is JsonPrimitive -> item.contentOrNull
                        is JsonObject -> item["id"]?.jsonPrimitive?.contentOrNull
                        else -> null
                    }
                }
                else -> null
            }
        }.orEmpty()

        return HotspotIssueNote(
            id = id,
            title = title,
            bayTag = bayTag,
            benchTag = benchTag,
            note = note,
            photoIds = photoIds,
            rawJson = issueObject
        )
    }

    private fun toJsonObject(issue: HotspotIssueNote): JsonObject {
        val issueMap = issue.rawJson?.toMutableMap() ?: mutableMapOf()
        putString(issueMap, preferredKey(issue.rawJson, listOf("id", "issueId")) ?: "id", issue.id)
        putString(issueMap, preferredKey(issue.rawJson, titleKeys) ?: "title", issue.title)
        putNullableString(issueMap, preferredKey(issue.rawJson, bayKeys) ?: "bayTag", issue.bayTag.ifBlank { null }, bayKeys)
        putNullableString(issueMap, preferredKey(issue.rawJson, benchKeys) ?: "benchTag", issue.benchTag.ifBlank { null }, benchKeys)
        putNullableString(issueMap, preferredKey(issue.rawJson, noteKeys) ?: "note", issue.note.ifBlank { null }, noteKeys)

        photoKeys.forEach(issueMap::remove)
        if (issue.photoIds.isNotEmpty()) {
            issueMap["photoIds"] = JsonArray(issue.photoIds.map(::JsonPrimitive))
        }

        return JsonObject(issueMap)
    }

    private fun preferredKey(objectValue: JsonObject?, candidates: List<String>): String? {
        return candidates.firstOrNull { candidate -> objectValue?.containsKey(candidate) == true }
    }

    private fun putString(target: MutableMap<String, JsonElement>, key: String, value: String) {
        target[key] = JsonPrimitive(value)
    }

    private fun putNullableString(
        target: MutableMap<String, JsonElement>,
        key: String,
        value: String?,
        cleanupKeys: List<String>
    ) {
        cleanupKeys.forEach(target::remove)
        if (value != null) {
            target[key] = JsonPrimitive(value)
        }
    }
}
