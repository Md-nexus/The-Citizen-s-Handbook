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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AskPipelineResult
import com.example.data.NavSection
import com.example.data.ResponseProfile
import com.example.ui.components.EditorialCard
import com.example.ui.components.ScreenHeader
import com.example.ui.components.StatusTag
import com.example.ui.components.TagTone
import com.example.ui.components.reviewStatusTone
import com.example.ui.theme.FrauncesFont
import com.example.ui.theme.HandbookColors
import com.example.ui.theme.IbmPlexMonoFont

private val SAMPLE_QUESTIONS = listOf(
    "Can an officer search or unlock my phone at a police stop?",
    "Can VIO impound my vehicle in my state?",
    "Do Miranda rights and probable cause apply in Nigeria?",
    "Can I record a police officer and does SHA-256 prove admissibility?",
    "What happens if I am asked for money at a checkpoint?",
    "Which primary sources hold Nigerian judgments and what are NigeriaLII terms?"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AskTheLawScreen(
    initialQuery: String?,
    result: AskPipelineResult?,
    onRunQuery: (String) -> Unit,
    onNavigate: (NavSection, String?, String?) -> Unit
) {
    var query by remember { mutableStateOf(initialQuery.orEmpty()) }
    var profile by remember { mutableStateOf(ResponseProfile.STANDARD) }
    var showExceptions by remember { mutableStateOf(false) }

    LaunchedEffect(initialQuery) {
        if (!initialQuery.isNullOrBlank()) {
            query = initialQuery
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        ScreenHeader(
            tags = listOf(
                "Local Deterministic Pipeline (§8.1)" to TagTone.FOREST,
                "Zero LLM hallucination" to TagTone.INK,
                "Unverified dev corpus" to TagTone.TERRACOTTA
            ),
            title = "Ask the Law",
            description = "Enter a plain-language question. The offline pipeline classifies agency, action, and jurisdiction, blocks foreign legal doctrines (D-011), retrieves only stored local records, and attaches zero invented citations (D-039)."
        )

        // Query input box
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
                    if (query.isEmpty()) {
                        Text(
                            text = "Ask about a police stop, phone search, VIO check, or recording…",
                            style = MaterialTheme.typography.bodyMedium,
                            color = HandbookColors.InkSubtle
                        )
                    }
                    BasicTextField(
                        value = query,
                        onValueChange = { query = it },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyMedium.copy(color = HandbookColors.Ink),
                        cursorBrush = SolidColor(HandbookColors.Forest),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = {
                            if (query.isNotBlank()) {
                                showExceptions = false
                                onRunQuery(query.trim())
                            }
                        }),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ask_query_input")
                    )
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(HandbookColors.Forest)
                    .clickable {
                        if (query.isNotBlank()) {
                            showExceptions = false
                            onRunQuery(query.trim())
                        }
                    }
                    .padding(vertical = 13.dp)
                    .testTag("ask_run_pipeline"),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Run pipeline", style = MaterialTheme.typography.titleMedium, fontSize = 14.sp, color = HandbookColors.Paper)
                Spacer(modifier = Modifier.width(8.dp))
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = HandbookColors.Paper, modifier = Modifier.size(16.dp))
            }
        }

        // Response profile selector
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "RESPONSE PROFILE:",
                fontFamily = IbmPlexMonoFont,
                fontSize = 10.sp,
                color = HandbookColors.InkSubtle,
                modifier = Modifier.padding(top = 10.dp, end = 4.dp)
            )
            ResponseProfile.entries.forEach { p ->
                val active = p == profile
                Box(
                    modifier = Modifier
                        .background(if (active) HandbookColors.Forest else HandbookColors.CardLight)
                        .border(1.dp, if (active) HandbookColors.Forest else HandbookColors.Rule)
                        .clickable { profile = p }
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = p.label,
                        fontFamily = IbmPlexMonoFont,
                        fontSize = 11.sp,
                        color = if (active) HandbookColors.Paper else HandbookColors.InkMuted
                    )
                }
            }
        }

        // Sample questions
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "TEST THE GUARDRAILS WITH A SAMPLE QUESTION",
                fontFamily = IbmPlexMonoFont,
                fontSize = 10.sp,
                color = HandbookColors.InkSubtle
            )
            SAMPLE_QUESTIONS.forEach { q ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(HandbookColors.CardLight)
                        .border(1.dp, HandbookColors.Rule)
                        .clickable {
                            query = q
                            showExceptions = false
                            onRunQuery(q)
                        }
                        .padding(12.dp)
                ) {
                    Text(text = q, style = MaterialTheme.typography.bodySmall, color = HandbookColors.Ink)
                }
            }
        }

        // Result card + Pipeline trace
        if (result != null) {
            if (result.foreignTermsDetected.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(HandbookColors.TerracottaSoft)
                        .border(1.dp, HandbookColors.Terracotta.copy(alpha = 0.4f))
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Filled.Warning, contentDescription = null, tint = HandbookColors.Terracotta, modifier = Modifier.size(20.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Foreign legal standard blocked (D-011)",
                            style = MaterialTheme.typography.titleMedium,
                            fontSize = 14.sp,
                            color = HandbookColors.Terracotta
                        )
                        Text(
                            text = "Detected: ${result.foreignTermsDetected.joinToString(", ")}. Foreign rules are never presented as Nigerian law unless independently established by a verified Nigerian authority.",
                            style = MaterialTheme.typography.bodySmall,
                            color = HandbookColors.Ink
                        )
                    }
                }
            }

            EditorialCard(borderColor = HandbookColors.Ink.copy(alpha = 0.2f)) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        StatusTag(result.directAnswerLabel, TagTone.TERRACOTTA)
                        StatusTag("Corpus ${result.corpusVersion}", TagTone.NEUTRAL)
                    }

                    if (result.matchedTemplateId != null) {
                        Text(
                            text = "Open in Emergency Mode →",
                            fontFamily = IbmPlexMonoFont,
                            fontSize = 11.sp,
                            color = HandbookColors.Terracotta,
                            modifier = Modifier
                                .clickable { onNavigate(NavSection.EMERGENCY, null, result.matchedTemplateId) }
                                .padding(vertical = 4.dp)
                        )
                    }

                    Text(
                        text = result.directAnswer,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontSize = if (profile == ResponseProfile.EMERGENCY) 18.sp else 15.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        color = HandbookColors.Ink
                    )

                    HorizontalDivider(color = HandbookColors.Rule)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        MetaLine("AGENCY", result.detectedAgency)
                        MetaLine("ACTION", result.detectedAction)
                        MetaLine("JURISDICTION", result.detectedJurisdiction)
                    }
                    HorizontalDivider(color = HandbookColors.Rule)

                    // Steps
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "WHAT TO DO",
                            fontFamily = IbmPlexMonoFont,
                            fontSize = 11.sp,
                            color = HandbookColors.Forest
                        )
                        result.steps.forEachIndexed { i, step ->
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Top) {
                                Box(
                                    modifier = Modifier
                                        .size(20.dp)
                                        .background(HandbookColors.ForestSoft),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${i + 1}",
                                        fontFamily = IbmPlexMonoFont,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = HandbookColors.Forest
                                    )
                                }
                                Text(text = step, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                            }
                        }
                    }

                    // Suggested wording
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(HandbookColors.Forest.copy(alpha = 0.05f))
                            .padding(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .width(3.dp)
                                .height(48.dp)
                                .background(HandbookColors.Forest)
                        )
                        Column(
                            modifier = Modifier.padding(start = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "SUGGESTED CALM WORDING",
                                fontFamily = IbmPlexMonoFont,
                                fontSize = 10.sp,
                                color = HandbookColors.Forest
                            )
                            Text(
                                text = "“${result.whatToSay}”",
                                fontFamily = FrauncesFont,
                                fontStyle = FontStyle.Italic,
                                fontSize = 16.sp,
                                color = HandbookColors.Ink
                            )
                        }
                    }

                    // Missing facts
                    if (result.missingFacts.isNotEmpty() && profile != ResponseProfile.EMERGENCY) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(HandbookColors.Limestone)
                                .border(1.dp, HandbookColors.Rule)
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "MISSING FACTS TO CLARIFY",
                                fontFamily = IbmPlexMonoFont,
                                fontSize = 10.sp,
                                color = HandbookColors.InkMuted
                            )
                            result.missingFacts.forEach { m ->
                                Text(text = "• $m", style = MaterialTheme.typography.bodySmall, color = HandbookColors.Ink)
                            }
                        }
                    }

                    // Stored references
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "STORED REFERENCES MATCHED (${result.authorities.size})",
                            fontFamily = IbmPlexMonoFont,
                            fontSize = 11.sp,
                            color = HandbookColors.InkMuted
                        )
                        if (result.authorities.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(HandbookColors.CardLight)
                                    .border(1.dp, HandbookColors.Rule)
                                    .padding(12.dp)
                            ) {
                                Text(
                                    text = "No matching records in local store. Per D-039, no citations are invented.",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        } else {
                            Column(modifier = Modifier.border(1.dp, HandbookColors.Rule)) {
                                result.authorities.forEachIndexed { idx, auth ->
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
                                                text = auth.title,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontSize = 13.sp,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            StatusTag(auth.reviewStatus, reviewStatusTone(auth.reviewStatus))
                                        }
                                        Text(
                                            text = auth.subtitle,
                                            fontFamily = IbmPlexMonoFont,
                                            fontSize = 10.sp,
                                            color = HandbookColors.InkSubtle
                                        )
                                        Text(
                                            text = auth.snippet,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = HandbookColors.InkMuted
                                        )
                                        Text(
                                            text = "Open source view →",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.Medium,
                                            color = HandbookColors.Forest,
                                            modifier = Modifier
                                                .clickable { onNavigate(auth.targetSection, null, null) }
                                                .padding(vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Exceptions
                    Column(modifier = Modifier.border(1.dp, HandbookColors.Rule)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showExceptions = !showExceptions }
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "EXCEPTIONS & QUALIFICATIONS (${result.exceptions.size})",
                                fontFamily = IbmPlexMonoFont,
                                fontSize = 10.sp,
                                color = HandbookColors.InkMuted
                            )
                            Icon(
                                imageVector = if (showExceptions || profile == ResponseProfile.RESEARCH) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                contentDescription = "Toggle exceptions",
                                tint = HandbookColors.InkMuted,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        if (showExceptions || profile == ResponseProfile.RESEARCH) {
                            HorizontalDivider(color = HandbookColors.Rule)
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                result.exceptions.forEach { ex ->
                                    Text(text = "• $ex", style = MaterialTheme.typography.bodySmall, color = HandbookColors.InkMuted)
                                }
                            }
                        }
                    }

                    // Safety notice
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(HandbookColors.TerracottaSoft)
                            .border(1.dp, HandbookColors.Terracotta.copy(alpha = 0.25f))
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(Icons.Filled.Shield, contentDescription = null, tint = HandbookColors.Terracotta, modifier = Modifier.size(16.dp))
                        Text(
                            text = "Safety: ${result.safetyNote}",
                            style = MaterialTheme.typography.bodySmall,
                            color = HandbookColors.Terracotta
                        )
                    }
                }
            }

            // Pipeline execution trace
            EditorialCard(background = HandbookColors.CardLight) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Filled.Memory, contentDescription = null, tint = HandbookColors.Forest, modifier = Modifier.size(18.dp))
                        Text(
                            text = "PIPELINE EXECUTION TRACE",
                            fontFamily = IbmPlexMonoFont,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = HandbookColors.Ink
                        )
                    }
                    HorizontalDivider(color = HandbookColors.Rule)
                    result.trace.forEach { step ->
                        val bg = when (step.status) {
                            "ok" -> HandbookColors.ForestSoft
                            "warning" -> HandbookColors.TerracottaSoft
                            else -> HandbookColors.Limestone
                        }
                        val fg = when (step.status) {
                            "ok" -> HandbookColors.Forest
                            "warning" -> HandbookColors.Terracotta
                            else -> HandbookColors.Ink
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Top) {
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .background(bg)
                                    .border(1.dp, fg.copy(alpha = 0.35f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("${step.step}", fontFamily = IbmPlexMonoFont, fontSize = 10.sp, color = fg)
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp), modifier = Modifier.weight(1f)) {
                                Text(step.name, style = MaterialTheme.typography.titleMedium, fontSize = 13.sp)
                                Text(step.summary, style = MaterialTheme.typography.bodySmall, color = HandbookColors.InkMuted)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MetaLine(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, fontFamily = IbmPlexMonoFont, fontSize = 10.sp, color = HandbookColors.InkSubtle)
        Spacer(modifier = Modifier.width(8.dp))
        Text(value, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium, color = HandbookColors.Ink)
    }
}
