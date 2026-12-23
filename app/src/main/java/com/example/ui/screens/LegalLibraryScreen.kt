package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CorpusRecordWrapper
import com.example.data.HandbookSeed
import com.example.data.InvalidFixtureWrapper
import com.example.data.LegalDataEngine
import com.example.data.SchemaDoc
import com.example.data.ValidationResult
import com.example.data.asDoubleOrNull
import com.example.data.asStringList
import com.example.data.asStringOrNull
import com.example.ui.components.EditorialCard
import com.example.ui.components.EditorialTabRow
import com.example.ui.components.NoticeBanner
import com.example.ui.components.ScreenHeader
import com.example.ui.components.StatusTag
import com.example.ui.components.TagTone
import com.example.ui.components.reviewStatusTone
import com.example.ui.theme.HandbookColors
import com.example.ui.theme.IbmPlexMonoFont

private val SAMPLE_DRAFT_RULE = """{
  "schema_version": "0.1.0",
  "record_type": "legal_rule",
  "rule_id": "dev-draft-rule-001",
  "rule_title": "Draft rule (unverified — local sandbox)",
  "topic": "Stop and search",
  "jurisdiction": "NG",
  "rule_statement": "Draft placeholder stored only on this device. Not Nigerian legal advice.",
  "supporting_source_ids": ["example-prov-002"],
  "origin": "human_drafted",
  "version": 1,
  "review_status": "needs_legal_review"
}"""

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LegalLibraryScreen(
    nigerianRecords: List<CorpusRecordWrapper>,
    fixtures: List<CorpusRecordWrapper>,
    userRecords: List<CorpusRecordWrapper>,
    schemas: List<SchemaDoc>,
    invalidFixtures: List<InvalidFixtureWrapper>,
    onAddUserRecord: (CorpusRecordWrapper) -> Unit,
    onRemoveUserRecord: (String) -> Unit
) {
    val context = LocalContext.current
    var tab by remember { mutableStateOf("statutes") }
    var searchTerm by remember { mutableStateOf("") }
    var originFilter by remember { mutableStateOf("all") }
    var selectedDocId by remember { mutableStateOf("doc-cfrn-1999") }
    var selectedRecordId by remember { mutableStateOf(nigerianRecords.firstOrNull()?.id.orEmpty()) }
    var selectedSchemaFile by remember { mutableStateOf("legal-rule.schema.json") }
    var draftJson by remember { mutableStateOf(SAMPLE_DRAFT_RULE) }
    var draftValidation by remember { mutableStateOf<ValidationResult?>(null) }
    var draftError by remember { mutableStateOf<String?>(null) }

    val allRecords = remember(nigerianRecords, fixtures, userRecords) {
        nigerianRecords + fixtures + userRecords
    }
    val statuteDocs = remember(nigerianRecords) {
        nigerianRecords.filter { it.recordType == "legal_document" }
    }
    val provisionsByDoc = remember(nigerianRecords) {
        nigerianRecords
            .filter { it.recordType == "legal_provision" }
            .groupBy { it.data["document_id"]?.asStringOrNull().orEmpty() }
            .mapValues { (_, list) -> list.sortedBy { it.data["order"]?.asDoubleOrNull() ?: 0.0 } }
    }
    val sourceById = remember(allRecords) {
        allRecords.filter { it.recordType == "source_record" }.associateBy { it.id }
    }
    val refCheck = remember(allRecords) {
        LegalDataEngine.checkCorpusCrossReferences(allRecords)
    }
    val validSuite = remember(fixtures) {
        fixtures.map { fx -> fx to LegalDataEngine.validateRecord(fx.data, enforceExamplePolicy = true) }
    }
    val invalidSuite = remember(invalidFixtures) {
        invalidFixtures.map { fx -> fx to !LegalDataEngine.validateRecord(fx.record).valid }
    }

    val filteredRecords = remember(allRecords, searchTerm, originFilter) {
        val q = searchTerm.trim().lowercase()
        allRecords.filter { rec ->
            val originOk = when (originFilter) {
                "nigerian" -> !rec.isFixture && !rec.isUserAdded
                "fixtures" -> rec.isFixture
                "local" -> rec.isUserAdded
                else -> true
            }
            if (!originOk) return@filter false
            if (q.isEmpty()) return@filter true
            "${rec.id} ${rec.recordType} ${rec.fileName} ${rec.data}".lowercase().contains(q)
        }
    }

    val activeStatute = statuteDocs.find { it.id == selectedDocId } ?: statuteDocs.firstOrNull()
    val activeProvisions = activeStatute?.let { provisionsByDoc[it.id].orEmpty() }.orEmpty()
    val activeRecord = allRecords.find { it.id == selectedRecordId } ?: filteredRecords.firstOrNull()
    val activeSchema = schemas.find { it.fileName == selectedSchemaFile } ?: schemas.firstOrNull()

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        ScreenHeader(
            tags = listOf(
                "Offline Draft 2020-12 Validator" to TagTone.FOREST,
                "${schemas.size} repo schemas" to TagTone.INK,
                (if (refCheck.second.isEmpty()) "${refCheck.first.size} refs resolved" else "${refCheck.second.size} broken ref(s)") to
                    if (refCheck.second.isEmpty()) TagTone.FOREST else TagTone.TERRACOTTA
            ),
            title = "Legal Library & Data Contract Explorer",
            description = "Includes ${statuteDocs.size} foundational Nigerian statutes (1999 Constitution Ch. IV, Nigeria Police Act 2020, ACJA 2015, Evidence Act 2011/2023, Anti-Torture Act 2017, FRSC, Customs, Immigration, Correctional, NSA, Cybercrimes, and NDPA) plus the repository's legal-data/ schemas and fictional fixtures. All summaries are unverified."
        )

        EditorialTabRow(
            tabs = listOf(
                "statutes" to "Statutes (${statuteDocs.size})",
                "corpus" to "Corpus (${allRecords.size})",
                "validator" to "Validator",
                "schemas" to "Schemas (${schemas.size})",
                "sources" to "Sources (${HandbookSeed.PRIMARY_SOURCES_SURVEY.size})"
            ),
            activeId = tab,
            onSelect = { tab = it }
        )

        when (tab) {
            "statutes" -> {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    statuteDocs.forEach { doc ->
                        val active = activeStatute?.id == doc.id
                        val count = provisionsByDoc[doc.id]?.size ?: 0
                        Column(
                            modifier = Modifier
                                .background(if (active) HandbookColors.Forest else HandbookColors.CardLight)
                                .border(1.dp, if (active) HandbookColors.Forest else HandbookColors.Rule)
                                .clickable { selectedDocId = doc.id }
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = doc.data["short_title"]?.asStringOrNull() ?: doc.id,
                                style = MaterialTheme.typography.titleMedium,
                                fontSize = 13.sp,
                                color = if (active) HandbookColors.Paper else HandbookColors.Ink
                            )
                            Text(
                                text = "$count sec · ${doc.data["jurisdiction"]?.asStringOrNull().orEmpty()}",
                                fontFamily = IbmPlexMonoFont,
                                fontSize = 10.sp,
                                color = if (active) HandbookColors.EmergencyMint else HandbookColors.InkSubtle
                            )
                        }
                    }
                }

                if (activeStatute != null) {
                    EditorialCard(borderColor = HandbookColors.Ink.copy(alpha = 0.2f)) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = "${activeStatute.data["document_type"]?.asStringOrNull()?.uppercase().orEmpty()} · ${activeStatute.data["jurisdiction"]?.asStringOrNull().orEmpty()}",
                                        fontFamily = IbmPlexMonoFont,
                                        fontSize = 10.sp,
                                        color = HandbookColors.InkSubtle
                                    )
                                    Text(
                                        text = activeStatute.data["title"]?.asStringOrNull() ?: activeStatute.id,
                                        style = MaterialTheme.typography.headlineMedium
                                    )
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                StatusTag(
                                    activeStatute.data["review_status"]?.asStringOrNull() ?: "unprocessed",
                                    reviewStatusTone(activeStatute.data["review_status"]?.asStringOrNull().orEmpty())
                                )
                            }

                            NoticeBanner(
                                text = "Unverified summary metadata: ${activeStatute.data["notes"]?.asStringOrNull().orEmpty()} Full official gazetted text is not bundled pending T-004/T-012.",
                                tone = TagTone.TERRACOTTA
                            )

                            val sourceIds = activeStatute.data["source_ids"]?.asStringList().orEmpty()
                            if (sourceIds.isNotEmpty()) {
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    sourceIds.forEach { sid ->
                                        val src = sourceById[sid]
                                        val reuse = src?.data?.get("licence_or_reuse_status")?.asStringOrNull() ?: "unknown"
                                        val url = src?.data?.get("source_url")?.asStringOrNull()
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Text(sid, fontFamily = IbmPlexMonoFont, fontSize = 11.sp, color = HandbookColors.InkMuted)
                                            StatusTag("reuse: $reuse", reviewStatusTone(reuse))
                                            if (url != null) {
                                                Text(
                                                    text = "Link",
                                                    fontFamily = IbmPlexMonoFont,
                                                    fontSize = 11.sp,
                                                    color = HandbookColors.Forest,
                                                    modifier = Modifier
                                                        .clickable {
                                                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                                                        }
                                                        .padding(vertical = 4.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            HorizontalDivider(color = HandbookColors.Rule)
                            Text("INDEXED SECTIONS (${activeProvisions.size})", fontFamily = IbmPlexMonoFont, fontSize = 11.sp, color = HandbookColors.Forest)
                            if (activeProvisions.isEmpty()) {
                                Text(
                                    text = "Act-level metadata record added. Individual section summaries have not yet been extracted from the official text (see T-006 / RQ-003).",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = HandbookColors.InkMuted
                                )
                            } else {
                                Column(modifier = Modifier.border(1.dp, HandbookColors.Rule)) {
                                    activeProvisions.forEachIndexed { idx, prov ->
                                        if (idx > 0) HorizontalDivider(color = HandbookColors.Rule)
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(HandbookColors.CardLight)
                                                .padding(12.dp),
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "${prov.data["number"]?.asStringOrNull().orEmpty()}  ${prov.data["heading"]?.asStringOrNull().orEmpty()}",
                                                    style = MaterialTheme.typography.titleMedium,
                                                    fontSize = 13.sp,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                StatusTag("needs_legal_review", TagTone.TERRACOTTA)
                                            }
                                            Text(
                                                text = prov.data["text"]?.asStringOrNull().orEmpty(),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = HandbookColors.Ink
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            "corpus" -> {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(HandbookColors.White)
                        .border(1.dp, HandbookColors.Rule)
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Search, contentDescription = null, tint = HandbookColors.InkSubtle, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (searchTerm.isEmpty()) Text("Search IDs, types, or JSON…", style = MaterialTheme.typography.bodySmall, color = HandbookColors.InkSubtle)
                        BasicTextField(
                            value = searchTerm,
                            onValueChange = { searchTerm = it },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodySmall.copy(color = HandbookColors.Ink),
                            cursorBrush = SolidColor(HandbookColors.Forest),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("all" to "All", "nigerian" to "Nigerian", "fixtures" to "Fixtures", "local" to "Local drafts").forEach { (id, label) ->
                        val active = originFilter == id
                        Box(
                            modifier = Modifier
                                .background(if (active) HandbookColors.Forest else HandbookColors.CardLight)
                                .border(1.dp, if (active) HandbookColors.Forest else HandbookColors.Rule)
                                .clickable { originFilter = id }
                                .padding(horizontal = 10.dp, vertical = 8.dp)
                        ) {
                            Text(label, fontFamily = IbmPlexMonoFont, fontSize = 10.sp, color = if (active) HandbookColors.Paper else HandbookColors.InkMuted)
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    filteredRecords.take(30).forEach { rec ->
                        val active = activeRecord?.id == rec.id
                        Column(
                            modifier = Modifier
                                .background(if (active) HandbookColors.Forest else HandbookColors.CardLight)
                                .border(1.dp, if (active) HandbookColors.Forest else HandbookColors.Rule)
                                .clickable { selectedRecordId = rec.id }
                                .padding(horizontal = 10.dp, vertical = 8.dp)
                        ) {
                            Text(rec.id, fontFamily = IbmPlexMonoFont, fontSize = 11.sp, color = if (active) HandbookColors.Paper else HandbookColors.Ink)
                            Text(rec.recordType, fontFamily = IbmPlexMonoFont, fontSize = 9.sp, color = if (active) HandbookColors.EmergencyMint else HandbookColors.InkSubtle)
                        }
                    }
                }

                if (activeRecord != null) {
                    val outEdges = refCheck.first.filter { it.fromId == activeRecord.id }
                    val inEdges = refCheck.first.filter { it.toId == activeRecord.id }
                    EditorialCard(borderColor = HandbookColors.Ink.copy(alpha = 0.2f)) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${activeRecord.recordType} · ${activeRecord.fileName}", fontFamily = IbmPlexMonoFont, fontSize = 10.sp, color = HandbookColors.InkSubtle)
                                    Text(activeRecord.id, fontFamily = IbmPlexMonoFont, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                                }
                                StatusTag(
                                    label = if (activeRecord.isFixture) "example_only" else "dev record",
                                    tone = if (activeRecord.isFixture) TagTone.TERRACOTTA else TagTone.FOREST
                                )
                            }
                            if (activeRecord.isUserAdded) {
                                Text(
                                    text = "Delete local record",
                                    fontFamily = IbmPlexMonoFont,
                                    fontSize = 11.sp,
                                    color = HandbookColors.Terracotta,
                                    modifier = Modifier.clickable { onRemoveUserRecord(activeRecord.id) }.padding(vertical = 4.dp)
                                )
                            }
                            Text("Outgoing refs (${outEdges.size}): ${if (outEdges.isEmpty()) "none" else outEdges.joinToString(", ") { it.toId }}", fontFamily = IbmPlexMonoFont, fontSize = 11.sp, color = HandbookColors.Forest)
                            Text("Referenced by (${inEdges.size}): ${if (inEdges.isEmpty()) "none" else inEdges.joinToString(", ") { it.fromId }}", fontFamily = IbmPlexMonoFont, fontSize = 11.sp, color = HandbookColors.InkMuted)
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(HandbookColors.Ink)
                                    .horizontalScroll(rememberScrollState())
                                    .padding(12.dp)
                            ) {
                                Text(
                                    text = LegalDataEngine.prettyPrint(activeRecord.data),
                                    fontFamily = IbmPlexMonoFont,
                                    fontSize = 11.sp,
                                    lineHeight = 16.sp,
                                    color = HandbookColors.Paper
                                )
                            }
                        }
                    }
                }
            }

            "validator" -> {
                EditorialCard {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Validate & Add Local Development Record", style = MaterialTheme.typography.titleLarge)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 160.dp)
                                .background(HandbookColors.Ink)
                                .border(1.dp, HandbookColors.Rule)
                                .padding(12.dp)
                        ) {
                            BasicTextField(
                                value = draftJson,
                                onValueChange = { draftJson = it },
                                textStyle = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = IbmPlexMonoFont,
                                    fontSize = 11.sp,
                                    lineHeight = 16.sp,
                                    color = HandbookColors.Paper
                                ),
                                cursorBrush = SolidColor(HandbookColors.EmergencyMint),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(
                                modifier = Modifier
                                    .background(HandbookColors.Forest)
                                    .clickable {
                                        draftError = null
                                        runCatching {
                                            val obj = LegalDataEngine.parseObject(draftJson)
                                            draftValidation = LegalDataEngine.validateRecord(obj, enforceExamplePolicy = true)
                                        }.onFailure { err ->
                                            draftValidation = null
                                            draftError = "Invalid JSON syntax: ${err.message}"
                                        }
                                    }
                                    .padding(horizontal = 14.dp, vertical = 12.dp)
                            ) {
                                Text("Validate Schema", fontFamily = PublicSansFontTextStyle.fontFamily, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = HandbookColors.Paper)
                            }
                            Row(
                                modifier = Modifier
                                    .border(1.dp, HandbookColors.Forest)
                                    .clickable {
                                        draftError = null
                                        runCatching {
                                            val obj = LegalDataEngine.parseObject(draftJson)
                                            val res = LegalDataEngine.validateRecord(obj, enforceExamplePolicy = true)
                                            draftValidation = res
                                            if (res.valid) {
                                                val rType = obj["record_type"]?.asStringOrNull() ?: "legal_rule"
                                                val pk = LegalDataEngine.ID_FIELD_MAP[rType] ?: "id"
                                                val id = obj[pk]?.asStringOrNull() ?: "local-${System.currentTimeMillis()}"
                                                onAddUserRecord(
                                                    CorpusRecordWrapper(id, "$id.json", rType, obj, isFixture = false, isUserAdded = true)
                                                )
                                                selectedRecordId = id
                                                tab = "corpus"
                                            }
                                        }.onFailure { err ->
                                            draftError = "Invalid JSON syntax: ${err.message}"
                                        }
                                    }
                                    .padding(horizontal = 12.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = null, tint = HandbookColors.Forest, modifier = Modifier.size(14.dp))
                                Text("Save locally", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = HandbookColors.Forest)
                            }
                        }

                        if (draftError != null) {
                            NoticeBanner(draftError!!, TagTone.TERRACOTTA)
                        }
                        if (draftValidation != null) {
                            val v = draftValidation!!
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(if (v.valid) HandbookColors.ForestSoft else HandbookColors.TerracottaSoft)
                                    .border(1.dp, if (v.valid) HandbookColors.Forest.copy(alpha = 0.4f) else HandbookColors.Terracotta.copy(alpha = 0.4f))
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(
                                        imageVector = if (v.valid) Icons.Filled.CheckCircle else Icons.Filled.Error,
                                        contentDescription = null,
                                        tint = if (v.valid) HandbookColors.Forest else HandbookColors.Terracotta,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = if (v.valid) "PASS — valid ${v.recordType}" else "REJECTED — ${v.issues.size} issue(s)",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (v.valid) HandbookColors.Forest else HandbookColors.Terracotta
                                    )
                                }
                                v.issues.forEach { iss ->
                                    Text("[${iss.source}] ${iss.path}: ${iss.message}", fontFamily = IbmPlexMonoFont, fontSize = 10.sp)
                                }
                            }
                        }
                    }
                }

                // Valid fixtures suite
                EditorialCard(background = HandbookColors.CardLight) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "VALID FIXTURES SUITE (${validSuite.count { it.second.valid }}/${validSuite.size} PASSED)",
                            fontFamily = IbmPlexMonoFont,
                            fontSize = 11.sp,
                            color = HandbookColors.Forest
                        )
                        validSuite.forEachIndexed { idx, (fx, res) ->
                            if (idx > 0) HorizontalDivider(color = HandbookColors.Rule)
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(fx.fileName, fontFamily = IbmPlexMonoFont, fontSize = 10.sp, modifier = Modifier.weight(1f))
                                StatusTag(if (res.valid) "PASS" else "FAIL", if (res.valid) TagTone.FOREST else TagTone.TERRACOTTA)
                            }
                        }
                    }
                }

                // Invalid fixtures suite
                EditorialCard(background = HandbookColors.CardLight) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "INVALID FIXTURES SUITE (${invalidSuite.count { it.second }}/${invalidSuite.size} BLOCKED)",
                            fontFamily = IbmPlexMonoFont,
                            fontSize = 11.sp,
                            color = HandbookColors.Terracotta
                        )
                        invalidSuite.forEachIndexed { idx, (fx, blocked) ->
                            if (idx > 0) HorizontalDivider(color = HandbookColors.Rule)
                            Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text(fx.fileName, fontFamily = IbmPlexMonoFont, fontSize = 10.sp, modifier = Modifier.weight(1f))
                                    StatusTag(if (blocked) "BLOCKED" else "LEAKED", if (blocked) TagTone.FOREST else TagTone.TERRACOTTA)
                                }
                                Text(fx.expectFailureReason, style = MaterialTheme.typography.bodySmall, color = HandbookColors.InkMuted)
                            }
                        }
                    }
                }
            }

            "schemas" -> {
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    schemas.forEach { s ->
                        val active = activeSchema?.fileName == s.fileName
                        Row(
                            modifier = Modifier
                                .background(if (active) HandbookColors.Forest else HandbookColors.CardLight)
                                .border(1.dp, if (active) HandbookColors.Forest else HandbookColors.Rule)
                                .clickable { selectedSchemaFile = s.fileName }
                                .padding(horizontal = 10.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Filled.Code, contentDescription = null, tint = if (active) HandbookColors.Paper else HandbookColors.InkMuted, modifier = Modifier.size(14.dp))
                            Text(s.fileName, fontFamily = IbmPlexMonoFont, fontSize = 11.sp, color = if (active) HandbookColors.Paper else HandbookColors.Ink)
                        }
                    }
                }
                if (activeSchema != null) {
                    EditorialCard {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(activeSchema.fileName, fontFamily = IbmPlexMonoFont, fontSize = 11.sp, color = HandbookColors.InkSubtle)
                            Text(activeSchema.title, style = MaterialTheme.typography.headlineSmall)
                            Text(activeSchema.description, style = MaterialTheme.typography.bodySmall, color = HandbookColors.InkMuted)
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(HandbookColors.Ink)
                                    .horizontalScroll(rememberScrollState())
                                    .padding(12.dp)
                            ) {
                                Text(
                                    text = LegalDataEngine.prettyPrint(activeSchema.schema),
                                    fontFamily = IbmPlexMonoFont,
                                    fontSize = 11.sp,
                                    lineHeight = 16.sp,
                                    color = HandbookColors.Paper
                                )
                            }
                        }
                    }
                }
            }

            "sources" -> {
                NoticeBanner(
                    text = "Surveyed from docs/legal-governance/primary-sources.md (T-004). No source surveyed has a confirmed open licence for redistribution. Public availability does not grant redistribution rights (T-012).",
                    tone = TagTone.TERRACOTTA
                )
                HandbookSeed.PRIMARY_SOURCES_SURVEY.forEach { src ->
                    EditorialCard(background = HandbookColors.CardLight) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("Retrieved ${src.retrievedDate}", fontFamily = IbmPlexMonoFont, fontSize = 10.sp, color = HandbookColors.InkSubtle)
                                StatusTag("reuse: ${src.reuseStatus}", reviewStatusTone(src.reuseStatus))
                            }
                            Text(src.name, style = MaterialTheme.typography.titleLarge)
                            Text(src.publisher, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                            Text("Coverage: ${src.coverage}", style = MaterialTheme.typography.bodySmall, color = HandbookColors.Ink)
                            Text("Reuse terms: ${src.reuseNotes}", style = MaterialTheme.typography.bodySmall, color = HandbookColors.InkMuted)
                            Text("Caveat: ${src.biggestCaveat}", style = MaterialTheme.typography.bodySmall, color = HandbookColors.Terracotta)
                            HorizontalDivider(color = HandbookColors.Rule)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                src.urls.forEach { url ->
                                    val host = runCatching { Uri.parse(url).host ?: url }.getOrDefault(url)
                                    Row(
                                        modifier = Modifier
                                            .clickable {
                                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                                            }
                                            .padding(vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(host, fontFamily = IbmPlexMonoFont, fontSize = 11.sp, color = HandbookColors.Forest)
                                        Icon(Icons.Filled.OpenInNew, contentDescription = "Open $host", tint = HandbookColors.Forest, modifier = Modifier.size(12.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private object PublicSansFontTextStyle {
    val fontFamily = com.example.ui.theme.PublicSansFont
}
