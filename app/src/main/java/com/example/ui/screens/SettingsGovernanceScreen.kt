package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import com.example.data.AccessibilityPrefs
import com.example.data.CorpusPackMeta
import com.example.data.HandbookSeed
import com.example.ui.components.EditorialCard
import com.example.ui.components.EditorialTabRow
import com.example.ui.components.NoticeBanner
import com.example.ui.components.ScreenHeader
import com.example.ui.components.StatusTag
import com.example.ui.components.TagTone
import com.example.ui.components.reviewStatusTone
import com.example.ui.theme.HandbookColors
import com.example.ui.theme.IbmPlexMonoFont

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsGovernanceScreen(
    prefs: AccessibilityPrefs,
    corpusMeta: CorpusPackMeta,
    packMessage: String?,
    onUpdatePrefs: ((AccessibilityPrefs) -> AccessibilityPrefs) -> Unit,
    onExportPack: () -> Unit,
    onVerifyPackUri: (android.net.Uri) -> Unit
) {
    var tab by remember { mutableStateOf("research") }

    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) onVerifyPackUri(uri)
    }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        ScreenHeader(
            tags = listOf(
                "Corpus ${corpusMeta.version}" to TagTone.FOREST,
                "Channel: ${corpusMeta.channel}" to TagTone.TERRACOTTA,
                "Apache-2.0 / CC BY 4.0 (D-083)" to TagTone.NEUTRAL
            ),
            title = "Settings, Offline Packs & Governance",
            description = "Inspect the live Research Register, Decisions Register, and Task Registry, verify corpus pack integrity hashes, and adjust accessibility settings."
        )

        EditorialTabRow(
            tabs = listOf(
                "research" to "Research (${HandbookSeed.RESEARCH_REGISTER.size})",
                "decisions" to "Decisions (${HandbookSeed.KEY_DECISIONS.size})",
                "tasks" to "Tasks (${HandbookSeed.TASK_REGISTRY.size})",
                "settings" to "Settings & Packs"
            ),
            activeId = tab,
            onSelect = { tab = it }
        )

        when (tab) {
            "research" -> {
                NoticeBanner(
                    text = "From RESEARCH_REGISTER.md (T-002). All ten legal research questions remain unresearched; this register is not a source of law.",
                    tone = TagTone.TERRACOTTA
                )
                Column(modifier = Modifier.border(1.dp, HandbookColors.Rule)) {
                    HandbookSeed.RESEARCH_REGISTER.forEachIndexed { idx, rq ->
                        if (idx > 0) HorizontalDivider(color = HandbookColors.Rule)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(HandbookColors.White)
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                                Text(
                                    text = "${rq.id}  ${rq.title}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontSize = 14.sp,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                StatusTag(rq.status, TagTone.NEUTRAL)
                            }
                            Text(rq.question, style = MaterialTheme.typography.bodySmall, color = HandbookColors.InkMuted)
                            Text("Next: ${rq.nextStep}", style = MaterialTheme.typography.bodySmall, color = HandbookColors.InkSubtle)
                        }
                    }
                }
            }

            "decisions" -> {
                Column(modifier = Modifier.border(1.dp, HandbookColors.Rule)) {
                    HandbookSeed.KEY_DECISIONS.forEachIndexed { idx, d ->
                        if (idx > 0) HorizontalDivider(color = HandbookColors.Rule)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(HandbookColors.White)
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                                Text(
                                    text = "${d.id}  ${d.title}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontSize = 14.sp,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                StatusTag(d.status, reviewStatusTone(d.status))
                            }
                            Text(d.summary, style = MaterialTheme.typography.bodySmall, color = HandbookColors.InkMuted)
                        }
                    }
                }
            }

            "tasks" -> {
                Column(modifier = Modifier.border(1.dp, HandbookColors.Rule)) {
                    HandbookSeed.TASK_REGISTRY.forEachIndexed { idx, t ->
                        if (idx > 0) HorizontalDivider(color = HandbookColors.Rule)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(HandbookColors.White)
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                                Text(
                                    text = "${t.id}  ${t.title}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontSize = 14.sp,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                StatusTag(t.status, reviewStatusTone(t.status))
                            }
                            Text("${t.owner} · ${t.note}", style = MaterialTheme.typography.bodySmall, color = HandbookColors.InkMuted)
                        }
                    }
                }
            }

            "settings" -> {
                EditorialCard {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Filled.Visibility, contentDescription = null, tint = HandbookColors.Forest, modifier = Modifier.size(18.dp))
                            Text("Accessibility & Privacy", style = MaterialTheme.typography.titleLarge)
                        }
                        PrefRow(
                            label = "Larger reading text across handbook",
                            checked = prefs.largeText,
                            onCheckedChange = { checked -> onUpdatePrefs { it.copy(largeText = checked) } }
                        )
                        PrefRow(
                            label = "Higher contrast borders & ink",
                            checked = prefs.highContrast,
                            onCheckedChange = { checked -> onUpdatePrefs { it.copy(highContrast = checked) } }
                        )
                        PrefRow(
                            label = "Discreet header title (“Reference Notes”)",
                            checked = prefs.discreetTitle,
                            onCheckedChange = { checked -> onUpdatePrefs { it.copy(discreetTitle = checked) } }
                        )
                        HorizontalDivider(color = HandbookColors.Rule)
                        Text(
                            text = "Zero analytics, zero ads, zero network permission declared in AndroidManifest.xml. All user records stay strictly on this device.",
                            style = MaterialTheme.typography.bodySmall,
                            color = HandbookColors.InkSubtle
                        )
                    }
                }

                EditorialCard(background = HandbookColors.CardLight) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Filled.Shield, contentDescription = null, tint = HandbookColors.Forest, modifier = Modifier.size(18.dp))
                            Text("Offline Pack Integrity", style = MaterialTheme.typography.titleLarge)
                        }
                        Text("Version: ${corpusMeta.version}", fontFamily = IbmPlexMonoFont, fontSize = 11.sp)
                        Text("Channel: ${corpusMeta.channel}", fontFamily = IbmPlexMonoFont, fontSize = 11.sp)
                        Text("Contains unverified content: ${corpusMeta.containsUnverifiedContent}", fontFamily = IbmPlexMonoFont, fontSize = 11.sp)
                        Text("Last legal verification: ${corpusMeta.lastVerificationDate ?: "None yet (Phase 0 dev build)"}", style = MaterialTheme.typography.bodySmall, color = HandbookColors.InkMuted)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier
                                    .background(HandbookColors.Forest)
                                    .clickable { onExportPack() }
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Filled.Download, contentDescription = null, tint = HandbookColors.Paper, modifier = Modifier.size(16.dp))
                                Text("Export pack manifest", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = HandbookColors.Paper)
                            }
                            Row(
                                modifier = Modifier
                                    .border(1.dp, HandbookColors.Forest.copy(alpha = 0.4f))
                                    .clickable { importLauncher.launch(arrayOf("application/json", "*/*")) }
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Filled.UploadFile, contentDescription = null, tint = HandbookColors.Forest, modifier = Modifier.size(16.dp))
                                Text("Verify imported JSON", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = HandbookColors.Forest)
                            }
                        }
                        if (packMessage != null) {
                            NoticeBanner(packMessage, TagTone.NEUTRAL)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PrefRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = HandbookColors.Paper,
                checkedTrackColor = HandbookColors.Forest
            )
        )
    }
}
