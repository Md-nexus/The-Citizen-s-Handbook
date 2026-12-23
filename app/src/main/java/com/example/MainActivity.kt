package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Scale
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.NavSection
import com.example.ui.HandbookViewModel
import com.example.ui.screens.AskTheLawScreen
import com.example.ui.screens.EmergencyModeScreen
import com.example.ui.screens.GetHelpScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.KnowYourRightsScreen
import com.example.ui.screens.LegalLibraryScreen
import com.example.ui.screens.PracticeAndCardsScreen
import com.example.ui.screens.RightsRecorderScreen
import com.example.ui.screens.SettingsGovernanceScreen
import com.example.ui.screens.VideoLibraryScreen
import com.example.ui.theme.CitizensHandbookTheme
import com.example.ui.theme.FrauncesFont
import com.example.ui.theme.HandbookColors
import com.example.ui.theme.IbmPlexMonoFont

private data class NavItem(val section: NavSection, val icon: ImageVector)

private val NAV_ITEMS = listOf(
    NavItem(NavSection.HOME, Icons.Filled.Home),
    NavItem(NavSection.ASK, Icons.Filled.ChatBubbleOutline),
    NavItem(NavSection.RIGHTS, Icons.Filled.Shield),
    NavItem(NavSection.LIBRARY, Icons.Filled.Book),
    NavItem(NavSection.RECORDER, Icons.Filled.Mic),
    NavItem(NavSection.PRACTICE, Icons.Filled.Scale),
    NavItem(NavSection.VIDEOS, Icons.Filled.Videocam),
    NavItem(NavSection.HELP, Icons.Filled.HelpOutline),
    NavItem(NavSection.SETTINGS, Icons.Filled.Settings)
)

class MainActivity : ComponentActivity() {
    private val viewModel: HandbookViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            CitizensHandbookTheme(
                largeText = state.prefs.largeText,
                highContrast = state.prefs.highContrast
            ) {
                HandbookAppShell(viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun HandbookAppShell(viewModel: HandbookViewModel) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var mobileMenuOpen by remember { mutableStateOf(false) }

    val appTitle = if (state.prefs.discreetTitle) "Reference Notes" else "The Citizen’s Handbook"

    if (state.section == NavSection.EMERGENCY) {
        EmergencyModeScreen(
            initialTemplateId = state.pendingTemplateId,
            onExit = { viewModel.navigate(NavSection.HOME) },
            onOpenResearch = { viewModel.navigate(NavSection.SETTINGS) }
        )
        return
    }

    if (state.section != NavSection.HOME) {
        BackHandler {
            if (mobileMenuOpen) mobileMenuOpen = false
            else viewModel.navigate(NavSection.HOME)
        }
    }

    val scrollState = rememberScrollState()

    val navigateAndClose: (NavSection, String?, String?) -> Unit = { target, query, tplId ->
        mobileMenuOpen = false
        viewModel.navigate(target, query, tplId)
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(HandbookColors.Paper)
    ) {
        val isWide = maxWidth >= 840.dp

        if (isWide) {
            Row(modifier = Modifier.fillMaxSize()) {
                // Permanent editorial sidebar on tablets/foldables
                Column(
                    modifier = Modifier
                        .width(256.dp)
                        .fillMaxHeight()
                        .background(HandbookColors.Sidebar)
                        .statusBarsPadding()
                        .navigationBarsPadding()
                ) {
                    SidebarContent(
                        appTitle = appTitle,
                        version = state.corpusMeta.version,
                        activeSection = state.section,
                        onNavigate = { target -> navigateAndClose(target, null, null) }
                    )
                }
                Box(modifier = Modifier.width(1.dp).fillMaxHeight().background(HandbookColors.Rule))
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .verticalScroll(scrollState)
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .padding(horizontal = 32.dp, vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(modifier = Modifier.widthIn(max = 920.dp).fillMaxWidth()) {
                        ActiveScreenContent(
                            state = state,
                            context = context,
                            viewModel = viewModel,
                            onNavigate = navigateAndClose
                        )
                    }
                }
            }
        } else {
            Scaffold(
                containerColor = HandbookColors.Paper,
                contentWindowInsets = WindowInsets.safeDrawing,
                topBar = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(HandbookColors.Sidebar)
                            .statusBarsPadding()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = appTitle,
                                fontFamily = FrauncesFont,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 17.sp,
                                color = HandbookColors.Ink,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { navigateAndClose(NavSection.HOME, null, null) }
                                    .padding(vertical = 6.dp)
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .background(HandbookColors.Terracotta)
                                        .clickable { navigateAndClose(NavSection.EMERGENCY, null, null) }
                                        .padding(horizontal = 10.dp, vertical = 9.dp)
                                        .testTag("topbar_emergency_button"),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Warning,
                                        contentDescription = null,
                                        tint = HandbookColors.Paper,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "Emergency",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = HandbookColors.Paper
                                    )
                                }
                                IconButton(
                                    onClick = { mobileMenuOpen = !mobileMenuOpen },
                                    modifier = Modifier
                                        .background(HandbookColors.Paper)
                                        .border(1.dp, HandbookColors.Rule)
                                        .testTag("topbar_menu_toggle")
                                ) {
                                    Icon(
                                        imageVector = if (mobileMenuOpen) Icons.Filled.Close else Icons.Filled.Menu,
                                        contentDescription = "Toggle navigation menu",
                                        tint = HandbookColors.Ink,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                        HorizontalDivider(color = HandbookColors.Rule)
                        if (mobileMenuOpen) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(HandbookColors.Sidebar)
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                NAV_ITEMS.forEach { item ->
                                    val active = state.section == item.section
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(if (active) HandbookColors.Forest else HandbookColors.Sidebar)
                                            .clickable { navigateAndClose(item.section, null, null) }
                                            .padding(horizontal = 12.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(
                                            imageVector = item.icon,
                                            contentDescription = null,
                                            tint = if (active) HandbookColors.Paper else HandbookColors.InkMuted,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = item.section.label,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontSize = 14.sp,
                                            color = if (active) HandbookColors.Paper else HandbookColors.InkMuted
                                        )
                                    }
                                }
                            }
                            HorizontalDivider(color = HandbookColors.Rule)
                        }
                    }
                }
            ) { innerPadding ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .verticalScroll(scrollState)
                        .padding(horizontal = 16.dp, vertical = 18.dp)
                ) {
                    ActiveScreenContent(
                        state = state,
                        context = context,
                        viewModel = viewModel,
                        onNavigate = navigateAndClose
                    )
                    Spacer(modifier = Modifier.padding(bottom = 16.dp))
                    HorizontalDivider(color = HandbookColors.Rule, modifier = Modifier.padding(vertical = 12.dp))
                    Text(
                        text = "UNVERIFIED DEV BUILD (D-086)",
                        fontFamily = IbmPlexMonoFont,
                        fontSize = 10.sp,
                        color = HandbookColors.Terracotta
                    )
                    Text(
                        text = "Free · Offline-first · No account. Legal information only, not legal advice.",
                        style = MaterialTheme.typography.bodySmall,
                        color = HandbookColors.InkSubtle,
                        modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun SidebarContent(
    appTitle: String,
    version: String,
    activeSection: NavSection,
    onNavigate: (NavSection) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onNavigate(NavSection.HOME) }
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = appTitle,
                fontFamily = FrauncesFont,
                fontWeight = FontWeight.SemiBold,
                fontSize = 19.sp,
                color = HandbookColors.Ink
            )
            Text(
                text = "NG · DEV $version",
                fontFamily = IbmPlexMonoFont,
                fontSize = 10.sp,
                color = HandbookColors.InkSubtle
            )
        }
        HorizontalDivider(color = HandbookColors.Rule)
        Box(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(HandbookColors.Terracotta)
                    .clickable { onNavigate(NavSection.EMERGENCY) }
                    .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.Warning, contentDescription = null, tint = HandbookColors.Paper, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Emergency Mode", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = HandbookColors.Paper)
            }
        }
        HorizontalDivider(color = HandbookColors.Rule)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            NAV_ITEMS.forEach { item ->
                val active = activeSection == item.section
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(if (active) HandbookColors.Forest else HandbookColors.Sidebar)
                        .clickable { onNavigate(item.section) }
                        .padding(horizontal = 12.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = null,
                        tint = if (active) HandbookColors.Paper else HandbookColors.InkMuted,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = item.section.label,
                        style = MaterialTheme.typography.titleMedium,
                        fontSize = 13.sp,
                        color = if (active) HandbookColors.Paper else HandbookColors.InkMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
        HorizontalDivider(color = HandbookColors.Rule)
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("UNVERIFIED DEV BUILD (D-086)", fontFamily = IbmPlexMonoFont, fontSize = 9.sp, color = HandbookColors.Terracotta)
            Text("Free · Offline-first · No account. Legal information only, not legal advice.", style = MaterialTheme.typography.bodySmall, color = HandbookColors.InkSubtle)
        }
    }
}

@Composable
private fun ActiveScreenContent(
    state: com.example.ui.HandbookUiState,
    context: android.content.Context,
    viewModel: HandbookViewModel,
    onNavigate: (NavSection, String?, String?) -> Unit
) {
    when (state.section) {
        NavSection.HOME -> HomeScreen(
            quickCards = state.quickCards,
            corpusMeta = state.corpusMeta,
            validFixtureCount = state.validFixtures.size,
            userRecordCount = state.userRecords.size,
            statuteCount = state.statuteCount,
            provisionCount = state.provisionCount,
            recordingCount = state.recordings.size,
            onNavigate = onNavigate
        )
        NavSection.ASK -> AskTheLawScreen(
            initialQuery = state.pendingQuery,
            result = state.askResult,
            onRunQuery = viewModel::runAskQuery,
            onNavigate = onNavigate
        )
        NavSection.RIGHTS -> KnowYourRightsScreen(onNavigate = onNavigate)
        NavSection.LIBRARY -> LegalLibraryScreen(
            nigerianRecords = state.nigerianRecords,
            fixtures = state.validFixtures,
            userRecords = state.userRecords,
            schemas = state.schemas,
            invalidFixtures = state.invalidFixtures,
            onAddUserRecord = viewModel::addUserRecord,
            onRemoveUserRecord = viewModel::removeUserRecord
        )
        NavSection.RECORDER -> RightsRecorderScreen(
            recordings = state.recordings,
            incidents = state.incidents,
            externalHashResult = state.externalHashResult,
            recordingsDir = viewModel.store.recordingsDir(),
            onAddRecording = viewModel::addRecording,
            onDeleteRecording = viewModel::deleteRecording,
            onReverifyRecording = viewModel::reverifyRecording,
            onExportManifest = viewModel::exportEvidenceManifest,
            onShareRecording = viewModel::shareRecordingCopy,
            onHashExternalUri = { uri -> viewModel.hashExternalUri(context, uri) },
            onAddIncident = viewModel::addIncident,
            onDeleteIncident = viewModel::deleteIncident
        )
        NavSection.PRACTICE -> PracticeAndCardsScreen(
            quickCards = state.quickCards,
            onToggleSave = viewModel::toggleCardSaved,
            onAddCard = viewModel::addQuickCard,
            onDeleteCard = viewModel::deleteQuickCard
        )
        NavSection.VIDEOS -> VideoLibraryScreen(
            videos = state.videos,
            onAddVideo = viewModel::addVideoSuggestion
        )
        NavSection.HELP -> GetHelpScreen(
            recordings = state.recordings,
            drafts = state.drafts,
            onAddDraft = viewModel::addDraft,
            onDeleteDraft = viewModel::deleteDraft,
            onExportDraft = viewModel::exportDraftTxt
        )
        NavSection.SETTINGS -> SettingsGovernanceScreen(
            prefs = state.prefs,
            corpusMeta = state.corpusMeta,
            packMessage = state.packMessage,
            onUpdatePrefs = viewModel::updatePrefs,
            onExportPack = viewModel::exportCorpusPack,
            onVerifyPackUri = { uri -> viewModel.verifyImportedPackUri(context, uri) }
        )
        NavSection.EMERGENCY -> Unit
    }
}
