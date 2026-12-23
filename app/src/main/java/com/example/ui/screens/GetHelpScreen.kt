package com.example.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ComplaintDraft
import com.example.data.HandbookSeed
import com.example.data.RecordingMetadata
import com.example.ui.components.EditorialCard
import com.example.ui.components.NoticeBanner
import com.example.ui.components.ScreenHeader
import com.example.ui.components.StatusTag
import com.example.ui.components.TagTone
import com.example.ui.theme.HandbookColors
import com.example.ui.theme.IbmPlexMonoFont

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GetHelpScreen(
    recordings: List<RecordingMetadata>,
    drafts: List<ComplaintDraft>,
    onAddDraft: (String, String, String, String, String, List<String>) -> Unit,
    onDeleteDraft: (String) -> Unit,
    onExportDraft: (ComplaintDraft) -> Unit
) {
    var orgId by remember { mutableStateOf(HandbookSeed.HELP_ORGANISATIONS.first().id) }
    var subject by remember { mutableStateOf("") }
    var incidentDate by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var summary by remember { mutableStateOf("") }
    var selectedHashes by remember { mutableStateOf<Set<String>>(emptySet()) }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        ScreenHeader(
            tags = listOf(
                "Redress directory (§15)" to TagTone.FOREST,
                "No invented contact details" to TagTone.TERRACOTTA
            ),
            title = "Get Help & Complaint Drafts",
            description = "Organisations named in the Project Bible for oversight, human rights, and legal-aid referrals. Contact numbers and addresses remain intentionally blank until verified from official sources."
        )

        HandbookSeed.HELP_ORGANISATIONS.forEach { org ->
            EditorialCard(background = HandbookColors.CardLight) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(org.name, style = MaterialTheme.typography.titleLarge)
                            Text(org.scope, fontFamily = IbmPlexMonoFont, fontSize = 10.sp, color = HandbookColors.InkSubtle)
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        StatusTag(org.lastVerified, TagTone.NEUTRAL)
                    }
                    Text(org.mandate, style = MaterialTheme.typography.bodySmall, color = HandbookColors.Ink)
                    NoticeBanner(org.contactStatus, TagTone.TERRACOTTA)
                    Text("Typical info needed: ${org.requiredInfo.joinToString(", ")}.", style = MaterialTheme.typography.bodySmall, color = HandbookColors.InkMuted)
                }
            }
        }

        // Draft builder
        EditorialCard(borderColor = HandbookColors.Ink.copy(alpha = 0.2f)) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Filled.Description, contentDescription = null, tint = HandbookColors.Forest, modifier = Modifier.size(18.dp))
                    Text("Prepare Complaint Draft (Local Only)", style = MaterialTheme.typography.titleLarge)
                }
                Text("Preparation is NOT submission (§15). This tool never transmits complaints online.", style = MaterialTheme.typography.bodySmall, color = HandbookColors.Terracotta)

                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    HandbookSeed.HELP_ORGANISATIONS.forEach { org ->
                        val active = org.id == orgId
                        Box(
                            modifier = Modifier
                                .background(if (active) HandbookColors.Forest else HandbookColors.CardLight)
                                .border(1.dp, if (active) HandbookColors.Forest else HandbookColors.Rule)
                                .clickable { orgId = org.id }
                                .padding(horizontal = 10.dp, vertical = 8.dp)
                        ) {
                            Text(org.abbreviation, fontFamily = IbmPlexMonoFont, fontSize = 10.sp, color = if (active) HandbookColors.Paper else HandbookColors.InkMuted)
                        }
                    }
                }

                EditorialField(subject, { subject = it }, "Subject line")
                EditorialField(incidentDate, { incidentDate = it }, "Incident date (YYYY-MM-DD)")
                EditorialField(location, { location = it }, "State / location")
                EditorialField(summary, { summary = it }, "Calm, factual account of what occurred…", minHeight = 84)

                if (recordings.isNotEmpty()) {
                    Text("OPTIONALLY REFERENCE SHA-256 HASHES:", fontFamily = IbmPlexMonoFont, fontSize = 10.sp, color = HandbookColors.InkSubtle)
                    recordings.forEach { rec ->
                        val checked = rec.sha256 in selectedHashes
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable {
                                selectedHashes = if (checked) selectedHashes - rec.sha256 else selectedHashes + rec.sha256
                            }
                        ) {
                            Checkbox(
                                checked = checked,
                                onCheckedChange = null,
                                colors = CheckboxDefaults.colors(checkedColor = HandbookColors.Forest)
                            )
                            Text("${rec.title} (${rec.sha256.take(10)}…)", fontFamily = IbmPlexMonoFont, fontSize = 10.sp)
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .background(HandbookColors.Forest)
                        .clickable {
                            if (subject.isNotBlank() && summary.isNotBlank()) {
                                onAddDraft(orgId, subject, incidentDate, location, summary, selectedHashes.toList())
                                subject = ""
                                incidentDate = ""
                                location = ""
                                summary = ""
                                selectedHashes = emptySet()
                            }
                        }
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Text("Save draft locally", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = HandbookColors.Paper)
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Saved Local Drafts (${drafts.size})", style = MaterialTheme.typography.headlineSmall)
            if (drafts.isEmpty()) {
                EditorialCard(background = HandbookColors.CardLight) {
                    Text("No complaint drafts saved.", style = MaterialTheme.typography.bodySmall, color = HandbookColors.InkMuted)
                }
            } else {
                drafts.forEach { d ->
                    EditorialCard {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                                Text(d.subject, style = MaterialTheme.typography.titleMedium, fontSize = 14.sp, modifier = Modifier.weight(1f))
                                Spacer(modifier = Modifier.width(6.dp))
                                StatusTag("NOT SUBMITTED", TagTone.TERRACOTTA)
                            }
                            Text(d.summary, style = MaterialTheme.typography.bodySmall, color = HandbookColors.InkMuted)
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                Row(
                                    modifier = Modifier
                                        .border(1.dp, HandbookColors.Forest.copy(alpha = 0.4f))
                                        .clickable { onExportDraft(d) }
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Filled.Download, contentDescription = null, tint = HandbookColors.Forest, modifier = Modifier.size(14.dp))
                                    Text("Export .txt", fontSize = 12.sp, color = HandbookColors.Forest)
                                }
                                Row(
                                    modifier = Modifier
                                        .clickable { onDeleteDraft(d.id) }
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Filled.Delete, contentDescription = "Delete draft", tint = HandbookColors.Terracotta, modifier = Modifier.size(14.dp))
                                    Text("Delete", fontSize = 12.sp, color = HandbookColors.Terracotta)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
