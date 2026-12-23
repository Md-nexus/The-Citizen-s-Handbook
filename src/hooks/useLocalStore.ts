import { useEffect, useState } from 'react';
import type {
  AccessibilityPrefs,
  ComplaintDraft,
  CorpusPackMeta,
  CorpusRecordWrapper,
  IncidentReport,
  QuickRightsCard,
  RecordingMetadata,
  VideoCatalogItem,
} from '../types/handbook';
import { INITIAL_QUICK_CARDS, INITIAL_VIDEO_CATALOG } from '../data/handbookSeed';

const KEYS = {
  cards: 'tch_quick_cards_v1',
  userRecords: 'tch_user_records_v1',
  recordings: 'tch_recordings_meta_v1',
  incidents: 'tch_incident_reports_v1',
  videos: 'tch_video_catalog_v1',
  complaints: 'tch_complaint_drafts_v1',
  prefs: 'tch_a11y_prefs_v1',
  corpusMeta: 'tch_corpus_meta_v1',
};

function readStorage<T>(key: string, fallback: T): T {
  try {
    const raw = localStorage.getItem(key);
    if (!raw) return fallback;
    return JSON.parse(raw) as T;
  } catch {
    return fallback;
  }
}

function writeStorage<T>(key: string, value: T) {
  try {
    localStorage.setItem(key, JSON.stringify(value));
  } catch {
    // Ignore quota issues silently
  }
}

export const DEFAULT_PREFS: AccessibilityPrefs = {
  highContrast: false,
  largeText: false,
  reduceMotion: false,
  discreetTitle: false,
};

export const DEFAULT_CORPUS_META: CorpusPackMeta = {
  version: '0.0.1-dev',
  channel: 'development',
  containsUnverifiedContent: true,
  lastVerificationDate: null,
};

export function useHandbookStore() {
  const [quickCards, setQuickCards] = useState<QuickRightsCard[]>(() =>
    readStorage(KEYS.cards, INITIAL_QUICK_CARDS)
  );
  const [userRecords, setUserRecords] = useState<CorpusRecordWrapper[]>(() =>
    readStorage(KEYS.userRecords, [])
  );
  const [recordings, setRecordings] = useState<RecordingMetadata[]>(() =>
    readStorage(KEYS.recordings, [])
  );
  const [incidents, setIncidents] = useState<IncidentReport[]>(() =>
    readStorage(KEYS.incidents, [])
  );
  const [videos, setVideos] = useState<VideoCatalogItem[]>(() =>
    readStorage(KEYS.videos, INITIAL_VIDEO_CATALOG)
  );
  const [complaintDrafts, setComplaintDrafts] = useState<ComplaintDraft[]>(() =>
    readStorage(KEYS.complaints, [])
  );
  const [prefs, setPrefs] = useState<AccessibilityPrefs>(() =>
    readStorage(KEYS.prefs, DEFAULT_PREFS)
  );
  const [corpusMeta, setCorpusMeta] = useState<CorpusPackMeta>(() =>
    readStorage(KEYS.corpusMeta, DEFAULT_CORPUS_META)
  );

  useEffect(() => writeStorage(KEYS.cards, quickCards), [quickCards]);
  useEffect(() => writeStorage(KEYS.userRecords, userRecords), [userRecords]);
  useEffect(() => writeStorage(KEYS.recordings, recordings), [recordings]);
  useEffect(() => writeStorage(KEYS.incidents, incidents), [incidents]);
  useEffect(() => writeStorage(KEYS.videos, videos), [videos]);
  useEffect(() => writeStorage(KEYS.complaints, complaintDrafts), [complaintDrafts]);
  useEffect(() => writeStorage(KEYS.prefs, prefs), [prefs]);
  useEffect(() => writeStorage(KEYS.corpusMeta, corpusMeta), [corpusMeta]);

  return {
    quickCards,
    setQuickCards,
    userRecords,
    setUserRecords,
    recordings,
    setRecordings,
    incidents,
    setIncidents,
    videos,
    setVideos,
    complaintDrafts,
    setComplaintDrafts,
    prefs,
    setPrefs,
    corpusMeta,
    setCorpusMeta,
  };
}
