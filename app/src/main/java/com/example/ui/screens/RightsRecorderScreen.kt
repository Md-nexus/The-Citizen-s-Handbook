package com.example.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.LocationManager
import android.media.MediaRecorder
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FilePresent
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.CryptoUtils
import com.example.data.ExportLogEntry
import com.example.data.ExternalHashResult
import com.example.data.IncidentReport
import com.example.data.RecordingMetadata
import com.example.ui.HandbookViewModel
import com.example.ui.components.EditorialCard
import com.example.ui.components.NoticeBanner
import com.example.ui.components.ScreenHeader
import com.example.ui.components.StatusTag
import com.example.ui.components.TagTone
import com.example.ui.theme.HandbookColors
import com.example.ui.theme.IbmPlexMonoFont
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RightsRecorderScreen(
    recordings: List<RecordingMetadata>,
    incidents: List<IncidentReport>,
    externalHashResult: ExternalHashResult?,
    recordingsDir: File,
    onAddRecording: (RecordingMetadata) -> Unit,
    onDeleteRecording: (String) -> Unit,
    onReverifyRecording: suspend (RecordingMetadata) -> Pair<Boolean, String>,
    onExportManifest: (RecordingMetadata) -> Unit,
    onShareRecording: (RecordingMetadata) -> Unit,
    onHashExternalUri: (android.net.Uri) -> Unit,
    onAddIncident: (String, String, String, String, String?) -> Unit,
    onDeleteIncident: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var isRecording by remember { mutableStateOf(false) }
    var elapsedSec by remember { mutableIntStateOf(0) }
    var captureLocation by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var verifyResult by remember { mutableStateOf<Triple<String, Boolean, String>?>(null) }

    var activeRecorder by remember { mutableStateOf<MediaRecorder?>(null) }
    var activeFile by remember { mutableStateOf<File?>(null) }

    // Incident report form
    var incTitle by remember { mutableStateOf("") }
    var incAgency by remember { mutableStateOf("Nigeria Police Force") }
    var incLocation by remember { mutableStateOf("") }
    var incNarrative by remember { mutableStateOf("") }
    var incLinkedId by remember { mutableStateOf("") }

    LaunchedEffect(isRecording) {
        if (isRecording) {
            elapsedSec = 0
            while (isRecording) {
                delay(1000)
                elapsedSec += 1
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            runCatching {
                activeRecorder?.stop()
                activeRecorder?.release()
            }
        }
    }

    @SuppressLint("MissingPermission")
    fun readCoarseLocation(): Triple<Double, Double, Float>? {
        if (!captureLocation) return null
        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        if (!granted) return null
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return null
        val loc = runCatching {
            lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
                ?: lm.getLastKnownLocation(LocationManager.PASSIVE_PROVIDER)
        }.getOrNull() ?: return null
        return Triple(loc.latitude, loc.longitude, loc.accuracy)
    }

    fun startAudioRecording() {
        errorMessage = null
        statusMessage = null
        val id = "rec-${System.currentTimeMillis()}"
        val file = File(recordingsDir, "$id.m4a")
        runCatching {
            val recorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }
            recorder.setAudioSource(MediaRecorder.AudioSource.MIC)
            recorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            recorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            recorder.setOutputFile(file.absolutePath)
            recorder.prepare()
            recorder.start()
            activeRecorder = recorder
            activeFile = file
            isRecording = true
        }.onFailure { err ->
            file.delete()
            isRecording = false
            errorMessage = "Could not start recording: ${err.message}. You can still hash any existing file below."
        }
    }

    fun stopAudioRecording() {
        val recorder = activeRecorder
        val file = activeFile
        val duration = elapsedSec.coerceAtLeast(1)
        activeRecorder = null
        activeFile = null
        isRecording = false
        if (recorder != null) {
            runCatching {
                recorder.stop()
                recorder.release()
            }.onFailure {
                runCatching { recorder.release() }
            }
        }
        if (file != null && file.exists() && file.length() > 0L) {
            val hash = CryptoUtils.sha256Hex(file)
            val loc = readCoarseLocation()
            val id = file.nameWithoutExtension
            val nowIso = HandbookViewModel.isoTimestamp()
            val labelDate = SimpleDateFormat("MMM d, HH:mm", Locale.US).format(Date())
            val meta = RecordingMetadata(
                id = id,
                title = "Audio capture ($labelDate)",
                kind = "audio",
                mimeType = "audio/mp4",
                fileSizeBytes = file.length(),
                durationSec = duration,
                createdAt = nowIso,
                sha256 = hash,
                locationEnabled = loc != null,
                latitude = loc?.first,
                longitude = loc?.second,
                accuracyMeters = loc?.third,
                localFilePath = file.absolutePath,
                hasFile = true,
                exportLog = listOf(
                    ExportLogEntry(
                        id = "log-${System.currentTimeMillis()}",
                        timestamp = nowIso,
                        action = "hashed_at_capture",
                        detail = "Original ${CryptoUtils.formatBytes(file.length())} hashed locally with SHA-256."
                    )
                )
            )
            onAddRecording(meta)
            statusMessage = "Saved locally & hashed (${hash.take(12)}…). Nothing uploaded."
        } else {
            errorMessage = "Recording was empty or too short."
        }
    }

    val micPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) startAudioRecording()
        else errorMessage = "Microphone permission denied. You can still hash any existing file below."
    }

    val locationPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        captureLocation = granted
    }

    val filePickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) onHashExternalUri(uri)
    }

    Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
        ScreenHeader(
            tags = listOf(
                "Local-only storage (§12)" to TagTone.FOREST,
                "Zero default upload" to TagTone.INK,
                "Originals never altered" to TagTone.TERRACOTTA
            ),
            title = "Rights Recorder",
            description = "Preserve audio captures strictly inside private device storage, generate real SHA-256 hashes, maintain an export/integrity log, and store separate factual incident notes."
        )

        NoticeBanner(
            text = "Safety first (D-052): Never endanger yourself to record an encounter or physically resist confiscation.",
            tone = TagTone.TERRACOTTA
        )
        NoticeBanner(
            text = "Hash limit (D-051): A SHA-256 hash shows whether a file changed after hashing. It does not prove truth, completeness, or automatic court admissibility (RQ-008).",
            tone = TagTone.NEUTRAL
        )

        // Capture card
        EditorialCard(borderColor = HandbookColors.Ink.copy(alpha = 0.2f)) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Capture New Local Audio Evidence", style = MaterialTheme.typography.headlineSmall)

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable(enabled = !isRecording) {
                        val next = !captureLocation
                        if (next) {
                            val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
                            if (granted) captureLocation = true
                            else locationPermLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                        } else {
                            captureLocation = false
                        }
                    }
                ) {
                    Checkbox(
                        checked = captureLocation,
                        onCheckedChange = null,
                        colors = CheckboxDefaults.colors(checkedColor = HandbookColors.Forest)
                    )
                    Text(
                        text = "Attach optional coarse location at capture (off by default)",
                        style = MaterialTheme.typography.bodySmall,
                        color = HandbookColors.InkMuted
                    )
                }

                if (!isRecording) {
                    Row(
                        modifier = Modifier
                            .background(HandbookColors.Terracotta)
                            .clickable {
                                val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
                                if (granted) startAudioRecording()
                                else micPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            }
                            .padding(horizontal = 18.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Filled.Mic, contentDescription = null, tint = HandbookColors.Paper, modifier = Modifier.size(18.dp))
                        Text("Start local audio recording", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = HandbookColors.Paper)
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .background(HandbookColors.Ink)
                            .clickable { stopAudioRecording() }
                            .padding(horizontal = 18.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Filled.Stop, contentDescription = null, tint = HandbookColors.EmergencyAmber, modifier = Modifier.size(18.dp))
                        Text("Stop & hash (${CryptoUtils.formatDuration(elapsedSec)})", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = HandbookColors.Paper)
                    }
                }

                if (statusMessage != null) NoticeBanner(statusMessage!!, TagTone.FOREST)
                if (errorMessage != null) NoticeBanner(errorMessage!!, TagTone.TERRACOTTA)
            }
        }

        // Offline external file hasher
        EditorialCard(background = HandbookColors.CardLight) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Filled.FilePresent, contentDescription = null, tint = HandbookColors.Forest, modifier = Modifier.size(18.dp))
                    Text("Hash Existing File Offline", style = MaterialTheme.typography.titleLarge)
                }
                Text(
                    text = "Compute a SHA-256 checksum on any photo, audio, video, or PDF directly on your device. Zero upload.",
                    style = MaterialTheme.typography.bodySmall,
                    color = HandbookColors.InkMuted
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(HandbookColors.White)
                        .border(1.dp, HandbookColors.Ink.copy(alpha = 0.25f))
                        .clickable { filePickerLauncher.launch(arrayOf("*/*")) }
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Filled.UploadFile, contentDescription = null, tint = HandbookColors.Forest, modifier = Modifier.size(22.dp))
                    Text("Choose a local file to compute SHA-256", style = MaterialTheme.typography.bodySmall, color = HandbookColors.Ink)
                }
                if (externalHashResult != null) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(HandbookColors.White)
                            .border(1.dp, HandbookColors.Forest.copy(alpha = 0.35f))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(externalHashResult.name, style = MaterialTheme.typography.titleMedium, fontSize = 13.sp)
                        Text(CryptoUtils.formatBytes(externalHashResult.sizeBytes), fontFamily = IbmPlexMonoFont, fontSize = 10.sp, color = HandbookColors.InkSubtle)
                        Text(externalHashResult.sha256, fontFamily = IbmPlexMonoFont, fontSize = 10.sp, color = HandbookColors.Forest)
                    }
                }
            }
        }

        // Preserved originals list
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Preserved Originals (${recordings.size})", style = MaterialTheme.typography.headlineSmall)
            if (recordings.isEmpty()) {
                EditorialCard(background = HandbookColors.CardLight) {
                    Text(
                        text = "No local captures recorded yet. Captures stay strictly inside private device storage.",
                        style = MaterialTheme.typography.bodySmall,
                        color = HandbookColors.InkMuted
                    )
                }
            } else {
                recordings.forEach { rec ->
                    EditorialCard {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(rec.title, style = MaterialTheme.typography.titleMedium, fontSize = 14.sp)
                                    Text(
                                        "${rec.kind.uppercase()} · ${CryptoUtils.formatDuration(rec.durationSec)} · ${CryptoUtils.formatBytes(rec.fileSizeBytes)}",
                                        fontFamily = IbmPlexMonoFont,
                                        fontSize = 10.sp,
                                        color = HandbookColors.InkSubtle
                                    )
                                }
                                StatusTag(if (rec.locationEnabled) "GPS opted-in" else "No GPS", TagTone.NEUTRAL)
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(HandbookColors.Ink)
                                    .padding(10.dp)
                            ) {
                                Text("SHA-256: ${rec.sha256}", fontFamily = IbmPlexMonoFont, fontSize = 10.sp, color = HandbookColors.EmergencyMint)
                            }
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier
                                        .border(1.dp, HandbookColors.Forest.copy(alpha = 0.4f))
                                        .clickable {
                                            scope.launch {
                                                val (ok, msg) = onReverifyRecording(rec)
                                                verifyResult = Triple(rec.id, ok, msg)
                                            }
                                        }
                                        .padding(horizontal = 10.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = HandbookColors.Forest, modifier = Modifier.size(14.dp))
                                    Text("Re-verify", fontSize = 12.sp, color = HandbookColors.Forest)
                                }
                                Row(
                                    modifier = Modifier
                                        .background(HandbookColors.Forest)
                                        .clickable { onExportManifest(rec) }
                                        .padding(horizontal = 10.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Filled.Download, contentDescription = null, tint = HandbookColors.Paper, modifier = Modifier.size(14.dp))
                                    Text("Manifest JSON", fontSize = 12.sp, color = HandbookColors.Paper)
                                }
                                Box(
                                    modifier = Modifier
                                        .border(1.dp, HandbookColors.Rule)
                                        .clickable { onShareRecording(rec) }
                                        .padding(horizontal = 10.dp, vertical = 10.dp)
                                ) {
                                    Text("Share copy", fontSize = 12.sp, color = HandbookColors.Ink)
                                }
                                Row(
                                    modifier = Modifier
                                        .border(1.dp, HandbookColors.Terracotta.copy(alpha = 0.4f))
                                        .clickable { onDeleteRecording(rec.id) }
                                        .padding(horizontal = 10.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Filled.Delete, contentDescription = "Delete recording", tint = HandbookColors.Terracotta, modifier = Modifier.size(14.dp))
                                    Text("Delete", fontSize = 12.sp, color = HandbookColors.Terracotta)
                                }
                            }
                            verifyResult?.takeIf { it.first == rec.id }?.let { (_, ok, msg) ->
                                NoticeBanner(msg, if (ok) TagTone.FOREST else TagTone.TERRACOTTA)
                            }
                            if (rec.exportLog.isNotEmpty()) {
                                HorizontalDivider(color = HandbookColors.Rule)
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text("INTEGRITY LOG (${rec.exportLog.size})", fontFamily = IbmPlexMonoFont, fontSize = 9.sp, color = HandbookColors.InkSubtle)
                                    rec.exportLog.takeLast(3).forEach { ev ->
                                        Text("${ev.action}: ${ev.detail}", fontFamily = IbmPlexMonoFont, fontSize = 10.sp, color = HandbookColors.InkMuted)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Separate Incident Report (D-053)
        EditorialCard(background = HandbookColors.CardLight) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("New Separate Incident Report (D-053)", style = MaterialTheme.typography.titleLarge)
                Text(
                    text = "Stored separately from original recordings so media hashes remain untouched.",
                    style = MaterialTheme.typography.bodySmall,
                    color = HandbookColors.InkMuted
                )
                EditorialField(incTitle, { incTitle = it }, "Short title (e.g., Roadside check near junction)")
                EditorialField(incAgency, { incAgency = it }, "Agency")
                EditorialField(incLocation, { incLocation = it }, "State / location (optional)")
                if (recordings.isNotEmpty()) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Box(
                            modifier = Modifier
                                .background(if (incLinkedId.isEmpty()) HandbookColors.Forest else HandbookColors.White)
                                .border(1.dp, HandbookColors.Rule)
                                .clickable { incLinkedId = "" }
                                .padding(horizontal = 8.dp, vertical = 6.dp)
                        ) {
                            Text("No link", fontFamily = IbmPlexMonoFont, fontSize = 10.sp, color = if (incLinkedId.isEmpty()) HandbookColors.Paper else HandbookColors.InkMuted)
                        }
                        recordings.forEach { r ->
                            val sel = incLinkedId == r.id
                            Box(
                                modifier = Modifier
                                    .background(if (sel) HandbookColors.Forest else HandbookColors.White)
                                    .border(1.dp, HandbookColors.Rule)
                                    .clickable { incLinkedId = r.id }
                                    .padding(horizontal = 8.dp, vertical = 6.dp)
                            ) {
                                Text(r.title, fontFamily = IbmPlexMonoFont, fontSize = 10.sp, color = if (sel) HandbookColors.Paper else HandbookColors.InkMuted)
                            }
                        }
                    }
                }
                EditorialField(incNarrative, { incNarrative = it }, "Write factual observations only…", minHeight = 84)
                Box(
                    modifier = Modifier
                        .background(HandbookColors.Forest)
                        .clickable {
                            if (incTitle.isNotBlank() && incNarrative.isNotBlank()) {
                                onAddIncident(incTitle, incAgency, incLocation, incNarrative, incLinkedId.ifBlank { null })
                                incTitle = ""
                                incLocation = ""
                                incNarrative = ""
                                incLinkedId = ""
                            }
                        }
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Text("Save incident report locally", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = HandbookColors.Paper)
                }
            }
        }

        if (incidents.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Saved Incident Notes (${incidents.size})", style = MaterialTheme.typography.headlineSmall)
                incidents.forEach { inc ->
                    EditorialCard {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(inc.title, style = MaterialTheme.typography.titleMedium, fontSize = 14.sp, modifier = Modifier.weight(1f))
                                Text(
                                    text = "Delete",
                                    fontSize = 12.sp,
                                    color = HandbookColors.Terracotta,
                                    modifier = Modifier.clickable { onDeleteIncident(inc.id) }.padding(8.dp)
                                )
                            }
                            Text("${inc.agencyLabel} · ${inc.locationText.ifEmpty { "Location omitted" }}", fontFamily = IbmPlexMonoFont, fontSize = 10.sp, color = HandbookColors.InkSubtle)
                            Text(inc.narrative, style = MaterialTheme.typography.bodySmall, color = HandbookColors.InkMuted)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EditorialField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    minHeight: Int = 0
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (minHeight > 0) Modifier.heightIn(min = minHeight.dp) else Modifier)
            .background(HandbookColors.White)
            .border(1.dp, HandbookColors.Rule)
            .padding(horizontal = 12.dp, vertical = 12.dp)
    ) {
        if (value.isEmpty()) {
            Text(placeholder, style = MaterialTheme.typography.bodySmall, color = HandbookColors.InkSubtle)
        }
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            textStyle = MaterialTheme.typography.bodyMedium.copy(color = HandbookColors.Ink),
            cursorBrush = SolidColor(HandbookColors.Forest),
            modifier = Modifier.fillMaxWidth()
        )
    }
}
