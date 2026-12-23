package com.example.data

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File

private val Context.handbookDataStore by preferencesDataStore(name = "citizens_handbook_local")

class HandbookStore(private val context: Context) {
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    private val KEY_CARDS = stringPreferencesKey("quick_cards_v1")
    private val KEY_USER_RECORDS = stringPreferencesKey("user_records_v1")
    private val KEY_RECORDINGS = stringPreferencesKey("recordings_v1")
    private val KEY_INCIDENTS = stringPreferencesKey("incidents_v1")
    private val KEY_DRAFTS = stringPreferencesKey("drafts_v1")
    private val KEY_VIDEOS = stringPreferencesKey("videos_v1")
    private val KEY_PREFS = stringPreferencesKey("prefs_v1")
    private val KEY_CORPUS_META = stringPreferencesKey("corpus_meta_v1")

    suspend fun loadQuickCards(): List<QuickRightsCard> {
        val raw = context.handbookDataStore.data.first()[KEY_CARDS] ?: return HandbookSeed.INITIAL_QUICK_CARDS
        return runCatching { json.decodeFromString<List<QuickRightsCard>>(raw) }
            .getOrDefault(HandbookSeed.INITIAL_QUICK_CARDS)
    }

    suspend fun saveQuickCards(items: List<QuickRightsCard>) {
        context.handbookDataStore.edit { it[KEY_CARDS] = json.encodeToString(items) }
    }

    suspend fun loadUserRecords(): List<CorpusRecordWrapper> {
        val raw = context.handbookDataStore.data.first()[KEY_USER_RECORDS] ?: return emptyList()
        return runCatching { json.decodeFromString<List<CorpusRecordWrapper>>(raw) }.getOrDefault(emptyList())
    }

    suspend fun saveUserRecords(items: List<CorpusRecordWrapper>) {
        context.handbookDataStore.edit { it[KEY_USER_RECORDS] = json.encodeToString(items) }
    }

    suspend fun loadRecordings(): List<RecordingMetadata> {
        val raw = context.handbookDataStore.data.first()[KEY_RECORDINGS] ?: return emptyList()
        return runCatching { json.decodeFromString<List<RecordingMetadata>>(raw) }.getOrDefault(emptyList())
    }

    suspend fun saveRecordings(items: List<RecordingMetadata>) {
        context.handbookDataStore.edit { it[KEY_RECORDINGS] = json.encodeToString(items) }
    }

    suspend fun loadIncidents(): List<IncidentReport> {
        val raw = context.handbookDataStore.data.first()[KEY_INCIDENTS] ?: return emptyList()
        return runCatching { json.decodeFromString<List<IncidentReport>>(raw) }.getOrDefault(emptyList())
    }

    suspend fun saveIncidents(items: List<IncidentReport>) {
        context.handbookDataStore.edit { it[KEY_INCIDENTS] = json.encodeToString(items) }
    }

    suspend fun loadDrafts(): List<ComplaintDraft> {
        val raw = context.handbookDataStore.data.first()[KEY_DRAFTS] ?: return emptyList()
        return runCatching { json.decodeFromString<List<ComplaintDraft>>(raw) }.getOrDefault(emptyList())
    }

    suspend fun saveDrafts(items: List<ComplaintDraft>) {
        context.handbookDataStore.edit { it[KEY_DRAFTS] = json.encodeToString(items) }
    }

    suspend fun loadVideos(): List<VideoCatalogItem> {
        val raw = context.handbookDataStore.data.first()[KEY_VIDEOS] ?: return HandbookSeed.INITIAL_VIDEO_CATALOG
        return runCatching { json.decodeFromString<List<VideoCatalogItem>>(raw) }
            .getOrDefault(HandbookSeed.INITIAL_VIDEO_CATALOG)
    }

    suspend fun saveVideos(items: List<VideoCatalogItem>) {
        context.handbookDataStore.edit { it[KEY_VIDEOS] = json.encodeToString(items) }
    }

    suspend fun loadPrefs(): AccessibilityPrefs {
        val raw = context.handbookDataStore.data.first()[KEY_PREFS] ?: return AccessibilityPrefs()
        return runCatching { json.decodeFromString<AccessibilityPrefs>(raw) }.getOrDefault(AccessibilityPrefs())
    }

    suspend fun savePrefs(prefs: AccessibilityPrefs) {
        context.handbookDataStore.edit { it[KEY_PREFS] = json.encodeToString(prefs) }
    }

    suspend fun loadCorpusMeta(): CorpusPackMeta {
        val raw = context.handbookDataStore.data.first()[KEY_CORPUS_META] ?: return CorpusPackMeta()
        return runCatching { json.decodeFromString<CorpusPackMeta>(raw) }.getOrDefault(CorpusPackMeta())
    }

    suspend fun saveCorpusMeta(meta: CorpusPackMeta) {
        context.handbookDataStore.edit { it[KEY_CORPUS_META] = json.encodeToString(meta) }
    }

    fun recordingsDir(): File = File(context.filesDir, "recordings").apply { mkdirs() }

    fun exportsDir(): File = File(context.cacheDir, "exports").apply { mkdirs() }

    fun shareTextFile(fileName: String, mimeType: String, content: String, chooserTitle: String) {
        val file = File(exportsDir(), fileName)
        file.writeText(content, Charsets.UTF_8)
        shareFile(file, mimeType, chooserTitle)
    }

    fun shareFile(file: File, mimeType: String, chooserTitle: String) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(intent, chooserTitle).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }
}
