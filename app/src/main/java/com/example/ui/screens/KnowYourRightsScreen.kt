package com.example.ui.screens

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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Shield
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
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.HandbookSeed
import com.example.data.NavSection
import com.example.ui.components.EditorialCard
import com.example.ui.components.EditorialTabRow
import com.example.ui.components.NoticeBanner
import com.example.ui.components.ScreenHeader
import com.example.ui.components.StatusTag
import com.example.ui.components.TagTone
import com.example.ui.components.reviewStatusTone
import com.example.ui.theme.FrauncesFont
import com.example.ui.theme.HandbookColors
import com.example.ui.theme.IbmPlexMonoFont

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun KnowYourRightsScreen(
    onNavigate: (NavSection, String?, String?) -> Unit
) {
    var tab by remember { mutableStateOf("agencies") }
    var selectedAgencyId by remember { mutableStateOf("npf") }

    val agency = HandbookSeed.AGENCY_PROFILES.find { it.id == selectedAgencyId }
        ?: HandbookSeed.AGENCY_PROFILES.first()

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        ScreenHeader(
            tags = listOf(
                "Agency-specific profiles (§11)" to TagTone.FOREST,
                "No generic police-powers rule" to TagTone.INK,
                "Pending legal verification" to TagTone.TERRACOTTA
            ),
            title = "Know Your Rights & Agency Guides",
            description = "Organised by practical action and enforcing agency — not only constitutional chapters (D-024). Each agency profile tracks its separate scope, federal vs. state jurisdiction, and open research questions."
        )

        EditorialTabRow(
            tabs = listOf(
                "agencies" to "Agencies (${HandbookSeed.AGENCY_PROFILES.size})",
                "topics" to "Rights Topics (${HandbookSeed.RIGHTS_TOPICS.size})"
            ),
            activeId = tab,
            onSelect = { tab = it }
        )

        if (tab == "agencies") {
            // Horizontal agency selector chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HandbookSeed.AGENCY_PROFILES.forEach { a ->
                    val active = a.id == agency.id
                    Column(
                        modifier = Modifier
                            .background(if (active) HandbookColors.Forest else HandbookColors.CardLight)
                            .border(1.dp, if (active) HandbookColors.Forest else HandbookColors.Rule)
                            .clickable { selectedAgencyId = a.id }
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = a.shortName,
                            style = MaterialTheme.typography.titleMedium,
                            fontSize = 13.sp,
                            color = if (active) HandbookColors.Paper else HandbookColors.Ink
                        )
                        Text(
                            text = a.level.uppercase(),
                            fontFamily = IbmPlexMonoFont,
                            fontSize = 9.sp,
                            color = if (active) HandbookColors.EmergencyMint else HandbookColors.InkSubtle
                        )
                    }
                }
            }

            EditorialCard(borderColor = HandbookColors.Ink.copy(alpha = 0.2f)) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Filled.Shield, contentDescription = null, tint = HandbookColors.Forest, modifier = Modifier.size(16.dp))
                                Text(
                                    text = agency.jurisdictionScope.uppercase(),
                                    fontFamily = IbmPlexMonoFont,
                                    fontSize = 10.sp,
                                    color = HandbookColors.Forest
                                )
                            }
                            Text(
                                text = agency.name,
                                style = MaterialTheme.typography.headlineMedium
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        StatusTag(agency.reviewStatus, reviewStatusTone(agency.reviewStatus))
                    }

                    HorizontalDivider(color = HandbookColors.Rule)
                    Text(text = agency.summary, style = MaterialTheme.typography.bodyMedium)
                    NoticeBanner(text = "Scope separation rule: ${agency.distinctPowersNote}", tone = TagTone.TERRACOTTA)

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(HandbookColors.CardLight)
                            .border(1.dp, HandbookColors.Rule)
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text("ENABLING LEGISLATION STATUS", fontFamily = IbmPlexMonoFont, fontSize = 10.sp, color = HandbookColors.InkSubtle)
                        Text(agency.enablingLawStatus, style = MaterialTheme.typography.bodySmall, color = HandbookColors.Ink)
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        agency.researchQuestionIds.forEach { rq ->
                            StatusTag(rq, TagTone.FOREST)
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("PRACTICAL THINGS TO CHECK CALMLY", fontFamily = IbmPlexMonoFont, fontSize = 11.sp, color = HandbookColors.Forest)
                        agency.whatYouCanCheck.forEach { item ->
                            Text("• $item", style = MaterialTheme.typography.bodyMedium)
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(HandbookColors.Forest.copy(alpha = 0.05f))
                            .padding(12.dp)
                    ) {
                        Box(modifier = Modifier.width(3.dp).height(48.dp).background(HandbookColors.Forest))
                        Column(modifier = Modifier.padding(start = 12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("SUGGESTED CALM WORDING (UNVERIFIED)", fontFamily = IbmPlexMonoFont, fontSize = 10.sp, color = HandbookColors.Forest)
                            Text("“${agency.suggestedWording}”", fontFamily = FrauncesFont, fontStyle = FontStyle.Italic, fontSize = 16.sp)
                        }
                    }

                    HorizontalDivider(color = HandbookColors.Rule)
                    Text("Safety: ${agency.safetyNote}", style = MaterialTheme.typography.bodySmall, color = HandbookColors.InkMuted)
                    Row(
                        modifier = Modifier
                            .clickable {
                                onNavigate(NavSection.ASK, "What legal standards apply to ${agency.name}?", null)
                            }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("Ask about ${agency.shortName}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, color = HandbookColors.Forest)
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = HandbookColors.Forest, modifier = Modifier.size(14.dp))
                    }
                }
            }
        } else {
            HandbookSeed.RIGHTS_TOPICS.forEach { topic ->
                EditorialCard(background = HandbookColors.CardLight) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(topic.category.uppercase(), fontFamily = IbmPlexMonoFont, fontSize = 10.sp, color = HandbookColors.InkSubtle)
                            StatusTag(topic.reviewStatus, reviewStatusTone(topic.reviewStatus))
                        }
                        Text(topic.title, style = MaterialTheme.typography.titleLarge)
                        Text(topic.shortSummary, style = MaterialTheme.typography.bodySmall, color = HandbookColors.InkMuted)
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text("KEY LEGAL DISTINCTIONS (§0.1 RULE 8)", fontFamily = IbmPlexMonoFont, fontSize = 10.sp, color = HandbookColors.InkSubtle)
                            topic.keyDistinctions.forEach { d ->
                                Text("• $d", style = MaterialTheme.typography.bodySmall, color = HandbookColors.Ink)
                            }
                        }
                        HorizontalDivider(color = HandbookColors.Rule)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(topic.researchQuestionIds.joinToString(" · "), fontFamily = IbmPlexMonoFont, fontSize = 10.sp, color = HandbookColors.InkSubtle)
                            Row(
                                modifier = Modifier
                                    .clickable {
                                        onNavigate(NavSection.ASK, topic.commonQuestions.firstOrNull(), null)
                                    }
                                    .padding(vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text("Test in Ask the Law", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, color = HandbookColors.Forest)
                                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = HandbookColors.Forest, modifier = Modifier.size(13.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}
