package com.example.ui.screens

import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.HandbookSeed
import com.example.ui.theme.FrauncesFont
import com.example.ui.theme.HandbookColors
import com.example.ui.theme.IbmPlexMonoFont
import com.example.ui.theme.PublicSansFont
import java.util.Locale

@Composable
fun EmergencyModeScreen(
    initialTemplateId: String?,
    onExit: () -> Unit,
    onOpenResearch: () -> Unit
) {
    val context = LocalContext.current
    var activeId by remember(initialTemplateId) {
        mutableStateOf(
            if (initialTemplateId != null && HandbookSeed.EMERGENCY_TEMPLATES.any { it.id == initialTemplateId }) {
                initialTemplateId
            } else HandbookSeed.EMERGENCY_TEMPLATES.first().id
        )
    }
    var showExceptions by remember { mutableStateOf(false) }
    var speaking by remember { mutableStateOf(false) }
    var ttsReady by remember { mutableStateOf(false) }

    val tts = remember(context) {
        var instance: TextToSpeech? = null
        instance = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                instance?.language = Locale("en", "NG")
                ttsReady = true
            }
        }
        instance.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {}
            override fun onDone(utteranceId: String?) { speaking = false }
            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) { speaking = false }
        })
        instance
    }

    DisposableEffect(Unit) {
        onDispose {
            tts.stop()
            tts.shutdown()
        }
    }

    BackHandler {
        tts.stop()
        onExit()
    }

    val template = HandbookSeed.EMERGENCY_TEMPLATES.find { it.id == activeId }
        ?: HandbookSeed.EMERGENCY_TEMPLATES.first()

    fun toggleSpeech() {
        if (!ttsReady) return
        if (speaking) {
            tts.stop()
            speaking = false
            return
        }
        val text = "${template.title}. ${template.directAnswer}. What to do: ${template.steps.joinToString(". ")}. You can say: ${template.whatToSay}. Safety: ${template.safetyInstruction}"
        speaking = true
        tts.setSpeechRate(0.95f)
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "emergency_${template.id}")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(HandbookColors.EmergencyBg)
    ) {
        // Top emergency header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(HandbookColors.EmergencyHeader)
                .statusBarsPadding()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Filled.Warning,
                    contentDescription = null,
                    tint = HandbookColors.EmergencyAmber,
                    modifier = Modifier.size(20.dp)
                )
                Column {
                    Text(
                        text = "Emergency Mode",
                        fontFamily = PublicSansFont,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
                        color = HandbookColors.EmergencyText
                    )
                    Text(
                        text = "DEV / UNVERIFIED",
                        fontFamily = IbmPlexMonoFont,
                        fontSize = 9.sp,
                        color = HandbookColors.EmergencyAmber
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Row(
                    modifier = Modifier
                        .border(1.dp, Color(0xFF3B5244))
                        .clickable { toggleSpeech() }
                        .padding(horizontal = 10.dp, vertical = 10.dp)
                        .testTag("emergency_read_aloud"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = if (speaking) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = "Read aloud",
                        tint = if (speaking) HandbookColors.EmergencyAmber else HandbookColors.EmergencyMint,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (speaking) "Stop" else "Read",
                        fontFamily = PublicSansFont,
                        fontSize = 12.sp,
                        color = HandbookColors.EmergencyText
                    )
                }

                Row(
                    modifier = Modifier
                        .background(HandbookColors.EmergencyText)
                        .clickable {
                            tts.stop()
                            onExit()
                        }
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                        .testTag("emergency_quick_exit"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                        contentDescription = "Quick Exit",
                        tint = HandbookColors.EmergencyBg,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Exit",
                        fontFamily = PublicSansFont,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        color = HandbookColors.EmergencyBg
                    )
                }
            }
        }
        HorizontalDivider(color = HandbookColors.EmergencyBorder)

        // Scenario switcher
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(HandbookColors.EmergencyNav)
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            HandbookSeed.EMERGENCY_TEMPLATES.forEach { tpl ->
                val active = tpl.id == template.id
                Box(
                    modifier = Modifier
                        .background(if (active) HandbookColors.EmergencyMint else Color.Transparent)
                        .border(1.dp, if (active) HandbookColors.EmergencyMint else HandbookColors.EmergencyBorder)
                        .clickable {
                            activeId = tpl.id
                            showExceptions = false
                            tts.stop()
                            speaking = false
                        }
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = tpl.shortLabel,
                        fontFamily = PublicSansFont,
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp,
                        color = if (active) HandbookColors.EmergencyBg else HandbookColors.EmergencyTextMuted
                    )
                }
            }
        }
        HorizontalDivider(color = HandbookColors.EmergencyBorder)

        // 6-section emergency body
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // 1. Direct answer
            Row(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .height(120.dp)
                        .background(HandbookColors.EmergencyMint)
                )
                Column(
                    modifier = Modifier.padding(start = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "1 · ${template.directAnswerLabel.uppercase()}",
                        fontFamily = IbmPlexMonoFont,
                        fontSize = 11.sp,
                        letterSpacing = 0.8.sp,
                        color = HandbookColors.EmergencyMint
                    )
                    Text(
                        text = template.title,
                        fontFamily = FrauncesFont,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 26.sp,
                        lineHeight = 31.sp,
                        color = Color.White
                    )
                    Text(
                        text = template.directAnswer,
                        fontFamily = PublicSansFont,
                        fontWeight = FontWeight.Medium,
                        fontSize = 17.sp,
                        lineHeight = 24.sp,
                        color = Color(0xFFECF3EE)
                    )
                }
            }

            // 2. What to do
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(HandbookColors.EmergencyCard)
                    .border(1.dp, HandbookColors.EmergencyBorder)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "2 · WHAT TO DO",
                    fontFamily = IbmPlexMonoFont,
                    fontSize = 11.sp,
                    letterSpacing = 0.8.sp,
                    color = HandbookColors.EmergencyMint
                )
                template.steps.forEachIndexed { idx, step ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .background(HandbookColors.EmergencyMint),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${idx + 1}",
                                fontFamily = IbmPlexMonoFont,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp,
                                color = HandbookColors.EmergencyBg
                            )
                        }
                        Text(
                            text = step,
                            fontFamily = PublicSansFont,
                            fontSize = 16.sp,
                            lineHeight = 22.sp,
                            color = HandbookColors.EmergencyText,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // 3. What to say
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(HandbookColors.EmergencyQuoteBg)
                    .border(1.dp, HandbookColors.EmergencyMint.copy(alpha = 0.5f))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "3 · YOU CAN SAY",
                    fontFamily = IbmPlexMonoFont,
                    fontSize = 11.sp,
                    letterSpacing = 0.8.sp,
                    color = HandbookColors.EmergencyMint
                )
                Text(
                    text = "“${template.whatToSay}”",
                    fontFamily = FrauncesFont,
                    fontStyle = FontStyle.Italic,
                    fontSize = 21.sp,
                    lineHeight = 28.sp,
                    color = Color.White
                )
            }

            // 4. Legal authority
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(HandbookColors.EmergencyNav)
                    .border(1.dp, HandbookColors.EmergencyBorder)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "4 · LEGAL AUTHORITY",
                        fontFamily = IbmPlexMonoFont,
                        fontSize = 11.sp,
                        letterSpacing = 0.8.sp,
                        color = HandbookColors.EmergencyTextMuted
                    )
                    Text(
                        text = "Inspect ${template.researchRefs.joinToString(", ")} →",
                        fontFamily = IbmPlexMonoFont,
                        fontSize = 11.sp,
                        color = HandbookColors.EmergencyMint,
                        modifier = Modifier
                            .clickable {
                                tts.stop()
                                onOpenResearch()
                            }
                            .padding(vertical = 6.dp)
                    )
                }
                Text(
                    text = template.authorityStatus,
                    fontFamily = PublicSansFont,
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                    color = HandbookColors.EmergencyTextMuted
                )
            }

            // 5. Exceptions (collapsed by default)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(HandbookColors.EmergencyNav)
                    .border(1.dp, HandbookColors.EmergencyBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showExceptions = !showExceptions }
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "5 · EXCEPTIONS AND DETAIL (${template.exceptions.size})",
                        fontFamily = IbmPlexMonoFont,
                        fontSize = 11.sp,
                        letterSpacing = 0.6.sp,
                        color = HandbookColors.EmergencyText,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(
                        imageVector = if (showExceptions) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                        contentDescription = "Toggle exceptions",
                        tint = HandbookColors.EmergencyMint
                    )
                }
                if (showExceptions) {
                    HorizontalDivider(color = HandbookColors.EmergencyBorder)
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        template.exceptions.forEach { ex ->
                            Text(
                                text = "• $ex",
                                fontFamily = PublicSansFont,
                                fontSize = 13.sp,
                                lineHeight = 19.sp,
                                color = HandbookColors.EmergencyTextMuted
                            )
                        }
                    }
                }
            }

            // 6. Safety first
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(HandbookColors.EmergencyAmberBg.copy(alpha = 0.7f))
                    .border(1.dp, HandbookColors.EmergencyAmber.copy(alpha = 0.45f))
                    .padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top
            ) {
                Icon(
                    imageVector = Icons.Filled.Shield,
                    contentDescription = null,
                    tint = HandbookColors.EmergencyAmber,
                    modifier = Modifier.size(20.dp)
                )
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "6 · SAFETY FIRST",
                        fontFamily = IbmPlexMonoFont,
                        fontSize = 11.sp,
                        letterSpacing = 0.8.sp,
                        color = HandbookColors.EmergencyAmber
                    )
                    Text(
                        text = template.safetyInstruction,
                        fontFamily = PublicSansFont,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        color = HandbookColors.EmergencyAmberText
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}
