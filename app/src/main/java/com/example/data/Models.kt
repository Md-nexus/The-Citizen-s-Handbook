package com.example.data

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject

enum class NavSection(val label: String) {
    HOME("Home"),
    EMERGENCY("Emergency Mode"),
    ASK("Ask the Law"),
    RIGHTS("Know Your Rights"),
    LIBRARY("Legal Library"),
    RECORDER("Rights Recorder"),
    PRACTICE("Rights Practice"),
    VIDEOS("Video Library"),
    HELP("Get Help"),
    SETTINGS("Governance & Settings")
}

enum class ResponseProfile(val label: String) {
    EMERGENCY("Emergency"),
    STANDARD("Standard"),
    RESEARCH("Research")
}

data class AgencyProfile(
    val id: String,
    val name: String,
    val shortName: String,
    val level: String,
    val jurisdictionScope: String,
    val enablingLawStatus: String,
    val summary: String,
    val distinctPowersNote: String,
    val researchQuestionIds: List<String>,
    val reviewStatus: String,
    val whatYouCanCheck: List<String>,
    val suggestedWording: String,
    val safetyNote: String,
    val complaintRoutes: List<String>
)

data class RightsTopic(
    val id: String,
    val title: String,
    val category: String,
    val shortSummary: String,
    val relatedAgencies: List<String>,
    val researchQuestionIds: List<String>,
    val reviewStatus: String,
    val keyDistinctions: List<String>,
    val commonQuestions: List<String>
)

data class EmergencyTemplate(
    val id: String,
    val actionKey: String,
    val title: String,
    val shortLabel: String,
    val directAnswerLabel: String,
    val directAnswer: String,
    val isFormatIllustration: Boolean,
    val steps: List<String>,
    val whatToSay: String,
    val authorityStatus: String,
    val researchRefs: List<String>,
    val exceptions: List<String>,
    val safetyInstruction: String,
    val reviewStatus: String,
    val jurisdiction: String
)

data class ResearchEntry(
    val id: String,
    val title: String,
    val question: String,
    val topic: String,
    val status: String,
    val confidence: String,
    val sourcesConsulted: String,
    val findings: String,
    val nextStep: String
)

data class PrimarySourceSurvey(
    val id: String,
    val publisher: String,
    val name: String,
    val urls: List<String>,
    val coverage: String,
    val formatAndAccess: String,
    val reuseStatus: String,
    val reuseNotes: String,
    val biggestCaveat: String,
    val retrievedDate: String,
    val verificationState: String
)

data class DecisionItem(
    val id: String,
    val title: String,
    val status: String,
    val section: String,
    val summary: String
)

data class TaskItem(
    val id: String,
    val title: String,
    val status: String,
    val owner: String,
    val note: String
)

@Serializable
data class QuickRightsCard(
    val id: String,
    val topic: String,
    val shortPosition: String,
    val sourceLabel: String,
    val jurisdiction: String,
    val lastVerified: String,
    val qualification: String,
    val saved: Boolean,
    val isUserCreated: Boolean = false,
    val reviewStatus: String
)

data class PracticeChoice(
    val id: String,
    val label: String,
    val outcome: String, // "recommended" | "caution" | "unsafe"
    val feedback: String,
    val suggestedWording: String? = null
)

data class PracticeScenario(
    val id: String,
    val title: String,
    val agencyId: String,
    val situation: String,
    val prompt: String,
    val choices: List<PracticeChoice>,
    val legalPositionNote: String,
    val safeNextSteps: List<String>,
    val researchRefs: List<String>,
    val reviewStatus: String
)

@Serializable
data class VideoCatalogItem(
    val id: String,
    val title: String,
    val description: String,
    val creator: String,
    val sourceUrl: String,
    val agencyTag: String,
    val topicTags: List<String>,
    val jurisdiction: String,
    val verificationStatus: String,
    val whatWasChecked: String,
    val licenceStatus: String,
    val contentType: String,
    val isUserSubmitted: Boolean = false,
    val addedAt: String
)

data class HelpOrganisation(
    val id: String,
    val name: String,
    val abbreviation: String,
    val mandate: String,
    val scope: String,
    val complaintTypes: List<String>,
    val contactStatus: String,
    val officialWebsiteNote: String,
    val requiredInfo: List<String>,
    val lastVerified: String
)

@Serializable
data class ExportLogEntry(
    val id: String,
    val timestamp: String,
    val action: String,
    val detail: String
)

@Serializable
data class RecordingMetadata(
    val id: String,
    val title: String,
    val kind: String, // "audio" | "video"
    val mimeType: String,
    val fileSizeBytes: Long,
    val durationSec: Int,
    val createdAt: String,
    val sha256: String,
    val locationEnabled: Boolean,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val accuracyMeters: Float? = null,
    val localFilePath: String? = null,
    val exportLog: List<ExportLogEntry> = emptyList(),
    val hasFile: Boolean = false
)

@Serializable
data class IncidentReport(
    val id: String,
    val title: String,
    val occurredAt: String,
    val agencyLabel: String,
    val locationText: String,
    val narrative: String,
    val linkedRecordingIds: List<String> = emptyList(),
    val updatedAt: String
)

@Serializable
data class ComplaintDraft(
    val id: String,
    val organisationId: String,
    val subject: String,
    val incidentDate: String,
    val location: String,
    val summary: String,
    val evidenceHashes: List<String> = emptyList(),
    val updatedAt: String
)

@Serializable
data class CorpusRecordWrapper(
    val id: String,
    val fileName: String,
    val recordType: String,
    val data: JsonObject,
    val isFixture: Boolean = false,
    val isUserAdded: Boolean = false
)

data class SchemaDoc(
    val fileName: String,
    val id: String,
    val title: String,
    val description: String,
    val schema: JsonObject
)

data class InvalidFixtureWrapper(
    val fileName: String,
    val expectFailureReason: String,
    val record: JsonObject
)

data class ValidationIssue(
    val path: String,
    val message: String,
    val source: String // "schema" | "example_policy" | "date_order" | "cross_reference"
)

data class ValidationResult(
    val valid: Boolean,
    val recordType: String,
    val issues: List<ValidationIssue>
)

data class CrossReferenceEdge(
    val fromType: String,
    val fromId: String,
    val field: String,
    val toId: String,
    val expectedTypes: List<String>,
    val resolved: Boolean
)

data class PipelineStepTrace(
    val step: Int,
    val name: String,
    val summary: String,
    val status: String // "ok" | "warning" | "clarify"
)

data class RetrievedAuthority(
    val id: String,
    val type: String, // "fixture" | "research" | "primary_source" | "user_record"
    val title: String,
    val subtitle: String,
    val reviewStatus: String,
    val snippet: String,
    val targetSection: NavSection,
    val targetId: String? = null
)

data class AskPipelineResult(
    val query: String,
    val detectedAgency: String,
    val detectedAction: String,
    val detectedJurisdiction: String,
    val needsStateClarification: Boolean,
    val foreignTermsDetected: List<String>,
    val missingFacts: List<String>,
    val directAnswerLabel: String,
    val directAnswer: String,
    val steps: List<String>,
    val whatToSay: String,
    val exceptions: List<String>,
    val safetyNote: String,
    val matchedTemplateId: String? = null,
    val authorities: List<RetrievedAuthority>,
    val trace: List<PipelineStepTrace>,
    val corpusVersion: String
)

@Serializable
data class AccessibilityPrefs(
    val highContrast: Boolean = false,
    val largeText: Boolean = false,
    val reduceMotion: Boolean = false,
    val discreetTitle: Boolean = false
)

@Serializable
data class CorpusPackMeta(
    val version: String = "0.1.0-dev",
    val channel: String = "development",
    val containsUnverifiedContent: Boolean = true,
    val lastVerificationDate: String? = null,
    val manifestSha256: String? = null
)

data class ExternalHashResult(
    val name: String,
    val sizeBytes: Long,
    val sha256: String
)
