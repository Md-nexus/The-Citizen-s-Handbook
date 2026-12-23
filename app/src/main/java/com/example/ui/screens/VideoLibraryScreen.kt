package com.example.ui.screens

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Videocam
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.VideoCatalogItem
import com.example.ui.components.EditorialCard
import com.example.ui.components.ScreenHeader
import com.example.ui.components.StatusTag
import com.example.ui.components.TagTone
import com.example.ui.components.reviewStatusTone
import com.example.ui.theme.HandbookColors
import com.example.ui.theme.IbmPlexMonoFont

private val STATUS_FILTERS = listOf("all", "official", "verified", "reviewed", "community_submitted", "disputed", "removed")

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VideoLibraryScreen(
    videos: List<VideoCatalogItem>,
    onAddVideo: (String, String, String, String, String) -> Unit
) {
    val context = LocalContext.current
    var filter by remember { mutableStateOf("all") }
    var title by remember { mutableStateOf("") }
    var creator by remember { mutableStateOf("") }
    var url by remember { mutableStateOf("") }
    var agencyTag by remember { mutableStateOf("Police (NPF)") }
    var description by remember { mutableStateOf("") }

    val filtered = remember(videos, filter) {
        videos.filter { filter == "all" || it.verificationStatus == filter }
    }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        ScreenHeader(
            tags = listOf(
                "6 verification tiers (§13.3)" to TagTone.FOREST,
                "Rights-cleared only (§13.6)" to TagTone.TERRACOTTA
            ),
            title = "Video Library",
            description = "Educational media supplements verified legal sources — it never replaces statutes or court judgments. Public availability online does not grant redistribution rights (T-012)."
        )

        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            STATUS_FILTERS.forEach { s ->
                val active = filter == s
                Box(
                    modifier = Modifier
                        .background(if (active) HandbookColors.Forest else HandbookColors.CardLight)
                        .border(1.dp, if (active) HandbookColors.Forest else HandbookColors.Rule)
                        .clickable { filter = s }
                        .padding(horizontal = 10.dp, vertical = 8.dp)
                ) {
                    Text(s.uppercase(), fontFamily = IbmPlexMonoFont, fontSize = 10.sp, color = if (active) HandbookColors.Paper else HandbookColors.InkMuted)
                }
            }
        }

        if (filtered.isEmpty()) {
            EditorialCard(background = HandbookColors.CardLight) {
                Text("No entries currently carry status $filter.", style = MaterialTheme.typography.bodySmall, color = HandbookColors.InkMuted)
            }
        } else {
            filtered.forEach { vid ->
                EditorialCard {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            StatusTag(vid.verificationStatus, reviewStatusTone(vid.verificationStatus))
                            Text("LICENCE: ${vid.licenceStatus.uppercase()}", fontFamily = IbmPlexMonoFont, fontSize = 9.sp, color = HandbookColors.InkSubtle)
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(84.dp)
                                .background(HandbookColors.Limestone)
                                .border(1.dp, HandbookColors.Rule),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.Videocam, contentDescription = null, tint = HandbookColors.InkMuted.copy(alpha = 0.6f), modifier = Modifier.size(28.dp))
                        }
                        Text(vid.title, style = MaterialTheme.typography.titleLarge)
                        Text(vid.description, style = MaterialTheme.typography.bodySmall, color = HandbookColors.InkMuted)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(HandbookColors.CardLight)
                                .border(1.dp, HandbookColors.Rule)
                                .padding(10.dp)
                        ) {
                            Text("Checked: ${vid.whatWasChecked}", style = MaterialTheme.typography.bodySmall, color = HandbookColors.Ink)
                        }
                        HorizontalDivider(color = HandbookColors.Rule)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("${vid.agencyTag} · ${vid.jurisdiction}", fontFamily = IbmPlexMonoFont, fontSize = 10.sp, color = HandbookColors.InkSubtle)
                            if (vid.sourceUrl.isNotBlank()) {
                                Row(
                                    modifier = Modifier
                                        .clickable {
                                            runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(vid.sourceUrl))) }
                                        }
                                        .padding(4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text("Source", fontFamily = IbmPlexMonoFont, fontSize = 10.sp, color = HandbookColors.Forest)
                                    Icon(Icons.Filled.OpenInNew, contentDescription = "Open source URL", tint = HandbookColors.Forest, modifier = Modifier.size(12.dp))
                                }
                            } else {
                                Text("No media URL", fontFamily = IbmPlexMonoFont, fontSize = 10.sp, color = HandbookColors.InkSubtle)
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
                    Text("Log Community Metadata Suggestion (Local)", style = MaterialTheme.typography.titleLarge)
                }
                Text(
                    text = "Submissions enter strictly as community_submitted with licence unknown until moderated. Nothing is uploaded.",
                    style = MaterialTheme.typography.bodySmall,
                    color = HandbookColors.InkMuted
                )
                EditorialField(title, { title = it }, "Video title")
                EditorialField(creator, { creator = it }, "Creator / publisher")
                EditorialField(url, { url = it }, "Original source URL (optional)")
                EditorialField(agencyTag, { agencyTag = it }, "Agency tag")
                EditorialField(description, { description = it }, "Brief description of what educational topic this clip explains…", minHeight = 64)
                Box(
                    modifier = Modifier
                        .background(HandbookColors.Forest)
                        .clickable {
                            if (title.isNotBlank() && description.isNotBlank()) {
                                onAddVideo(title, creator, url, agencyTag, description)
                                title = ""
                                creator = ""
                                url = ""
                                description = ""
                            }
                        }
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Text("Add unreviewed catalogue entry", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = HandbookColors.Paper)
                }
            }
        }
    }
}
