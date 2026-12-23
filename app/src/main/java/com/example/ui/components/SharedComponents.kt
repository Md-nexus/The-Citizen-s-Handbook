package com.example.ui.components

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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.HandbookColors
import com.example.ui.theme.IbmPlexMonoFont

enum class TagTone { FOREST, TERRACOTTA, INK, NEUTRAL }

fun reviewStatusTone(status: String): TagTone = when (status.lowercase()) {
    "approved_for_release", "reviewed", "official", "verified", "decided", "completed",
    "public_domain", "open_licence", "permission_granted" -> TagTone.FOREST
    "disputed", "rejected", "not_permitted", "removed", "needs_legal_review",
    "needs_source_verification" -> TagTone.TERRACOTTA
    "in review", "in progress", "proposed" -> TagTone.INK
    else -> TagTone.NEUTRAL
}

@Composable
fun StatusTag(
    label: String,
    tone: TagTone = TagTone.NEUTRAL,
    modifier: Modifier = Modifier
) {
    val bg: Color
    val border: Color
    val fg: Color
    when (tone) {
        TagTone.FOREST -> {
            bg = HandbookColors.ForestSoft
            border = HandbookColors.Forest.copy(alpha = 0.35f)
            fg = HandbookColors.Forest
        }
        TagTone.TERRACOTTA -> {
            bg = HandbookColors.TerracottaSoft
            border = HandbookColors.Terracotta.copy(alpha = 0.35f)
            fg = HandbookColors.Terracotta
        }
        TagTone.INK -> {
            bg = HandbookColors.Ink.copy(alpha = 0.08f)
            border = HandbookColors.Ink.copy(alpha = 0.25f)
            fg = HandbookColors.Ink
        }
        TagTone.NEUTRAL -> {
            bg = HandbookColors.Limestone
            border = HandbookColors.Rule
            fg = HandbookColors.InkMuted
        }
    }
    Box(
        modifier = modifier
            .background(bg)
            .border(BorderStroke(1.dp, border))
            .padding(horizontal = 7.dp, vertical = 3.dp)
    ) {
        Text(
            text = label.uppercase(),
            fontFamily = IbmPlexMonoFont,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium,
            letterSpacing = 0.4.sp,
            color = fg,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ScreenHeader(
    tags: List<Pair<String, TagTone>>,
    title: String,
    description: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            tags.forEach { (label, tone) ->
                StatusTag(label = label, tone = tone)
            }
        }
        Text(
            text = title,
            style = MaterialTheme.typography.displaySmall,
            color = HandbookColors.Ink
        )
        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium,
            color = HandbookColors.InkMuted,
            modifier = Modifier.widthIn(max = 720.dp)
        )
        HorizontalDivider(
            color = MaterialTheme.colorScheme.outline,
            thickness = 1.dp,
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}

@Composable
fun EditorialTabRow(
    tabs: List<Pair<String, String>>,
    activeId: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            tabs.forEach { (id, label) ->
                val active = id == activeId
                Column(
                    modifier = Modifier
                        .clickable { onSelect(id) }
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.titleMedium,
                        fontSize = 13.sp,
                        fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
                        color = if (active) HandbookColors.Forest else HandbookColors.InkMuted,
                        maxLines = 1
                    )
                    if (active) {
                        Box(
                            modifier = Modifier
                                .padding(top = 6.dp)
                                .fillMaxWidth()
                                .background(HandbookColors.Forest)
                                .padding(vertical = 1.dp)
                        )
                    }
                }
            }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outline, thickness = 1.dp)
    }
}

@Composable
fun NoticeBanner(
    text: String,
    tone: TagTone = TagTone.TERRACOTTA,
    modifier: Modifier = Modifier
) {
    val bg = when (tone) {
        TagTone.TERRACOTTA -> HandbookColors.TerracottaSoft
        TagTone.FOREST -> HandbookColors.ForestSoft
        else -> HandbookColors.Limestone
    }
    val border = when (tone) {
        TagTone.TERRACOTTA -> HandbookColors.Terracotta.copy(alpha = 0.35f)
        TagTone.FOREST -> HandbookColors.Forest.copy(alpha = 0.35f)
        else -> HandbookColors.Rule
    }
    val fg = when (tone) {
        TagTone.TERRACOTTA -> HandbookColors.Terracotta
        TagTone.FOREST -> HandbookColors.Forest
        else -> HandbookColors.Ink
    }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(bg)
            .border(1.dp, border)
            .padding(12.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = fg
        )
    }
}

@Composable
fun EditorialCard(
    modifier: Modifier = Modifier,
    background: Color = HandbookColors.White,
    borderColor: Color = MaterialTheme.colorScheme.outline,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(background)
            .border(1.dp, borderColor)
            .padding(16.dp)
    ) {
        content()
    }
}
