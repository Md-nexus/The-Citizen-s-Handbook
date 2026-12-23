package com.example.data

import android.content.Context
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.jsonObject
import java.net.URI
import java.text.SimpleDateFormat
import java.util.Locale

object LegalDataEngine {
    const val SCHEMA_VERSION = "0.1.0"

    val ID_FIELD_MAP = mapOf(
        "source_record" to "source_id",
        "legal_document" to "document_id",
        "legal_provision" to "provision_id",
        "court_case" to "case_id",
        "case_passage" to "passage_id",
        "legal_rule" to "rule_id",
        "review_record" to "review_id",
        "content_release" to "release_id"
    )

    val RECORD_TYPES = ID_FIELD_MAP.keys.toList()

    private val jsonParser = Json { ignoreUnknownKeys = false; prettyPrint = true }

    private var cachedSchemas: Map<String, JsonObject> = emptyMap()
    private var cachedSchemaList: List<SchemaDoc> = emptyList()
    private var cachedValidFixtures: List<CorpusRecordWrapper> = emptyList()
    private var cachedInvalidFixtures: List<InvalidFixtureWrapper> = emptyList()
    private var initialized = false

    fun ensureLoaded(context: Context) {
        if (initialized) return
        val am = context.assets

        val schemaFiles = am.list("legal-data/schema")?.sorted() ?: emptyList()
        val byUri = mutableMapOf<String, JsonObject>()
        val schemaDocs = mutableListOf<SchemaDoc>()
        for (file in schemaFiles) {
            if (!file.endsWith(".json")) continue
            val text = am.open("legal-data/schema/$file").bufferedReader().use { it.readText() }
            val obj = jsonParser.parseToJsonElement(text).jsonObject
            val id = obj["\$id"]?.asStringOrNull() ?: file
            byUri[id] = obj
            byUri[file] = obj
            schemaDocs.add(
                SchemaDoc(
                    fileName = file,
                    id = id,
                    title = obj["title"]?.asStringOrNull() ?: file,
                    description = obj["description"]?.asStringOrNull() ?: "",
                    schema = obj
                )
            )
        }
        cachedSchemas = byUri
        cachedSchemaList = schemaDocs

        val validFiles = am.list("legal-data/examples/valid")?.sorted() ?: emptyList()
        cachedValidFixtures = validFiles.filter { it.endsWith(".json") }.map { file ->
            val text = am.open("legal-data/examples/valid/$file").bufferedReader().use { it.readText() }
            val obj = jsonParser.parseToJsonElement(text).jsonObject
            val recordType = obj["record_type"]?.asStringOrNull() ?: "source_record"
            val pk = ID_FIELD_MAP[recordType] ?: "id"
            val id = obj[pk]?.asStringOrNull() ?: file
            CorpusRecordWrapper(
                id = id,
                fileName = file,
                recordType = recordType,
                data = obj,
                isFixture = true
            )
        }

        val invalidFiles = am.list("legal-data/examples/invalid")?.sorted() ?: emptyList()
        cachedInvalidFixtures = invalidFiles.filter { it.endsWith(".json") }.map { file ->
            val text = am.open("legal-data/examples/invalid/$file").bufferedReader().use { it.readText() }
            val raw = jsonParser.parseToJsonElement(text).jsonObject
            InvalidFixtureWrapper(
                fileName = file,
                expectFailureReason = raw["expect_failure_reason"]?.asStringOrNull()
                    ?: "Expected schema rejection",
                record = (raw["record"] as? JsonObject) ?: JsonObject(emptyMap())
            )
        }
        initialized = true
    }

    fun getSchemas(): List<SchemaDoc> = cachedSchemaList
    fun getValidFixtures(): List<CorpusRecordWrapper> = cachedValidFixtures
    fun getInvalidFixtures(): List<InvalidFixtureWrapper> = cachedInvalidFixtures

    fun prettyPrint(element: JsonElement): String = jsonParser.encodeToString(JsonElement.serializer(), element)

    fun parseObject(text: String): JsonObject = jsonParser.parseToJsonElement(text).jsonObject

    fun validateRecord(
        record: JsonObject,
        enforceExamplePolicy: Boolean = false
    ): ValidationResult {
        val issues = mutableListOf<ValidationIssue>()
        val rawType = record["record_type"]?.asStringOrNull()
        if (rawType == null || rawType !in RECORD_TYPES) {
            return ValidationResult(
                valid = false,
                recordType = rawType ?: "unknown",
                issues = listOf(
                    ValidationIssue(
                        path = "/record_type",
                        message = "Unknown or missing record_type \"${rawType.orEmpty()}\". Expected one of: ${RECORD_TYPES.joinToString(", ")}",
                        source = "schema"
                    )
                )
            )
        }

        val targetFile = "${rawType.replace('_', '-')}.schema.json"
        val schema = cachedSchemas[targetFile]
            ?: return ValidationResult(
                valid = false,
                recordType = rawType,
                issues = listOf(
                    ValidationIssue("/", "Could not locate schema $targetFile", "schema")
                )
            )

        validateAgainstSchema(record, schema, schema, "/", issues)

        if (enforceExamplePolicy && record["example_only"]?.asBooleanOrNull() == true) {
            checkExampleIds("", record, issues)
        }

        val from = record["effective_from"]?.asStringOrNull()
        val to = record["effective_to"]?.asStringOrNull()
        if (from != null && to != null && to < from) {
            issues.add(
                ValidationIssue(
                    path = "/effective_to",
                    message = "effective_to ($to) is before effective_from ($from)",
                    source = "date_order"
                )
            )
        }

        return ValidationResult(
            valid = issues.isEmpty(),
            recordType = rawType,
            issues = issues
        )
    }

    private fun resolveRef(ref: String, currentRoot: JsonObject): Pair<JsonObject, JsonObject>? {
        val parts = ref.split('#', limit = 2)
        val fileOrUri = parts[0]
        val pointer = if (parts.size > 1) parts[1] else ""
        val targetRoot = if (fileOrUri.isEmpty()) currentRoot else cachedSchemas[fileOrUri] ?: return null
        if (pointer.isEmpty() || pointer == "/") return targetRoot to targetRoot
        var node: JsonElement = targetRoot
        for (segment in pointer.removePrefix("/").split("/")) {
            val obj = node as? JsonObject ?: return null
            node = obj[segment] ?: return null
        }
        val resolvedObj = node as? JsonObject ?: return null
        return resolvedObj to targetRoot
    }

    private fun validateAgainstSchema(
        instance: JsonElement,
        schema: JsonObject,
        rootSchema: JsonObject,
        path: String,
        issues: MutableList<ValidationIssue>
    ) {
        // $ref
        schema["\$ref"]?.asStringOrNull()?.let { ref ->
            val resolved = resolveRef(ref, rootSchema)
            if (resolved != null) {
                validateAgainstSchema(instance, resolved.first, resolved.second, path, issues)
            } else {
                issues.add(ValidationIssue(path, "Unresolved schema ref: $ref", "schema"))
            }
        }

        // allOf
        (schema["allOf"] as? JsonArray)?.forEach { sub ->
            if (sub is JsonObject) {
                validateAgainstSchema(instance, sub, rootSchema, path, issues)
            }
        }

        // if / then / else
        (schema["if"] as? JsonObject)?.let { ifSchema ->
            val probeIssues = mutableListOf<ValidationIssue>()
            validateAgainstSchema(instance, ifSchema, rootSchema, path, probeIssues)
            if (probeIssues.isEmpty()) {
                (schema["then"] as? JsonObject)?.let { thenSchema ->
                    validateAgainstSchema(instance, thenSchema, rootSchema, path, issues)
                }
            } else {
                (schema["else"] as? JsonObject)?.let { elseSchema ->
                    validateAgainstSchema(instance, elseSchema, rootSchema, path, issues)
                }
            }
        }

        // not
        (schema["not"] as? JsonObject)?.let { notSchema ->
            val probeIssues = mutableListOf<ValidationIssue>()
            validateAgainstSchema(instance, notSchema, rootSchema, path, probeIssues)
            if (probeIssues.isEmpty()) {
                issues.add(ValidationIssue(path, "Value must NOT match negated schema constraint", "schema"))
            }
        }

        // const
        schema["const"]?.let { constVal ->
            if (instance != constVal) {
                issues.add(ValidationIssue(path, "Must equal constant value $constVal", "schema"))
            }
        }

        // enum
        (schema["enum"] as? JsonArray)?.let { enumArr ->
            if (instance !in enumArr) {
                issues.add(ValidationIssue(path, "Must be one of ${enumArr.joinToString(", ")}", "schema"))
            }
        }

        // type
        schema["type"]?.let { typeEl ->
            val allowedTypes = when (typeEl) {
                is JsonPrimitive -> listOfNotNull(typeEl.contentOrNull)
                is JsonArray -> typeEl.mapNotNull { it.asStringOrNull() }
                else -> emptyList()
            }
            if (allowedTypes.isNotEmpty() && !matchesAnyType(instance, allowedTypes)) {
                issues.add(
                    ValidationIssue(path, "Expected type ${allowedTypes.joinToString(" | ")}", "schema")
                )
                return
            }
        }

        // string constraints
        if (instance is JsonPrimitive && instance.isString) {
            val str = instance.content
            schema["minLength"]?.asDoubleOrNull()?.toInt()?.let { min ->
                if (str.length < min) {
                    issues.add(ValidationIssue(path, "String length must be >= $min", "schema"))
                }
            }
            schema["maxLength"]?.asDoubleOrNull()?.toInt()?.let { max ->
                if (str.length > max) {
                    issues.add(ValidationIssue(path, "String length must be <= $max", "schema"))
                }
            }
            schema["pattern"]?.asStringOrNull()?.let { pat ->
                val regex = runCatching { Regex(pat) }.getOrNull()
                if (regex != null && !regex.containsMatchIn(str)) {
                    issues.add(ValidationIssue(path, "Does not match pattern \"$pat\"", "schema"))
                }
            }
            schema["format"]?.asStringOrNull()?.let { fmt ->
                if (!matchesFormat(str, fmt)) {
                    issues.add(ValidationIssue(path, "Invalid format \"$fmt\" for value \"$str\"", "schema"))
                }
            }
        }

        // number constraints
        if (instance is JsonPrimitive && !instance.isString && instance !is JsonNull && instance.booleanOrNull == null) {
            val num = instance.doubleOrNull
            schema["minimum"]?.asDoubleOrNull()?.let { min ->
                if (num != null && num < min) {
                    issues.add(ValidationIssue(path, "Must be >= $min", "schema"))
                }
            }
        }

        // array constraints
        if (instance is JsonArray) {
            schema["minItems"]?.asDoubleOrNull()?.toInt()?.let { minItems ->
                if (instance.size < minItems) {
                    issues.add(ValidationIssue(path, "Must have at least $minItems item(s)", "schema"))
                }
            }
            if (schema["uniqueItems"]?.asBooleanOrNull() == true) {
                if (instance.toSet().size != instance.size) {
                    issues.add(ValidationIssue(path, "Array items must be unique", "schema"))
                }
            }
            (schema["items"] as? JsonObject)?.let { itemSchema ->
                instance.forEachIndexed { idx, item ->
                    validateAgainstSchema(item, itemSchema, rootSchema, "$path/$idx", issues)
                }
            }
        }

        // object constraints
        if (instance is JsonObject) {
            (schema["required"] as? JsonArray)?.forEach { reqEl ->
                val key = reqEl.asStringOrNull() ?: return@forEach
                if (!instance.containsKey(key)) {
                    issues.add(ValidationIssue(path, "Missing required property \"$key\"", "schema"))
                }
            }
            val props = schema["properties"] as? JsonObject
            props?.forEach { (key, propSchemaEl) ->
                if (instance.containsKey(key) && propSchemaEl is JsonObject) {
                    val childPath = if (path == "/") "/$key" else "$path/$key"
                    validateAgainstSchema(instance[key]!!, propSchemaEl, rootSchema, childPath, issues)
                }
            }
            if (schema["additionalProperties"]?.asBooleanOrNull() == false) {
                val allowed = props?.keys ?: emptySet()
                instance.keys.forEach { key ->
                    if (key !in allowed) {
                        issues.add(
                            ValidationIssue(path, "Unexpected additional property \"$key\"", "schema")
                        )
                    }
                }
            }
        }
    }

    private fun matchesAnyType(el: JsonElement, allowed: List<String>): Boolean {
        return allowed.any { t ->
            when (t) {
                "null" -> el is JsonNull
                "object" -> el is JsonObject
                "array" -> el is JsonArray
                "string" -> el is JsonPrimitive && el.isString
                "boolean" -> el is JsonPrimitive && !el.isString && el.booleanOrNull != null
                "number" -> el is JsonPrimitive && !el.isString && el.booleanOrNull == null && el.doubleOrNull != null
                "integer" -> {
                    if (el is JsonPrimitive && !el.isString && el.booleanOrNull == null) {
                        val d = el.doubleOrNull
                        d != null && d % 1.0 == 0.0
                    } else false
                }
                else -> true
            }
        }
    }

    private fun matchesFormat(value: String, format: String): Boolean {
        return when (format) {
            "uri" -> runCatching {
                val u = URI(value)
                !u.scheme.isNullOrBlank()
            }.getOrDefault(false)
            "date" -> Regex("""^\d{4}-\d{2}-\d{2}$""").matches(value) && runCatching {
                val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }
                sdf.parse(value) != null
            }.getOrDefault(false)
            "date-time" -> Regex("""^\d{4}-\d{2}-\d{2}T\d{2}:\d{2}:\d{2}(\.\d+)?(Z|[+-]\d{2}:\d{2})$""").matches(value)
            else -> true
        }
    }

    private fun checkExampleIds(key: String, el: JsonElement, issues: MutableList<ValidationIssue>) {
        when (el) {
            is JsonPrimitive -> {
                if (el.isString && (key.endsWith("_id") || key == "source_ids")) {
                    if (!el.content.startsWith("example-")) {
                        issues.add(
                            ValidationIssue(
                                path = "/$key",
                                message = "Example fixture \"$key\" value \"${el.content}\" must start with \"example-\"",
                                source = "example_policy"
                            )
                        )
                    }
                }
            }
            is JsonArray -> el.forEach { checkExampleIds(key, it, issues) }
            is JsonObject -> el.forEach { (k, v) -> checkExampleIds(k, v, issues) }
        }
    }

    fun checkCorpusCrossReferences(
        allRecords: List<CorpusRecordWrapper>
    ): Pair<List<CrossReferenceEdge>, List<ValidationIssue>> {
        val byType = RECORD_TYPES.associateWith { mutableMapOf<String, JsonObject>() }
        for (wrapper in allRecords) {
            byType[wrapper.recordType]?.set(wrapper.id, wrapper.data)
        }

        val edges = mutableListOf<CrossReferenceEdge>()
        val problems = mutableListOf<ValidationIssue>()

        fun has(type: String, id: String) = byType[type]?.containsKey(id) == true
        fun hasAny(id: String) = RECORD_TYPES.any { has(it, id) }
        fun strs(el: JsonElement?): List<String> =
            (el as? JsonArray)?.mapNotNull { it.asStringOrNull() } ?: emptyList()

        fun need(fromType: String, fromId: String, field: String, toId: String, expected: List<String>) {
            val resolved = expected.any { has(it, toId) }
            edges.add(CrossReferenceEdge(fromType, fromId, field, toId, expected, resolved))
            if (!resolved) {
                problems.add(
                    ValidationIssue(
                        path = "$fromType:$fromId.$field",
                        message = "\"$toId\" does not match any ${expected.joinToString(" or ")}",
                        source = "cross_reference"
                    )
                )
            }
        }

        byType["legal_document"]?.forEach { (id, data) ->
            strs(data["source_ids"]).forEach { need("legal_document", id, "source_ids", it, listOf("source_record")) }
            (data["amendments"] as? JsonArray)?.forEach { a ->
                (a as? JsonObject)?.get("amending_document_id")?.asStringOrNull()?.let { amId ->
                    need("legal_document", id, "amendments.amending_document_id", amId, listOf("legal_document"))
                }
            }
        }

        byType["legal_provision"]?.forEach { (id, data) ->
            data["document_id"]?.asStringOrNull()?.let {
                need("legal_provision", id, "document_id", it, listOf("legal_document"))
            }
            strs(data["source_ids"]).forEach { need("legal_provision", id, "source_ids", it, listOf("source_record")) }
            data["parent_provision_id"]?.asStringOrNull()?.let { pid ->
                need("legal_provision", id, "parent_provision_id", pid, listOf("legal_provision"))
                val parent = byType["legal_provision"]?.get(pid)
                if (parent != null && parent["document_id"] != data["document_id"]) {
                    problems.add(
                        ValidationIssue(
                            "legal_provision:$id.parent_provision_id",
                            "Parent \"$pid\" belongs to a different document",
                            "cross_reference"
                        )
                    )
                }
            }
        }

        byType["court_case"]?.forEach { (id, data) ->
            strs(data["source_ids"]).forEach { need("court_case", id, "source_ids", it, listOf("source_record")) }
            strs(data["summary_passage_ids"]).forEach { p ->
                need("court_case", id, "summary_passage_ids", p, listOf("case_passage"))
                val passage = byType["case_passage"]?.get(p)
                if (passage != null && passage["case_id"]?.asStringOrNull() != id) {
                    problems.add(
                        ValidationIssue(
                            "court_case:$id.summary_passage_ids",
                            "Summary passage \"$p\" belongs to a different case",
                            "cross_reference"
                        )
                    )
                }
            }
            (data["legal_principles"] as? JsonArray)?.forEach { lp ->
                strs((lp as? JsonObject)?.get("passage_ids")).forEach {
                    need("court_case", id, "legal_principles.passage_ids", it, listOf("case_passage"))
                }
            }
            (data["statutes_considered"] as? JsonArray)?.forEach { sc ->
                val m = sc as? JsonObject ?: return@forEach
                m["document_id"]?.asStringOrNull()?.let {
                    need("court_case", id, "statutes_considered.document_id", it, listOf("legal_document"))
                }
                strs(m["provision_ids"]).forEach {
                    need("court_case", id, "statutes_considered.provision_ids", it, listOf("legal_provision"))
                }
            }
            (data["subsequent_history"] as? JsonArray)?.forEach { h ->
                (h as? JsonObject)?.get("related_case_id")?.asStringOrNull()?.let {
                    need("court_case", id, "subsequent_history.related_case_id", it, listOf("court_case"))
                }
            }
        }

        byType["case_passage"]?.forEach { (id, data) ->
            data["case_id"]?.asStringOrNull()?.let { need("case_passage", id, "case_id", it, listOf("court_case")) }
            strs(data["source_ids"]).forEach { need("case_passage", id, "source_ids", it, listOf("source_record")) }
        }

        byType["legal_rule"]?.forEach { (id, data) ->
            listOf("supporting_source_ids", "contrary_source_ids").forEach { field ->
                strs(data[field]).forEach {
                    need("legal_rule", id, field, it, listOf("legal_provision", "case_passage"))
                }
            }
        }

        byType["review_record"]?.forEach { (id, data) ->
            val st = data["subject_type"]?.asStringOrNull()
            val sid = data["subject_id"]?.asStringOrNull()
            if (st != null && sid != null && st in RECORD_TYPES) {
                need("review_record", id, "subject_id", sid, listOf(st))
            }
            data["supersedes_review_id"]?.asStringOrNull()?.let {
                need("review_record", id, "supersedes_review_id", it, listOf("review_record"))
            }
        }

        byType["content_release"]?.forEach { (id, data) ->
            (data["source_manifest"] as? JsonArray)?.forEach { m ->
                (m as? JsonObject)?.get("source_id")?.asStringOrNull()?.let {
                    need("content_release", id, "source_manifest.source_id", it, listOf("source_record"))
                }
            }
            (data["items"] as? JsonArray)?.forEach { it ->
                val m = it as? JsonObject ?: return@forEach
                val rt = m["record_type"]?.asStringOrNull()
                val rid = m["record_id"]?.asStringOrNull()
                if (rt != null && rid != null && rt in RECORD_TYPES) {
                    need("content_release", id, "items.record_id", rid, listOf(rt))
                }
                strs(m["review_ids"]).forEach { r ->
                    need("content_release", id, "items.review_ids", r, listOf("review_record"))
                }
            }
            strs(data["reviewer_approvals"]).forEach {
                need("content_release", id, "reviewer_approvals", it, listOf("review_record"))
            }
            strs(data["superseded_record_ids"]).forEach { sup ->
                if (!hasAny(sup)) {
                    problems.add(
                        ValidationIssue(
                            "content_release:$id.superseded_record_ids",
                            "\"$sup\" matches no record in the corpus",
                            "cross_reference"
                        )
                    )
                }
            }
        }

        return edges to problems
    }
}

fun JsonElement.asStringOrNull(): String? = (this as? JsonPrimitive)?.takeIf { it.isString }?.content
fun JsonElement.asBooleanOrNull(): Boolean? = (this as? JsonPrimitive)?.takeIf { !it.isString }?.booleanOrNull
fun JsonElement.asDoubleOrNull(): Double? = (this as? JsonPrimitive)?.takeIf { !it.isString }?.doubleOrNull
fun JsonElement.asStringList(): List<String> = (this as? JsonArray)?.mapNotNull { it.asStringOrNull() } ?: emptyList()
