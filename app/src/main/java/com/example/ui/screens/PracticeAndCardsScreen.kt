package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.HandbookSeed
import com.example.data.QuickRightsCard
import com.example.ui.components.EditorialCard
import com.example.ui.components.EditorialTabRow
import com.example.ui.components.ScreenHeader
import com.example.ui.components.StatusTag
import com.example.ui.components.TagTone
import com.example.ui.components.reviewStatusTone
import com.example.ui.theme.FrauncesFont
import com.example.ui.theme.HandbookColors
import com.example.ui.theme.IbmPlexMonoFont

@Composable
fun PracticeAndCardsScreen(
    quickCards: List<QuickRightsCard>,
    onToggleSave: (String) -> Unit,
    onAddCard: (String, String, String, String) -> Unit,
    onDeleteCard: (String) -> Unit
) {
    var tab by remember { mutableStateOf("practice") }
    var activeScenarioId by remember { mutableStateOf(HandbookSeed.PRACTICE_SCENARIOS.first().id) }
    var selectedChoiceId by remember { mutableStateOf<String?>(null) }

    var newTopic by remember { mutableStateOf("") }
    var newPosition by remember { mutableStateOf("") }
    var newSource by remember { mutableStateOf("") }
    var newJurisdiction by remember { mutableStateOf("NG") }

    val scenario = HandbookSeed.PRACTICE_SCENARIOS.find { it.id == activeScenarioId }
        ?: HandbookSeed.PRACTICE_SCENARIOS.first()
    val selectedChoice = scenario.choices.find { it.id == selectedChoiceId }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        ScreenHeader(
            tags = listOf(
                "Pre-encounter preparedness (§14)" to TagTone.FOREST,
                "Unverified dev simulations" to TagTone.TERRACOTTA
            ),
            title = "Rights Practice & Quick Rights Cards",
            description = "Practise calm, safe responses before an encounter happens and save concise study cards for offline reference."
        )

        EditorialTabRow(
            tabs = listOf(
                "practice" to "Scenarios (${HandbookSeed.PRACTICE_SCENARIOS.size})",
                "cards" to "Quick Cards (${quickCards.size})"
            ),
            activeId = tab,
            onSelect = { tab = it }
        )

        if (tab == "practice") {
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HandbookSeed.PRACTICE_SCENARIOS.forEach { s ->
                    val active = s.id == scenario.id
                    Column(
                        modifier = Modifier
                            .background(if (active) HandbookColors.Forest else HandbookColors.CardLight)
                            .border(1.dp, if (active) HandbookColors.Forest else HandbookColors.Rule)
                            .clickable {
                                activeScenarioId = s.id
                                selectedChoiceId = null
                            }
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Text(s.agencyId.uppercase(), fontFamily = IbmPlexMonoFont, fontSize = 9.sp, color = if (active) HandbookColors.EmergencyMint else HandbookColors.InkSubtle)
                        Text(s.title, style = MaterialTheme.typography.titleMedium, fontSize = 13.sp, color = if (active) HandbookColors.Paper else HandbookColors.Ink)
                    }
                }
            }

            EditorialCard(borderColor = HandbookColors.Ink.copy(alpha = 0.2f)) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                        Text(scenario.title, style = MaterialTheme.typography.headlineSmall, modifier = Modifier.weight(1f))
                        Spacer(modifier = Modifier.width(6.dp))
                        StatusTag(scenario.reviewStatus, reviewStatusTone(scenario.reviewStatus))
                    }
                    HorizontalDivider(color = HandbookColors.Rule)
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("SITUATION", fontFamily = IbmPlexMonoFont, fontSize = 10.sp, color = HandbookColors.InkSubtle)
                        Text(scenario.situation, style = MaterialTheme.typography.bodyLarge)
                    }
                    Text(scenario.prompt, style = MaterialTheme.typography.titleMedium, fontSize = 14.sp)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        scenario.choices.forEach { ch ->
                            val chosen = ch.id == selectedChoiceId
                            val bg = when {
                                chosen && ch.outcome == "recommended" -> HandbookColors.ForestSoft
                                chosen -> HandbookColors.TerracottaSoft
                                else -> HandbookColors.CardLight
                            }
                            val border = when {
                                chosen && ch.outcome == "recommended" -> HandbookColors.Forest
                                chosen -> HandbookColors.Terracotta
                                else -> HandbookColors.Rule
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(bg)
                                    .border(1.dp, border)
                                    .clickable { selectedChoiceId = ch.id }
                                    .padding(14.dp)
                            ) {
                                Text(ch.label, style = MaterialTheme.typography.bodyMedium, color = HandbookColors.Ink)
                            }
                        }
                    }

                    if (selectedChoice != null) {
                        val ok = selectedChoice.outcome == "recommended"
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(if (ok) HandbookColors.ForestSoft else HandbookColors.TerracottaSoft)
                                .border(1.dp, if (ok) HandbookColors.Forest.copy(alpha = 0.4f) else HandbookColors.Terracotta.copy(alpha = 0.4f))
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = if (ok) HandbookColors.Forest else HandbookColors.Terracotta, modifier = Modifier.size(16.dp))
                                Text(
                                    text = when (selectedChoice.outcome) {
                                        "recommended" -> "SAFER, CALM APPROACH"
                                        "caution" -> "NEEDS JURISDICTIONAL CARE"
                                        else -> "HIGHER RISK — AVOID"
                                    },
                                    fontFamily = IbmPlexMonoFont,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (ok) HandbookColors.Forest else HandbookColors.Terracotta
                                )
                            }
                            Text(selectedChoice.feedback, style = MaterialTheme.typography.bodySmall, color = HandbookColors.Ink)
                            if (selectedChoice.suggestedWording != null) {
                                Text(
                                    text = "“${selectedChoice.suggestedWording}”",
                                    fontFamily = FrauncesFont,
                                    fontStyle = FontStyle.Italic,
                                    fontSize = 16.sp,
                                    color = HandbookColors.Ink
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = HandbookColors.Rule)
                    Text("Status note: ${scenario.legalPositionNote}", style = MaterialTheme.typography.bodySmall, color = HandbookColors.InkMuted)
                    Text("Research refs: ${scenario.researchRefs.joinToString(", ")}", fontFamily = IbmPlexMonoFont, fontSize = 10.sp, color = HandbookColors.InkSubtle)
                }
            }
        } else {
            quickCards.forEach { card ->
                EditorialCard {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                            Text(card.topic, style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                            IconButton(onClick = { onToggleSave(card.id) }) {
                                Icon(
                                    imageVector = if (card.saved) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                                    contentDescription = if (card.saved) "Saved to Home" else "Bookmark to Home",
                                    tint = if (card.saved) HandbookColors.Forest else HandbookColors.InkSubtle,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Text(card.shortPosition, style = MaterialTheme.typography.bodyMedium, color = HandbookColors.Ink)
                        Text(card.qualification, style = MaterialTheme.typography.bodySmall, color = HandbookColors.InkMuted)
                        HorizontalDivider(color = HandbookColors.Rule)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("${card.jurisdiction} · ${card.sourceLabel}", fontFamily = IbmPlexMonoFont, fontSize = 10.sp, color = HandbookColors.InkSubtle, modifier = Modifier.weight(1f))
                            if (card.isUserCreated) {
                                Row(
                                    modifier = Modifier.clickable { onDeleteCard(card.id) }.padding(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Filled.Delete, contentDescription = "Delete card", tint = HandbookColors.Terracotta, modifier = Modifier.size(14.dp))
                                    Text("Delete", fontSize = 11.sp, color = HandbookColors.Terracotta)
                                }
                            }
                        }
                    }
                }
            }

            EditorialCard(background = HandbookColors.CardLight) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Filled.Add, contentDescription = null, tint = HandbookColors.Forest, modifier = Modifier.size(18.dp))
                        Text("Create Offline Study Card", style = MaterialTheme.typography.titleLarge)
                    }
                    EditorialField(newTopic, { newTopic = it }, "Topic title")
                    EditorialField(newJurisdiction, { newJurisdiction = it }, "NG or NG-LA")
                    EditorialField(newPosition, { newPosition = it }, "Concise summary or reminder…", minHeight = 64)
                    EditorialField(newSource, { newSource = it }, "Source citation / URL (optional)")
                    Box(
                        modifier = Modifier
                            .background(HandbookColors.Forest)
                            .clickable {
                                if (newTopic.isNotBlank() && newPosition.isNotBlank()) {
                                    onAddCard(newTopic, newPosition, newSource, newJurisdiction)
                                    newTopic = ""
                                    newPosition = ""
                                    newSource = ""
                                }
                            }
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        Text("Save card offline", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = HandbookColors.Paper)
                    }
                }
            }
        }
    }
}
