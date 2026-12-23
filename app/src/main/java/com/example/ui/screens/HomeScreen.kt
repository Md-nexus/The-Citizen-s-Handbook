package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Scale
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CorpusPackMeta
import com.example.data.HandbookSeed
import com.example.data.NavSection
import com.example.data.QuickRightsCard
import com.example.ui.components.NoticeBanner
import com.example.ui.components.StatusTag
import com.example.ui.components.TagTone
import com.example.ui.theme.HandbookColors
import com.example.ui.theme.IbmPlexMonoFont

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    quickCards: List<QuickRightsCard>,
    corpusMeta: CorpusPackMeta,
    validFixtureCount: Int,
    userRecordCount: Int,
    statuteCount: Int,
    provisionCount: Int,
    recordingCount: Int,
    onNavigate: (NavSection, String?, String?) -> Unit
) {
    var question by remember { mutableStateOf("") }
    val savedCards = remember(quickCards) { quickCards.filter { it.saved }.take(3) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        // Hero section
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                StatusTag("Corpus ${corpusMeta.version}", TagTone.FOREST)
                StatusTag("Channel: ${corpusMeta.channel}", TagTone.TERRACOTTA)
                StatusTag("Offline-first · No account", TagTone.NEUTRAL)
            }

            Text(
                text = "Know your rights. Understand the law. Protect yourself.",
                style = MaterialTheme.typography.displaySmall,
                color = HandbookColors.Ink
            )

            Text(
                text = "An independent, offline-first Nigerian civic-rights handbook. Every answer in this development build stays clearly labelled unverified until reviewed by qualified Nigerian legal practitioners.",
                style = MaterialTheme.typography.bodyLarge,
                color = HandbookColors.InkMuted
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Primary Emergency CTA
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(HandbookColors.Terracotta)
                    .clickable { onNavigate(NavSection.EMERGENCY, null, null) }
                    .padding(horizontal = 18.dp, vertical = 16.dp)
                    .testTag("home_emergency_button"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Warning,
                        contentDescription = null,
                        tint = HandbookColors.Paper,
                        modifier = Modifier.size(22.dp)
                    )
                    Column {
                        Text(
                            text = "Emergency Mode",
                            style = MaterialTheme.typography.titleMedium,
                            fontSize = 16.sp,
                            color = HandbookColors.Paper
                        )
                        Text(
                            text = "Large text · Calm wording · One-screen layout",
                            style = MaterialTheme.typography.bodySmall,
                            color = HandbookColors.Paper.copy(alpha = 0.85f)
                        )
                    }
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "Open Emergency Mode",
                    tint = HandbookColors.Paper,
                    modifier = Modifier.size(18.dp)
                )
            }

            // Secondary Rights Recorder CTA
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(HandbookColors.Limestone)
                    .border(BorderStroke(1.dp, HandbookColors.Ink.copy(alpha = 0.2f)))
                    .clickable { onNavigate(NavSection.RECORDER, null, null) }
                    .padding(horizontal = 18.dp, vertical = 14.dp)
                    .testTag("home_recorder_button"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Mic,
                        contentDescription = null,
                        tint = HandbookColors.Forest,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Rights Recorder ($recordingCount local)",
                        style = MaterialTheme.typography.titleMedium,
                        fontSize = 14.sp,
                        color = HandbookColors.Ink
                    )
                }
                Text(
                    text = "SHA-256",
                    fontFamily = IbmPlexMonoFont,
                    fontSize = 11.sp,
                    color = HandbookColors.InkMuted
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Ask the Law search bar
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "ASK A RIGHTS QUESTION (LOCAL PIPELINE — NOTHING LEAVES DEVICE)",
                    fontFamily = IbmPlexMonoFont,
                    fontSize = 10.sp,
                    color = HandbookColors.InkMuted,
                    letterSpacing = 0.4.sp
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(HandbookColors.White)
                        .border(1.dp, HandbookColors.Ink.copy(alpha = 0.25f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = null,
                            tint = HandbookColors.InkSubtle,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Box(modifier = Modifier.weight(1f)) {
                            if (question.isEmpty()) {
                                Text(
                                    text = "e.g., Can an officer search my phone at a police stop?",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = HandbookColors.InkSubtle
                                )
                            }
                            BasicTextField(
                                value = question,
                                onValueChange = { question = it },
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodyMedium.copy(color = HandbookColors.Ink),
                                cursorBrush = SolidColor(HandbookColors.Forest),
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                keyboardActions = KeyboardActions(
                                    onSearch = {
                                        onNavigate(NavSection.ASK, question.trim().ifEmpty { null }, null)
                                    }
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("home_ask_input")
                            )
                        }
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(HandbookColors.Forest)
                            .clickable {
                                onNavigate(NavSection.ASK, question.trim().ifEmpty { null }, null)
                            }
                            .padding(vertical = 13.dp)
                            .testTag("home_ask_submit"),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Ask the Law",
                            style = MaterialTheme.typography.titleMedium,
                            fontSize = 14.sp,
                            color = HandbookColors.Paper
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = HandbookColors.Paper,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            HorizontalDivider(color = HandbookColors.Rule, modifier = Modifier.padding(top = 8.dp))
        }

        // Common Encounter Shortcuts
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    text = "Common Encounter Shortcuts",
                    style = MaterialTheme.typography.headlineSmall
                )
                Text(
                    text = "UNVERIFIED",
                    fontFamily = IbmPlexMonoFont,
                    fontSize = 10.sp,
                    color = HandbookColors.Terracotta
                )
            }
            HorizontalDivider(color = HandbookColors.Rule)

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HandbookSeed.EMERGENCY_TEMPLATES.forEach { tpl ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth(0.48f)
                            .background(HandbookColors.CardLight)
                            .border(1.dp, HandbookColors.Rule)
                            .clickable { onNavigate(NavSection.EMERGENCY, null, tpl.id) }
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = tpl.jurisdiction,
                                fontFamily = IbmPlexMonoFont,
                                fontSize = 10.sp,
                                color = HandbookColors.InkSubtle
                            )
                            Text(
                                text = tpl.shortLabel,
                                style = MaterialTheme.typography.titleMedium,
                                color = HandbookColors.Ink
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Open view",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium,
                                color = HandbookColors.Forest
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = HandbookColors.Forest,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                }
            }
        }

        // Saved Quick Rights Cards
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Bookmark,
                        contentDescription = null,
                        tint = HandbookColors.Forest,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Saved Quick Rights Cards",
                        style = MaterialTheme.typography.headlineSmall
                    )
                }
                Text(
                    text = "Manage deck →",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = HandbookColors.Forest,
                    modifier = Modifier
                        .clickable { onNavigate(NavSection.PRACTICE, null, null) }
                        .padding(vertical = 8.dp, horizontal = 4.dp)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(HandbookColors.CardLight)
                    .border(1.dp, HandbookColors.Rule)
            ) {
                if (savedCards.isEmpty()) {
                    Text(
                        text = "No cards saved yet. Bookmark cards in Rights Practice for offline recall.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = HandbookColors.InkMuted,
                        modifier = Modifier.padding(16.dp)
                    )
                } else {
                    savedCards.forEachIndexed { idx, card ->
                        if (idx > 0) HorizontalDivider(color = HandbookColors.Rule)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = card.topic,
                                    style = MaterialTheme.typography.titleMedium,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = card.jurisdiction,
                                    fontFamily = IbmPlexMonoFont,
                                    fontSize = 10.sp,
                                    color = HandbookColors.InkSubtle
                                )
                            }
                            Text(
                                text = card.shortPosition,
                                style = MaterialTheme.typography.bodySmall,
                                color = HandbookColors.InkMuted
                            )
                            Text(
                                text = card.sourceLabel,
                                fontFamily = IbmPlexMonoFont,
                                fontSize = 10.sp,
                                color = HandbookColors.InkSubtle
                            )
                        }
                    }
                }
            }
        }

        // Handbook Modules
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "Handbook Modules",
                style = MaterialTheme.typography.headlineSmall
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(HandbookColors.CardLight)
                    .border(1.dp, HandbookColors.Rule)
            ) {
                ModuleRow(
                    icon = Icons.Filled.Shield,
                    iconTint = HandbookColors.Forest,
                    title = "Know Your Rights & Agencies",
                    subtitle = "7 separate Nigerian enforcement agency profiles",
                    onClick = { onNavigate(NavSection.RIGHTS, null, null) }
                )
                HorizontalDivider(color = HandbookColors.Rule)
                ModuleRow(
                    icon = Icons.Filled.Book,
                    iconTint = HandbookColors.Forest,
                    title = "Legal Library & Schema Validator",
                    subtitle = "$statuteCount statutes · $provisionCount provisions (unverified) · ${validFixtureCount + userRecordCount} fixtures/drafts",
                    onClick = { onNavigate(NavSection.LIBRARY, null, null) }
                )
                HorizontalDivider(color = HandbookColors.Rule)
                ModuleRow(
                    icon = Icons.Filled.Scale,
                    iconTint = HandbookColors.Forest,
                    title = "Rights Practice Simulations",
                    subtitle = "Prepare calmly before an encounter happens",
                    onClick = { onNavigate(NavSection.PRACTICE, null, null) }
                )
                HorizontalDivider(color = HandbookColors.Rule)
                ModuleRow(
                    icon = Icons.Filled.HelpOutline,
                    iconTint = HandbookColors.Terracotta,
                    title = "Get Help & Complaint Drafts",
                    subtitle = "NHRC, Legal Aid Council, PSC & draft builder",
                    onClick = { onNavigate(NavSection.HELP, null, null) }
                )
            }

            NoticeBanner(
                text = "Verification status: ${corpusMeta.lastVerificationDate ?: "No records approved for production yet."} All legal content in this build stays unverified per decision D-086. Not legal advice.",
                tone = TagTone.NEUTRAL
            )
        }
    }
}

@Composable
private fun ModuleRow(
    icon: ImageVector,
    iconTint: androidx.compose.ui.graphics.Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(20.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(text = title, style = MaterialTheme.typography.titleMedium, fontSize = 14.sp)
                Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = HandbookColors.InkMuted)
            }
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
            contentDescription = "Open $title",
            tint = HandbookColors.InkSubtle,
            modifier = Modifier.size(16.dp)
        )
    }
}
