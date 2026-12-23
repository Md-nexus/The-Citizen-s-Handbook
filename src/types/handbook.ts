export type RecordType =
  | 'source_record'
  | 'legal_document'
  | 'legal_provision'
  | 'court_case'
  | 'case_passage'
  | 'legal_rule'
  | 'review_record'
  | 'content_release';

export type ReviewStatus =
  | 'unprocessed'
  | 'extracted'
  | 'needs_source_verification'
  | 'needs_legal_review'
  | 'reviewed'
  | 'approved_for_release'
  | 'superseded'
  | 'disputed'
  | 'rejected';

export type ReuseStatus =
  | 'public_domain'
  | 'open_licence'
  | 'permission_granted'
  | 'link_only'
  | 'not_permitted'
  | 'unknown';

export type ResponseProfile = 'emergency' | 'standard' | 'research';

export type NavSection =
  | 'home'
  | 'emergency'
  | 'ask'
  | 'rights'
  | 'library'
  | 'recorder'
  | 'practice'
  | 'videos'
  | 'help'
  | 'settings';

export type AgencyId =
  | 'npf'
  | 'frsc'
  | 'vio'
  | 'customs'
  | 'immigration'
  | 'dss'
  | 'correctional';

export interface AgencyProfile {
  id: AgencyId;
  name: string;
  shortName: string;
  level: 'federal' | 'state' | 'federal_and_state';
  jurisdictionScope: string;
  enablingLawStatus: string;
  summary: string;
  distinctPowersNote: string;
  researchQuestionIds: string[];
  reviewStatus: ReviewStatus;
  whatYouCanCheck: string[];
  suggestedWording: string;
  safetyNote: string;
  complaintRoutes: string[];
}

export interface RightsTopic {
  id: string;
  title: string;
  category: 'encounters' | 'liberty' | 'digital' | 'redress';
  shortSummary: string;
  relatedAgencies: AgencyId[];
  researchQuestionIds: string[];
  reviewStatus: ReviewStatus;
  keyDistinctions: string[];
  commonQuestions: string[];
}

export interface EmergencyTemplate {
  id: string;
  actionKey: string;
  title: string;
  shortLabel: string;
  directAnswerLabel:
    | 'Generally permitted'
    | 'Not authorised on the facts described'
    | 'You have a legal protection'
    | 'The law requires specific conditions'
    | 'More information is required to determine this';
  directAnswer: string;
  isFormatIllustration: boolean;
  steps: string[];
  whatToSay: string;
  authorityStatus: string;
  researchRefs: string[];
  exceptions: string[];
  safetyInstruction: string;
  reviewStatus: ReviewStatus;
  jurisdiction: string;
}

export interface ResearchEntry {
  id: string;
  title: string;
  question: string;
  topic: string;
  status:
    | 'unresearched'
    | 'in_progress'
    | 'findings_unverified'
    | 'needs_review'
    | 'reviewed'
    | 'superseded';
  confidence: 'none' | 'low' | 'medium' | 'high';
  sourcesConsulted: string;
  findings: string;
  nextStep: string;
}

export interface PrimarySourceSurvey {
  id: string;
  publisher: string;
  name: string;
  urls: string[];
  coverage: string;
  formatAndAccess: string;
  reuseStatus: ReuseStatus;
  reuseNotes: string;
  biggestCaveat: string;
  retrievedDate: string;
  verificationState: string;
}

export interface DecisionItem {
  id: string;
  title: string;
  status: 'DECIDED' | 'PROPOSED' | 'OPEN';
  section: string;
  summary: string;
}

export interface TaskItem {
  id: string;
  title: string;
  status: 'Backlog' | 'Ready' | 'In Progress' | 'In Review' | 'Completed';
  owner: string;
  note: string;
}

export interface QuickRightsCard {
  id: string;
  topic: string;
  shortPosition: string;
  sourceLabel: string;
  jurisdiction: string;
  lastVerified: string;
  qualification: string;
  saved: boolean;
  isUserCreated?: boolean;
  reviewStatus: ReviewStatus;
}

export interface PracticeChoice {
  id: string;
  label: string;
  outcome: 'recommended' | 'caution' | 'unsafe';
  feedback: string;
  suggestedWording?: string;
}

export interface PracticeScenario {
  id: string;
  title: string;
  agencyId: AgencyId;
  situation: string;
  prompt: string;
  choices: PracticeChoice[];
  legalPositionNote: string;
  safeNextSteps: string[];
  researchRefs: string[];
  reviewStatus: ReviewStatus;
}

export type VideoVerificationStatus =
  | 'official'
  | 'verified'
  | 'reviewed'
  | 'community_submitted'
  | 'disputed'
  | 'removed';

export interface VideoCatalogItem {
  id: string;
  title: string;
  description: string;
  creator: string;
  sourceUrl: string;
  agencyTag: string;
  topicTags: string[];
  jurisdiction: string;
  verificationStatus: VideoVerificationStatus;
  whatWasChecked: string;
  licenceStatus: ReuseStatus;
  contentType: 'educational' | 'official_statement' | 'incident_footage';
  isUserSubmitted?: boolean;
  addedAt: string;
}

export interface HelpOrganisation {
  id: string;
  name: string;
  abbreviation?: string;
  mandate: string;
  scope: string;
  complaintTypes: string[];
  contactStatus: string;
  officialWebsiteNote: string;
  requiredInfo: string[];
  lastVerified: string;
}

export interface ExportLogEntry {
  id: string;
  timestamp: string;
  action: 'hashed_at_capture' | 'hash_reverified' | 'manifest_exported' | 'media_downloaded';
  detail: string;
}

export interface RecordingMetadata {
  id: string;
  title: string;
  kind: 'audio' | 'video';
  mimeType: string;
  fileSizeBytes: number;
  durationSec: number;
  createdAt: string;
  sha256: string;
  locationEnabled: boolean;
  latitude?: number;
  longitude?: number;
  accuracyMeters?: number;
  incidentNoteId?: string;
  exportLog: ExportLogEntry[];
  hasBlob: boolean;
}

export interface IncidentReport {
  id: string;
  title: string;
  occurredAt: string;
  agencyLabel: string;
  locationText: string;
  narrative: string;
  linkedRecordingIds: string[];
  updatedAt: string;
}

export interface ComplaintDraft {
  id: string;
  organisationId: string;
  subject: string;
  incidentDate: string;
  location: string;
  summary: string;
  evidenceHashes: string[];
  updatedAt: string;
}

export interface CorpusRecordWrapper {
  id: string;
  fileName: string;
  recordType: RecordType;
  data: Record<string, unknown>;
  isFixture: boolean;
  isUserAdded?: boolean;
}

export interface InvalidFixtureWrapper {
  fileName: string;
  expectFailureReason: string;
  record: Record<string, unknown>;
}

export interface ValidationIssue {
  path: string;
  message: string;
  source: 'schema' | 'example_policy' | 'date_order' | 'cross_reference';
}

export interface ValidationResult {
  valid: boolean;
  recordType: string;
  issues: ValidationIssue[];
}

export interface PipelineStepTrace {
  step: number;
  name: string;
  summary: string;
  status: 'ok' | 'warning' | 'clarify';
}

export interface RetrievedAuthority {
  id: string;
  type: 'fixture' | 'research' | 'primary_source' | 'user_record';
  title: string;
  subtitle: string;
  reviewStatus: string;
  snippet: string;
  targetSection: NavSection;
  targetId?: string;
}

export interface AskPipelineResult {
  query: string;
  detectedAgency: string;
  detectedAction: string;
  detectedJurisdiction: string;
  needsStateClarification: boolean;
  foreignTermsDetected: string[];
  missingFacts: string[];
  directAnswerLabel: EmergencyTemplate['directAnswerLabel'];
  directAnswer: string;
  steps: string[];
  whatToSay: string;
  exceptions: string[];
  safetyNote: string;
  matchedTemplateId?: string;
  authorities: RetrievedAuthority[];
  trace: PipelineStepTrace[];
  isUnverifiedDevAnswer: true;
  corpusVersion: string;
}

export interface AccessibilityPrefs {
  highContrast: boolean;
  largeText: boolean;
  reduceMotion: boolean;
  discreetTitle: boolean;
}

export interface CorpusPackMeta {
  version: string;
  channel: 'development' | 'production';
  containsUnverifiedContent: boolean;
  lastVerificationDate: string | null;
  importedAt?: string;
  manifestSha256?: string;
}
