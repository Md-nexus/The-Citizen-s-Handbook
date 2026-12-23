package com.example.ui

import android.app.Application
import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AccessibilityPrefs
import com.example.data.AskPipelineResult
import com.example.data.ComplaintDraft
import com.example.data.CorpusPackMeta
import com.example.data.CorpusRecordWrapper
import com.example.data.CryptoUtils
import com.example.data.ExportLogEntry
import com.example.data.ExternalHashResult
import com.example.data.HandbookSeed
import com.example.data.HandbookStore
import com.example.data.IncidentReport
import com.example.data.InvalidFixtureWrapper
import com.example.data.LegalDataEngine
import com.example.data.NavSection
import com.example.data.NigerianCorpus
import com.example.data.QuickRightsCard
import com.example.data.RecordingMetadata
import com.example.data.RightsEngine
import com.example.data.SchemaDoc
import com.example.data.VideoCatalogItem
import com.example.data.asStringOrNull
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

data class HandbookUiState(
    val section: NavSection = NavSection.HOME,
    val pendingQuery: String? = null,
    val pendingTemplateId: String? = null,
    val askResult: AskPipelineResult? = null,
    val quickCards: List<QuickRightsCard> = HandbookSeed.INITIAL_QUICK_CARDS,
    val userRecords: List<CorpusRecordWrapper> = emptyList(),
    val recordings: List<RecordingMetadata> = emptyList(),
    val incidents: List<IncidentReport> = emptyList(),
    val drafts: List<ComplaintDraft> = emptyList(),
    val videos: List<VideoCatalogItem> = HandbookSeed.INITIAL_VIDEO_CATALOG,
    val prefs: AccessibilityPrefs = AccessibilityPrefs(),
    val corpusMeta: CorpusPackMeta = CorpusPackMeta(),
    val validFixtures: List<CorpusRecordWrapper> = emptyList(),
    val invalidFixtures: List<InvalidFixtureWrapper> = emptyList(),
    val schemas: List<SchemaDoc> = emptyList(),
    val externalHashResult: ExternalHashResult? = null,
    val packMessage: String? = null
) {
    val nigerianRecords: List<CorpusRecordWrapper> get() = NigerianCorpus.RECORDS
    val allCorpusRecords: List<CorpusRecordWrapper> get() = nigerianRecords + validFixtures + userRecords
    val statuteCount: Int get() = nigerianRecords.count { it.recordType == "legal_document" }
    val provisionCount: Int get() = nigerianRecords.count { it.recordType == "legal_provision" }
}

class HandbookViewModel(application: Application) : AndroidViewModel(application) {
    val store = HandbookStore(application.applicationContext)
    private val prettyJson = Json { prettyPrint = true; encodeDefaults = true }

    private val _uiState = MutableStateFlow(HandbookUiState())
    val uiState: StateFlow<HandbookUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch(Dispatchers.IO) {
            LegalDataEngine.ensureLoaded(application.applicationContext)
            val cards = store.loadQuickCards()
            val userRecs = store.loadUserRecords()
            val recs = store.loadRecordings()
            val incs = store.loadIncidents()
            val drfs = store.loadDrafts()
            val vids = store.loadVideos()
            val prefs = store.loadPrefs()
            val meta = store.loadCorpusMeta()
            _uiState.update {
                it.copy(
                    quickCards = cards,
                    userRecords = userRecs,
                    recordings = recs,
                    incidents = incs,
                    drafts = drfs,
                    videos = vids,
                    prefs = prefs,
                    corpusMeta = meta,
                    validFixtures = LegalDataEngine.getValidFixtures(),
                    invalidFixtures = LegalDataEngine.getInvalidFixtures(),
                    schemas = LegalDataEngine.getSchemas()
                )
            }
        }
    }

    fun navigate(target: NavSection, query: String? = null, templateId: String? = null) {
        _uiState.update { state ->
            val updatedResult = if (target == NavSection.ASK && !query.isNullOrBlank()) {
                RightsEngine.runPipeline(query, state.allCorpusRecords, state.corpusMeta.version)
            } else state.askResult
            state.copy(
                section = target,
                pendingQuery = query,
                pendingTemplateId = templateId,
                askResult = updatedResult
            )
        }
    }

    fun runAskQuery(query: String) {
        if (query.isBlank()) return
        _uiState.update { state ->
            state.copy(
                pendingQuery = query,
                askResult = RightsEngine.runPipeline(query, state.allCorpusRecords, state.corpusMeta.version)
            )
        }
    }

    fun addUserRecord(record: CorpusRecordWrapper) {
        _uiState.update { state ->
            val next = listOf(record) + state.userRecords.filterNot { it.id == record.id }
            viewModelScope.launch(Dispatchers.IO) { store.saveUserRecords(next) }
            state.copy(userRecords = next)
        }
    }

    fun removeUserRecord(id: String) {
        _uiState.update { state ->
            val next = state.userRecords.filterNot { it.id == id }
            viewModelScope.launch(Dispatchers.IO) { store.saveUserRecords(next) }
            state.copy(userRecords = next)
        }
    }

    fun toggleCardSaved(id: String) {
        _uiState.update { state ->
            val next = state.quickCards.map { if (it.id == id) it.copy(saved = !it.saved) else it }
            viewModelScope.launch(Dispatchers.IO) { store.saveQuickCards(next) }
            state.copy(quickCards = next)
        }
    }

    fun addQuickCard(topic: String, position: String, source: String, jurisdiction: String) {
        val card = QuickRightsCard(
            id = "card-user-${System.currentTimeMillis()}",
            topic = topic.trim(),
            shortPosition = position.trim(),
            sourceLabel = source.trim().ifEmpty { "User note — unverified source" },
            jurisdiction = jurisdiction.trim().ifEmpty { "NG" },
            lastVerified = "Unverified (personal card)",
            qualification = "Personal study card saved locally on this device.",
            saved = true,
            isUserCreated = true,
            reviewStatus = "unprocessed"
        )
        _uiState.update { state ->
            val next = listOf(card) + state.quickCards
            viewModelScope.launch(Dispatchers.IO) { store.saveQuickCards(next) }
            state.copy(quickCards = next)
        }
    }

    fun deleteQuickCard(id: String) {
        _uiState.update { state ->
            val next = state.quickCards.filterNot { it.id == id }
            viewModelScope.launch(Dispatchers.IO) { store.saveQuickCards(next) }
            state.copy(quickCards = next)
        }
    }

    fun addVideoSuggestion(title: String, creator: String, url: String, agencyTag: String, description: String) {
        val item = VideoCatalogItem(
            id = "vid-sub-${System.currentTimeMillis()}",
            title = title.trim(),
            description = description.trim(),
            creator = creator.trim().ifEmpty { "Community contributor" },
            sourceUrl = url.trim(),
            agencyTag = agencyTag.trim().ifEmpty { "Multi-agency" },
            topicTags = listOf("community"),
            jurisdiction = "NG",
            verificationStatus = "community_submitted",
            whatWasChecked = "Saved locally as unreviewed submission. Not moderated or rights-cleared.",
            licenceStatus = "unknown",
            contentType = "educational",
            isUserSubmitted = true,
            addedAt = isoDateToday()
        )
        _uiState.update { state ->
            val next = listOf(item) + state.videos
            viewModelScope.launch(Dispatchers.IO) { store.saveVideos(next) }
            state.copy(videos = next)
        }
    }

    fun addIncident(title: String, agency: String, location: String, narrative: String, linkedRecordingId: String?) {
        val now = isoTimestamp()
        val report = IncidentReport(
            id = "inc-${System.currentTimeMillis()}",
            title = title.trim(),
            occurredAt = now,
            agencyLabel = agency.trim().ifEmpty { "Unspecified" },
            locationText = location.trim(),
            narrative = narrative.trim(),
            linkedRecordingIds = if (!linkedRecordingId.isNullOrBlank()) listOf(linkedRecordingId) else emptyList(),
            updatedAt = now
        )
        _uiState.update { state ->
            val next = listOf(report) + state.incidents
            viewModelScope.launch(Dispatchers.IO) { store.saveIncidents(next) }
            state.copy(incidents = next)
        }
    }

    fun deleteIncident(id: String) {
        _uiState.update { state ->
            val next = state.incidents.filterNot { it.id == id }
            viewModelScope.launch(Dispatchers.IO) { store.saveIncidents(next) }
            state.copy(incidents = next)
        }
    }

    fun addRecording(meta: RecordingMetadata) {
        _uiState.update { state ->
            val next = listOf(meta) + state.recordings
            viewModelScope.launch(Dispatchers.IO) { store.saveRecordings(next) }
            state.copy(recordings = next)
        }
    }

    fun deleteRecording(id: String) {
        _uiState.update { state ->
            val target = state.recordings.find { it.id == id }
            target?.localFilePath?.let { path -> runCatching { File(path).delete() } }
            val next = state.recordings.filterNot { it.id == id }
            viewModelScope.launch(Dispatchers.IO) { store.saveRecordings(next) }
            state.copy(recordings = next)
        }
    }

    suspend fun reverifyRecording(rec: RecordingMetadata): Pair<Boolean, String> = withContext(Dispatchers.IO) {
        val path = rec.localFilePath ?: return@withContext false to "Original recording file unavailable on disk."
        val file = File(path)
        if (!file.exists()) return@withContext false to "Original recording file not found on device."
        val recomputed = CryptoUtils.sha256Hex(file)
        val ok = recomputed == rec.sha256
        val log = ExportLogEntry(
            id = "log-${System.currentTimeMillis()}",
            timestamp = isoTimestamp(),
            action = "hash_reverified",
            detail = if (ok) "Re-verified SHA-256 matches original capture hash." else "MISMATCH detected against original capture hash."
        )
        _uiState.update { state ->
            val next = state.recordings.map { if (it.id == rec.id) it.copy(exportLog = it.exportLog + log) else it }
            viewModelScope.launch(Dispatchers.IO) { store.saveRecordings(next) }
            state.copy(recordings = next)
        }
        ok to if (ok) "Integrity check passed: SHA-256 matches original capture." else "WARNING: File hash does not match original capture hash."
    }

    fun exportEvidenceManifest(rec: RecordingMetadata) {
        viewModelScope.launch(Dispatchers.IO) {
            val linkedIncident = _uiState.value.incidents.find { rec.id in it.linkedRecordingIds }
            val payload = buildJsonObject {
                put("package_type", "citizens_handbook_evidence_manifest")
                put("package_version", "0.1.0")
                put("generated_at", isoTimestamp())
                put("notice", "A SHA-256 hash demonstrates file integrity relative to the time it was calculated. It does NOT prove truth, completeness, unaltered state before capture, or automatic court admissibility (D-051).")
                put("recording", buildJsonObject {
                    put("id", rec.id)
                    put("title", rec.title)
                    put("kind", rec.kind)
                    put("mime_type", rec.mimeType)
                    put("file_size_bytes", rec.fileSizeBytes)
                    put("duration_sec", rec.durationSec)
                    put("created_at", rec.createdAt)
                    put("sha256", rec.sha256)
                    if (rec.locationEnabled && rec.latitude != null && rec.longitude != null) {
                        put("optional_location", buildJsonObject {
                            put("latitude", rec.latitude)
                            put("longitude", rec.longitude)
                            rec.accuracyMeters?.let { put("accuracy_meters", it.toDouble()) }
                        })
                    }
                })
                if (linkedIncident != null) {
                    put("incident_statement_separate", buildJsonObject {
                        put("id", linkedIncident.id)
                        put("title", linkedIncident.title)
                        put("agency", linkedIncident.agencyLabel)
                        put("location", linkedIncident.locationText)
                        put("narrative", linkedIncident.narrative)
                        put("occurred_at", linkedIncident.occurredAt)
                    })
                }
                put("export_transfer_log_count", rec.exportLog.size)
                put("privacy_note", "Private Ask-the-Law queries and unlinked location history are NOT attached.")
            }
            val baseJson = prettyJson.encodeToString(JsonObject.serializer(), payload)
            val hash = CryptoUtils.sha256Hex(baseJson)
            val fullObj = JsonObject(payload + ("manifest_sha256" to JsonPrimitive(hash)))
            val fullJson = prettyJson.encodeToString(JsonObject.serializer(), fullObj)
            withContext(Dispatchers.Main) {
                store.shareTextFile("${rec.id}-evidence-manifest.json", "application/json", fullJson, "Export evidence manifest")
            }
            val log = ExportLogEntry(
                id = "log-${System.currentTimeMillis()}",
                timestamp = isoTimestamp(),
                action = "manifest_exported",
                detail = "Exported JSON evidence manifest (${hash.take(10)}…)."
            )
            _uiState.update { state ->
                val next = state.recordings.map { if (it.id == rec.id) it.copy(exportLog = it.exportLog + log) else it }
                store.saveRecordings(next)
                state.copy(recordings = next)
            }
        }
    }

    fun shareRecordingCopy(rec: RecordingMetadata) {
        val path = rec.localFilePath ?: return
        val file = File(path)
        if (!file.exists()) return
        store.shareFile(file, rec.mimeType, "Share unmodified recording copy")
        val log = ExportLogEntry(
            id = "log-${System.currentTimeMillis()}",
            timestamp = isoTimestamp(),
            action = "media_shared",
            detail = "Shared unmodified copy via Android share sheet."
        )
        _uiState.update { state ->
            val next = state.recordings.map { if (it.id == rec.id) it.copy(exportLog = it.exportLog + log) else it }
            viewModelScope.launch(Dispatchers.IO) { store.saveRecordings(next) }
            state.copy(recordings = next)
        }
    }

    fun hashExternalUri(context: Context, uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            val name = context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (cursor.moveToFirst() && idx >= 0) cursor.getString(idx) else null
            } ?: "selected-file"
            val result = runCatching {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    CryptoUtils.sha256Hex(stream)
                }
            }.getOrNull()
            if (result != null) {
                _uiState.update {
                    it.copy(externalHashResult = ExternalHashResult(name, result.first, result.second))
                }
            }
        }
    }

    fun addDraft(orgId: String, subject: String, date: String, location: String, summary: String, hashes: List<String>) {
        val draft = ComplaintDraft(
            id = "draft-${System.currentTimeMillis()}",
            organisationId = orgId,
            subject = subject.trim(),
            incidentDate = date.trim(),
            location = location.trim(),
            summary = summary.trim(),
            evidenceHashes = hashes,
            updatedAt = isoTimestamp()
        )
        _uiState.update { state ->
            val next = listOf(draft) + state.drafts
            viewModelScope.launch(Dispatchers.IO) { store.saveDrafts(next) }
            state.copy(drafts = next)
        }
    }

    fun deleteDraft(id: String) {
        _uiState.update { state ->
            val next = state.drafts.filterNot { it.id == id }
            viewModelScope.launch(Dispatchers.IO) { store.saveDrafts(next) }
            state.copy(drafts = next)
        }
    }

    fun exportDraftTxt(draft: ComplaintDraft) {
        val org = HandbookSeed.HELP_ORGANISATIONS.find { it.id == draft.organisationId }
        val lines = buildList {
            add("LOCAL COMPLAINT DRAFT — NOT SUBMITTED ONLINE")
            add("Target Organisation: ${org?.name ?: draft.organisationId}")
            add("Subject: ${draft.subject}")
            add("Incident Date: ${draft.incidentDate.ifEmpty { "Not specified" }}")
            add("Location: ${draft.location.ifEmpty { "Not specified" }}")
            add("")
            add("Factual Summary:")
            add(draft.summary)
            add("")
            add("Referenced Evidence SHA-256 Hashes:")
            if (draft.evidenceHashes.isEmpty()) add("None attached") else addAll(draft.evidenceHashes)
            add("")
            add("Notice: Prepared locally using The Citizen’s Handbook (development build).")
            add("This draft has NOT been transmitted to any agency or institution.")
        }
        store.shareTextFile(
            fileName = "${draft.id}-complaint-draft.txt",
            mimeType = "text/plain",
            content = lines.joinToString("\n"),
            chooserTitle = "Export complaint draft"
        )
    }

    fun updatePrefs(transform: (AccessibilityPrefs) -> AccessibilityPrefs) {
        _uiState.update { state ->
            val next = transform(state.prefs)
            viewModelScope.launch(Dispatchers.IO) { store.savePrefs(next) }
            state.copy(prefs = next)
        }
    }

    fun exportCorpusPack() {
        viewModelScope.launch(Dispatchers.IO) {
            val state = _uiState.value
            val body = buildJsonObject {
                put("version", state.corpusMeta.version)
                put("channel", state.corpusMeta.channel)
                put("contains_unverified_content", true)
                put("exported_at", isoTimestamp())
                put("local_records_count", state.userRecords.size)
                put("local_record_ids", JsonArray(state.userRecords.map { JsonPrimitive(it.id) }))
            }
            val bodyJson = prettyJson.encodeToString(JsonObject.serializer(), body)
            val hash = CryptoUtils.sha256Hex(bodyJson)
            val fullObj = JsonObject(body + ("manifest_sha256" to JsonPrimitive(hash)))
            val fullJson = prettyJson.encodeToString(JsonObject.serializer(), fullObj)
            val nextMeta = state.corpusMeta.copy(manifestSha256 = hash)
            store.saveCorpusMeta(nextMeta)
            _uiState.update {
                it.copy(
                    corpusMeta = nextMeta,
                    packMessage = "Exported local pack manifest (SHA-256: ${hash.take(14)}…)."
                )
            }
            withContext(Dispatchers.Main) {
                store.shareTextFile(
                    fileName = "citizens-handbook-pack-${state.corpusMeta.version}.json",
                    mimeType = "application/json",
                    content = fullJson,
                    chooserTitle = "Export pack manifest"
                )
            }
        }
    }

    fun verifyImportedPackUri(context: Context, uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            val text = runCatching {
                context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
            }.getOrNull()
            if (text == null) {
                _uiState.update { it.copy(packMessage = "REJECTED: could not read selected file.") }
                return@launch
            }
            val msg = runCatching {
                val parsed = LegalDataEngine.parseObject(text)
                val claimed = parsed["manifest_sha256"]?.asStringOrNull()
                val withoutHash = JsonObject(parsed.filterKeys { it != "manifest_sha256" })
                val computed = CryptoUtils.sha256Hex(prettyJson.encodeToString(JsonObject.serializer(), withoutHash))
                when {
                    claimed != null && claimed == computed -> "Manifest verified cleanly (${computed.take(14)}…)."
                    claimed != null -> "REJECTED: manifest SHA-256 does not match payload contents."
                    else -> "No manifest_sha256 found. Computed file content hash: ${computed.take(14)}…"
                }
            }.getOrElse { "REJECTED: file is not valid JSON." }
            _uiState.update { it.copy(packMessage = msg) }
        }
    }

    companion object {
        fun isoTimestamp(): String {
            val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US)
            sdf.timeZone = TimeZone.getTimeZone("UTC")
            return sdf.format(Date())
        }

        fun isoDateToday(): String {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            sdf.timeZone = TimeZone.getTimeZone("UTC")
            return sdf.format(Date())
        }
    }
}
