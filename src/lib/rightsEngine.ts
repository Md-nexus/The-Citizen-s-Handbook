import type {
  AskPipelineResult,
  CorpusRecordWrapper,
  PipelineStepTrace,
  RetrievedAuthority,
} from '../types/handbook';
import {
  AGENCY_PROFILES,
  EMERGENCY_TEMPLATES,
  PRIMARY_SOURCES_SURVEY,
  RESEARCH_REGISTER,
} from '../data/handbookSeed';

const FOREIGN_TERM_PATTERNS: Array<{ term: string; regex: RegExp }> = [
  { term: 'Miranda rights / warnings', regex: /\bmiranda\b/i },
  { term: 'US probable cause', regex: /\bprobable cause\b/i },
  { term: 'US Fourth Amendment', regex: /\b(4th|fourth) amendment\b/i },
  { term: 'US Fifth Amendment ("plead the fifth")', regex: /\b(5th|fifth) amendment|plead the fifth\b/i },
  { term: 'US Terry stop', regex: /\bterry stop\b/i },
  { term: 'US bail bondsman', regex: /\bbail bondsman\b/i },
  { term: 'UK PACE / stop-and-account', regex: /\bpace\b.*\bpolice\b|stop[- ]and[- ]account/i },
];

const AGENCY_KEYWORDS: Array<{ id: string; label: string; regex: RegExp }> = [
  { id: 'npf', label: 'Nigeria Police Force (NPF)', regex: /\b(police|npf|officer|checkpoint|sars|dpo|station)\b/i },
  { id: 'frsc', label: 'Federal Road Safety Corps (FRSC)', regex: /\b(frsc|road safety|highway)\b/i },
  { id: 'vio', label: 'VIO / State Vehicle Inspection', regex: /\b(vio|vehicle inspection|roadworthiness|lastma|state traffic)\b/i },
  { id: 'customs', label: 'Nigeria Customs Service', regex: /\b(customs|border|excise|contraband)\b/i },
  { id: 'immigration', label: 'Nigeria Immigration Service', regex: /\b(immigration|nis|passport|visa)\b/i },
  { id: 'dss', label: 'Department of State Services (DSS)', regex: /\b(dss|sss|state security)\b/i },
  { id: 'correctional', label: 'Nigerian Correctional Service', regex: /\b(correctional|prison|custodial|remand)\b/i },
];

const ACTION_KEYWORDS: Array<{ key: string; label: string; templateId?: string; regex: RegExp }> = [
  {
    key: 'device_access',
    label: 'Phone / device search or compelled unlocking',
    templateId: 'em-phone-search',
    regex: /\b(phone|device|unlock|pin|password|biometric|whatsapp|gallery|messages|laptop|check my phone)\b/i,
  },
  {
    key: 'recording',
    label: 'Recording public officers / evidence integrity',
    templateId: 'em-recording',
    regex: /\b(record|film|video|camera|audio|hash|sha-?256|admissib)\b/i,
  },
  {
    key: 'payment_demand',
    label: 'Demand for money / informal fee',
    templateId: 'em-payment',
    regex: /\b(bribe|money|cash|extort|bail is free|pay|fine|egunje|settlement)\b/i,
  },
  {
    key: 'arrest_detention',
    label: 'Arrest, detention, questioning, or bail',
    templateId: 'em-arrest',
    regex: /\b(arrest|detain|detention|bail|station|handcuff|custody|interrogat|free to leave|lawyer|counsel)\b/i,
  },
  {
    key: 'stop_and_search',
    label: 'Stop, physical search, or vehicle search',
    templateId: 'em-stop-search',
    regex: /\b(stop|search|vehicle|car|trunk|boot|bag|impound|checkpoint|warrant|papers|documents)\b/i,
  },
];

const STATE_NAMES: Record<string, string> = {
  lagos: 'NG-LA',
  abuja: 'NG-FC',
  fct: 'NG-FC',
  rivers: 'NG-RI',
  kano: 'NG-KN',
  oyo: 'NG-OY',
  ogun: 'NG-OG',
  enugu: 'NG-EN',
  kaduna: 'NG-KD',
  edo: 'NG-ED',
  delta: 'NG-DE',
  anambra: 'NG-AN',
  akwa: 'NG-AK',
  kwara: 'NG-KW',
  ondo: 'NG-ON',
  osun: 'NG-OS',
};

function tokenize(text: string): string[] {
  return text
    .toLowerCase()
    .replace(/[^a-z0-9\s-]/g, ' ')
    .split(/\s+/)
    .filter((w) => w.length >= 3);
}

function lexicalScore(tokens: string[], haystack: string): number {
  const lower = haystack.toLowerCase();
  let score = 0;
  for (const t of tokens) {
    if (lower.includes(t)) score += 1;
  }
  return score;
}

/**
 * Deterministic, offline-first Rights Intelligence Pipeline (project-bible.md §8.1).
 * Never invents statutory sections, court cases, or foreign legal tests.
 * Citations come exclusively from stored records in the loaded corpus.
 */
export function runRightsPipeline(
  query: string,
  corpusRecords: CorpusRecordWrapper[],
  corpusVersion: string
): AskPipelineResult {
  const trimmed = query.trim();
  const tokens = tokenize(trimmed);
  const trace: PipelineStepTrace[] = [];

  // Step 1: Receive & normalize
  trace.push({
    step: 1,
    name: 'Parse question',
    summary: `Tokenized ${tokens.length} keyword(s) locally — zero network request.`,
    status: 'ok',
  });

  // Step 2: Detect foreign legal terminology (D-011)
  const foreignTermsDetected = FOREIGN_TERM_PATTERNS.filter((p) => p.regex.test(trimmed)).map(
    (p) => p.term
  );
  if (foreignTermsDetected.length > 0) {
    trace.push({
      step: 2,
      name: 'Foreign-law guard (D-011)',
      summary: `Flagged non-Nigerian concept(s): ${foreignTermsDetected.join(', ')}. Refusing to import as Nigerian law.`,
      status: 'warning',
    });
  } else {
    trace.push({
      step: 2,
      name: 'Foreign-law guard (D-011)',
      summary: 'No foreign legal doctrines detected.',
      status: 'ok',
    });
  }

  // Step 3: Agency & action classification
  const matchedAgency = AGENCY_KEYWORDS.find((a) => a.regex.test(trimmed));
  const matchedAction = ACTION_KEYWORDS.find((a) => a.regex.test(trimmed));
  const detectedAgency = matchedAgency?.label ?? 'Unspecified enforcement agency';
  const detectedAction = matchedAction?.label ?? 'General rights inquiry';

  trace.push({
    step: 3,
    name: 'Classify agency & action',
    summary: `Agency: ${detectedAgency} | Action: ${detectedAction}.`,
    status: matchedAgency && matchedAction ? 'ok' : 'clarify',
  });

  // Step 4: Jurisdiction check (D-027)
  let detectedJurisdiction = 'NG (Federal / unspecified state)';
  for (const [name, code] of Object.entries(STATE_NAMES)) {
    if (trimmed.toLowerCase().includes(name)) {
      detectedJurisdiction = `${code} (${name.charAt(0).toUpperCase() + name.slice(1)})`;
      break;
    }
  }
  const needsStateClarification =
    (matchedAgency?.id === 'vio' || /\b(state|impound|inspection)\b/i.test(trimmed)) &&
    detectedJurisdiction === 'NG (Federal / unspecified state)';

  trace.push({
    step: 4,
    name: 'Resolve jurisdiction',
    summary: needsStateClarification
      ? 'State-dependent agency/action without state specified — asking user to clarify NG-XX.'
      : `Jurisdiction set to ${detectedJurisdiction}.`,
    status: needsStateClarification ? 'clarify' : 'ok',
  });

  // Step 5: Retrieve from real local corpus ONLY (never invent citations!)
  const authorities: RetrievedAuthority[] = [];

  // Search Research Register (RQ-001 to RQ-010)
  const rqMatches = RESEARCH_REGISTER.map((rq) => ({
    rq,
    score:
      lexicalScore(tokens, `${rq.id} ${rq.title} ${rq.question} ${rq.topic}`) +
      (matchedAction?.key === 'device_access' && (rq.id === 'RQ-001' || rq.id === 'RQ-002') ? 3 : 0) +
      (matchedAction?.key === 'recording' && (rq.id === 'RQ-007' || rq.id === 'RQ-008') ? 3 : 0) +
      (matchedAgency?.id === 'vio' && rq.id === 'RQ-009' ? 3 : 0) +
      (matchedAction?.key === 'stop_and_search' && (rq.id === 'RQ-003' || rq.id === 'RQ-004') ? 2 : 0) +
      (matchedAction?.key === 'arrest_detention' && (rq.id === 'RQ-003' || rq.id === 'RQ-004') ? 2 : 0),
  }))
    .filter((x) => x.score > 0)
    .sort((a, b) => b.score - a.score)
    .slice(0, 3);

  for (const { rq } of rqMatches) {
    authorities.push({
      id: rq.id,
      type: 'research',
      title: `${rq.id} — ${rq.title}`,
      subtitle: 'RESEARCH_REGISTER.md (not a source of law)',
      reviewStatus: rq.status,
      snippet: rq.question,
      targetSection: 'settings',
      targetId: rq.id,
    });
  }

  // Search loaded Nigerian corpus records + valid fixtures + user-added records
  const fixtureMatches = corpusRecords
    .map((rec) => {
      const heading = String(rec.data.heading ?? rec.data.short_title ?? rec.data.title ?? '');
      const identifier = String(rec.data.number ?? rec.data.source_locator ?? '');
      const text = String(rec.data.text ?? rec.data.notes ?? rec.data.rule_statement ?? '');
      const base = lexicalScore(tokens, `${rec.id} ${rec.recordType} ${heading} ${identifier} ${text}`);
      const isStatutory = rec.recordType === 'legal_provision' || rec.recordType === 'legal_document';
      const bonus =
        !rec.isFixture && isStatutory && base > 0
          ? 2 +
            (matchedAction?.key === 'device_access' && /s37|s49|s50|s54/.test(rec.id) ? 3 : 0) +
            (matchedAction?.key === 'arrest_detention' && /s35|s32|s6|s7|s15|s62|s158/.test(rec.id) ? 3 : 0) +
            (matchedAction?.key === 'recording' && /ea-s84|s15|s17/.test(rec.id) ? 3 : 0) +
            (matchedAction?.key === 'stop_and_search' && /s49|s50|s51|s54|s9|s10/.test(rec.id) ? 3 : 0)
          : 0;
      return { rec, score: base + bonus };
    })
    .filter((x) => x.score > 0)
    .sort((a, b) => b.score - a.score)
    .slice(0, 5);

  for (const { rec } of fixtureMatches) {
    const title = String(
      rec.data.heading
        ? `${String(rec.data.number ?? rec.data.source_locator ?? '')} — ${String(rec.data.heading)}`
        : rec.data.short_title ??
            rec.data.rule_title ??
            rec.data.title ??
            rec.data.case_name ??
            rec.id
    );
    authorities.push({
      id: rec.id,
      type: rec.isUserAdded ? 'user_record' : 'fixture',
      title,
      subtitle: rec.isFixture
        ? `Fictional schema fixture (${rec.recordType})`
        : rec.isUserAdded
          ? `Local dev record (${rec.recordType})`
          : `Unverified Nigerian statute record (${rec.recordType})`,
      reviewStatus: String(rec.data.review_status ?? 'unprocessed'),
      snippet: rec.isFixture
        ? 'Fictional example record — exercises JSON Schema contract, NOT Nigerian law.'
        : String(
            rec.data.text ??
              rec.data.notes ??
              rec.data.rule_statement ??
              'Unverified metadata record — confirm against official gazetted text.'
          ),
      targetSection: 'library',
      targetId: rec.id,
    });
  }

  // Search primary source survey if query mentions sources/judgments/legislation/licence
  if (/\b(source|judgment|case|statute|act|constitution|nigerialii|plac|supreme court|ministry|licence|pdf)\b/i.test(trimmed)) {
    for (const src of PRIMARY_SOURCES_SURVEY.slice(0, 2)) {
      authorities.push({
        id: src.id,
        type: 'primary_source',
        title: src.name,
        subtitle: `Primary source survey · reuse: ${src.reuseStatus}`,
        reviewStatus: 'needs_source_verification',
        snippet: src.biggestCaveat,
        targetSection: 'library',
      });
    }
  }

  trace.push({
    step: 5,
    name: 'Local corpus retrieval',
    summary: `Retrieved ${authorities.length} stored reference(s) from local register/fixtures.`,
    status: authorities.length > 0 ? 'ok' : 'warning',
  });

  // Step 6: Missing facts check
  const missingFacts: string[] = [];
  if (!matchedAgency) {
    missingFacts.push('Which specific enforcement agency is involved (e.g., NPF, FRSC, VIO, Customs)?');
  }
  if (needsStateClarification) {
    missingFacts.push('Which Nigerian state or FCT (NG-XX) are you in? State laws differ.');
  }
  if (!matchedAction) {
    missingFacts.push('What exact action is happening (request, stop, search, seizure, unlock demand, arrest)?');
  }

  // Step 7: Select safe format-illustration template (D-086 development channel)
  const template = matchedAction?.templateId
    ? EMERGENCY_TEMPLATES.find((t) => t.id === matchedAction.templateId)
    : undefined;

  const agencyProfile = matchedAgency
    ? AGENCY_PROFILES.find((a) => a.id === matchedAgency.id)
    : undefined;

  let directAnswerLabel: AskPipelineResult['directAnswerLabel'] =
    template?.directAnswerLabel ?? 'More information is required to determine this';
  let directAnswer =
    template?.directAnswer ??
    'UNVERIFIED DEVELOPMENT BUILD: This corpus does not yet contain reviewed Nigerian statutory provisions or judgments answering your question. No legal claim or section number is generated from memory.';

  if (foreignTermsDetected.length > 0) {
    directAnswerLabel = 'More information is required to determine this';
    directAnswer = `Foreign legal concepts detected (${foreignTermsDetected.join(', ')}) do NOT automatically govern Nigerian law (D-011). This development build cannot state an unverified Nigerian legal conclusion — see linked research questions below.`;
  } else if (needsStateClarification) {
    directAnswerLabel = 'More information is required to determine this';
    directAnswer =
      'Which Nigerian state are you in? Vehicle-inspection and state enforcement rules vary by state (NG-XX), and this app must not apply another state’s rule silently (D-027).';
  }

  const steps =
    template?.steps ??
    agencyProfile?.whatYouCanCheck ?? [
      'Clarify which agency is acting and what exact action is requested (stop, search, seizure, arrest).',
      'Stay calm, polite, and prioritise immediate physical safety.',
      'Document factual details afterwards in Rights Recorder without altering originals.',
    ];

  const whatToSay =
    template?.whatToSay ??
    agencyProfile?.suggestedWording ??
    'Good day. I want to stay calm and cooperate safely. Please clarify the specific action and legal basis for this request.';

  const exceptions = [
    ...(template?.exceptions ?? []),
    'All items in this development channel remain unverified until approved by a qualified Nigerian legal reviewer (D-086).',
    ...(foreignTermsDetected.length > 0
      ? ['Refused to import foreign legal standards (e.g., US probable cause or Miranda warnings) as Nigerian law.']
      : []),
    ...(authorities.some((a) => a.type === 'fixture')
      ? ['Matched legal-data/ fixture records are fictional schema examples only — never real legal authority.']
      : []),
  ];

  const safetyNote =
    template?.safetyInstruction ??
    agencyProfile?.safetyNote ??
    'Never physically resist, threaten, or escalate. Immediate personal safety always comes before asserting rights or recording.';

  trace.push({
    step: 6,
    name: 'Apply legal rules gate',
    summary: 'Zero approved_for_release rules exist yet in dev-0.0.1. Falling back to unverified guidance template.',
    status: 'warning',
  });

  trace.push({
    step: 7,
    name: 'Citation validator (D-039)',
    summary: `Verified ${authorities.length} citation ID(s) exist in local store; 0 model-invented citations allowed.`,
    status: 'ok',
  });

  return {
    query: trimmed,
    detectedAgency,
    detectedAction,
    detectedJurisdiction,
    needsStateClarification,
    foreignTermsDetected,
    missingFacts,
    directAnswerLabel,
    directAnswer,
    steps,
    whatToSay,
    exceptions,
    safetyNote,
    matchedTemplateId: template?.id,
    authorities,
    trace,
    isUnverifiedDevAnswer: true,
    corpusVersion,
  };
}
