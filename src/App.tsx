import React, { useEffect, useMemo, useState } from 'react';
import {
  AlertTriangle,
  BookOpen,
  HelpCircle,
  Home,
  Menu,
  MessageSquare,
  Mic,
  Scale,
  Settings,
  Shield,
  Video,
  X,
} from 'lucide-react';
import type { CorpusRecordWrapper, NavSection } from './types/handbook';
import { getValidFixtures } from './data/legalDataLoader';
import { NIGERIAN_CORPUS_RECORDS } from './data/nigerianCorpus';
import { useHandbookStore } from './hooks/useLocalStore';
import { HomeView } from './components/HomeView';
import { EmergencyModeView } from './components/EmergencyModeView';
import { AskTheLawView } from './components/AskTheLawView';
import { KnowYourRightsView } from './components/KnowYourRightsView';
import { LegalLibraryView } from './components/LegalLibraryView';
import { RightsRecorderView } from './components/RightsRecorderView';
import { PracticeAndCardsView } from './components/PracticeAndCardsView';
import { VideoLibraryView } from './components/VideoLibraryView';
import { GetHelpView } from './components/GetHelpView';
import { SettingsGovernanceView } from './components/SettingsGovernanceView';

const NAV_ITEMS: Array<{ id: NavSection; label: string; icon: React.ComponentType<{ className?: string }> }> = [
  { id: 'home', label: 'Home', icon: Home },
  { id: 'ask', label: 'Ask the Law', icon: MessageSquare },
  { id: 'rights', label: 'Know Your Rights', icon: Shield },
  { id: 'library', label: 'Legal Library', icon: BookOpen },
  { id: 'recorder', label: 'Rights Recorder', icon: Mic },
  { id: 'practice', label: 'Rights Practice', icon: Scale },
  { id: 'videos', label: 'Video Library', icon: Video },
  { id: 'help', label: 'Get Help', icon: HelpCircle },
  { id: 'settings', label: 'Governance & Settings', icon: Settings },
];

export function App() {
  const [section, setSection] = useState<NavSection>('home');
  const [mobileMenuOpen, setMobileMenuOpen] = useState(false);
  const [pendingQuery, setPendingQuery] = useState<string | undefined>(undefined);
  const [pendingTemplateId, setPendingTemplateId] = useState<string | undefined>(undefined);

  const store = useHandbookStore();
  const validFixtures = useMemo(() => getValidFixtures(), []);
  const allCorpusRecords = useMemo(
    () => [...NIGERIAN_CORPUS_RECORDS, ...validFixtures, ...store.userRecords],
    [validFixtures, store.userRecords]
  );
  const statuteCount = useMemo(
    () => NIGERIAN_CORPUS_RECORDS.filter((r) => r.recordType === 'legal_document').length,
    []
  );
  const provisionCount = useMemo(
    () => NIGERIAN_CORPUS_RECORDS.filter((r) => r.recordType === 'legal_provision').length,
    []
  );

  useEffect(() => {
    document.title = store.prefs.discreetTitle
      ? 'Reference Notes'
      : "The Citizen's Handbook — Nigerian Civic Rights & Legal Literacy";
  }, [store.prefs.discreetTitle]);

  const navigate = (
    target: NavSection,
    payload?: { query?: string; templateId?: string }
  ) => {
    setPendingQuery(payload?.query);
    setPendingTemplateId(payload?.templateId);
    setSection(target);
    setMobileMenuOpen(false);
    window.scrollTo({ top: 0, behavior: 'auto' });
  };

  const handleAddUserRecord = (rec: CorpusRecordWrapper) => {
    store.setUserRecords((prev) => {
      const next = prev.filter((item) => item.id !== rec.id);
      return [rec, ...next];
    });
  };

  const handleRemoveUserRecord = (id: string) => {
    store.setUserRecords((prev) => prev.filter((item) => item.id !== id));
  };

  // Dedicated full-screen Emergency Mode (§7)
  if (section === 'emergency') {
    return (
      <EmergencyModeView
        initialTemplateId={pendingTemplateId}
        onExit={() => navigate('home')}
        onOpenResearch={() => navigate('settings')}
      />
    );
  }

  return (
    <div
      className={`min-h-screen bg-[#F7F4EE] text-[#1C1917] flex flex-col lg:flex-row ${
        store.prefs.largeText ? 'text-[17px]' : ''
      } ${store.prefs.highContrast ? 'contrast-125' : ''}`}
    >
      {/* Desktop Sidebar */}
      <aside className="hidden lg:flex lg:w-64 lg:shrink-0 lg:flex-col lg:border-r border-[#D6CEBE] bg-[#F2EEE6] lg:sticky lg:top-0 lg:h-screen">
        <div className="p-5 border-b border-[#D6CEBE] space-y-1">
          <button
            type="button"
            onClick={() => navigate('home')}
            className="text-left cursor-pointer"
          >
            <div className="font-display text-lg font-semibold text-[#1C1917] leading-tight">
              The Citizen’s Handbook
            </div>
            <div className="font-mono text-[10px] uppercase tracking-wider text-[#78716C] mt-1">
              NG · Dev {store.corpusMeta.version}
            </div>
          </button>
        </div>

        <div className="p-3 border-b border-[#D6CEBE]">
          <button
            type="button"
            onClick={() => navigate('emergency')}
            className="w-full bg-[#9A3412] hover:bg-[#7C2D12] text-[#F7F4EE] px-3.5 py-2.5 text-xs font-semibold flex items-center justify-center gap-2 transition-colors cursor-pointer"
          >
            <AlertTriangle className="w-4 h-4 shrink-0" />
            <span>Emergency Mode</span>
          </button>
        </div>

        <nav aria-label="Primary navigation" className="flex-1 overflow-y-auto py-3 px-2 space-y-0.5">
          {NAV_ITEMS.map((item) => {
            const Icon = item.icon;
            const active = section === item.id;
            return (
              <button
                key={item.id}
                type="button"
                onClick={() => navigate(item.id)}
                className={`w-full flex items-center gap-2.5 px-3 py-2 text-[13px] font-medium text-left transition-colors cursor-pointer ${
                  active
                    ? 'bg-[#14532D] text-[#F7F4EE]'
                    : 'text-[#57534E] hover:bg-[#EBE6DF] hover:text-[#1C1917]'
                }`}
              >
                <Icon className="w-4 h-4 shrink-0" />
                <span className="truncate">{item.label}</span>
              </button>
            );
          })}
        </nav>

        <footer className="p-4 border-t border-[#D6CEBE] text-[11px] text-[#78716C] leading-snug space-y-1">
          <div className="font-mono uppercase text-[10px] text-[#9A3412]">
            Unverified dev build (D-086)
          </div>
          <p>Free · Offline-first · No account. Legal information only, not legal advice.</p>
        </footer>
      </aside>

      {/* Mobile Header */}
      <header className="lg:hidden border-b border-[#D6CEBE] bg-[#F2EEE6] px-4 py-3 flex items-center justify-between gap-2 sticky top-0 z-30">
        <button
          type="button"
          onClick={() => navigate('home')}
          className="font-display text-base font-semibold text-[#1C1917] truncate cursor-pointer"
        >
          The Citizen’s Handbook
        </button>
        <div className="flex items-center gap-2 shrink-0">
          <button
            type="button"
            onClick={() => navigate('emergency')}
            className="bg-[#9A3412] text-[#F7F4EE] px-2.5 py-1.5 text-xs font-semibold flex items-center gap-1 cursor-pointer"
          >
            <AlertTriangle className="w-3.5 h-3.5" />
            <span>Emergency</span>
          </button>
          <button
            type="button"
            onClick={() => setMobileMenuOpen((v) => !v)}
            className="border border-[#D6CEBE] bg-[#F7F4EE] p-1.5 text-[#1C1917] cursor-pointer"
            aria-label="Toggle navigation menu"
          >
            {mobileMenuOpen ? <X className="w-4 h-4" /> : <Menu className="w-4 h-4" />}
          </button>
        </div>
      </header>

      {/* Mobile Drawer */}
      {mobileMenuOpen && (
        <nav className="lg:hidden border-b border-[#D6CEBE] bg-[#F2EEE6] px-3 py-2 space-y-0.5 sticky top-[53px] z-20">
          {NAV_ITEMS.map((item) => {
            const Icon = item.icon;
            const active = section === item.id;
            return (
              <button
                key={item.id}
                type="button"
                onClick={() => navigate(item.id)}
                className={`w-full flex items-center gap-2.5 px-3 py-2 text-sm font-medium text-left cursor-pointer ${
                  active ? 'bg-[#14532D] text-[#F7F4EE]' : 'text-[#1C1917]'
                }`}
              >
                <Icon className="w-4 h-4 shrink-0" />
                <span>{item.label}</span>
              </button>
            );
          })}
        </nav>
      )}

      {/* Main Content */}
      <div className="flex-1 flex flex-col min-w-0">
        {/* Subtle honest status ribbon (D-086) */}
        <div className="border-b border-[#D6CEBE] bg-[#EBE6DF]/55 px-4 sm:px-8 py-2 text-[11px] font-mono text-[#57534E] flex flex-wrap items-center justify-between gap-2">
          <span>
            <strong className="text-[#9A3412]">DEVELOPMENT CHANNEL:</strong> No legal claim in this
            build has been reviewed by a qualified Nigerian lawyer yet.
          </span>
          <span className="text-[#78716C]">Local-only · Offline ready</span>
        </div>

        <main className="flex-1 px-4 py-6 sm:px-8 sm:py-8 max-w-6xl w-full mx-auto">
          {section === 'home' && (
            <HomeView
              onNavigate={navigate}
              quickCards={store.quickCards}
              corpusMeta={store.corpusMeta}
              validFixtureCount={validFixtures.length}
              userRecordCount={store.userRecords.length}
              statuteCount={statuteCount}
              provisionCount={provisionCount}
              recordingCount={store.recordings.length}
            />
          )}
          {section === 'ask' && (
            <AskTheLawView
              initialQuery={pendingQuery}
              corpusRecords={allCorpusRecords}
              corpusVersion={store.corpusMeta.version}
              onNavigate={navigate}
            />
          )}
          {section === 'rights' && <KnowYourRightsView onNavigate={navigate} />}
          {section === 'library' && (
            <LegalLibraryView
              nigerianRecords={NIGERIAN_CORPUS_RECORDS}
              fixtures={validFixtures}
              userRecords={store.userRecords}
              onAddUserRecord={handleAddUserRecord}
              onRemoveUserRecord={handleRemoveUserRecord}
            />
          )}
          {section === 'recorder' && (
            <RightsRecorderView
              recordings={store.recordings}
              setRecordings={store.setRecordings}
              incidents={store.incidents}
              setIncidents={store.setIncidents}
            />
          )}
          {section === 'practice' && (
            <PracticeAndCardsView
              quickCards={store.quickCards}
              setQuickCards={store.setQuickCards}
            />
          )}
          {section === 'videos' && (
            <VideoLibraryView videos={store.videos} setVideos={store.setVideos} />
          )}
          {section === 'help' && (
            <GetHelpView
              recordings={store.recordings}
              drafts={store.complaintDrafts}
              setDrafts={store.setComplaintDrafts}
            />
          )}
          {section === 'settings' && (
            <SettingsGovernanceView
              prefs={store.prefs}
              setPrefs={store.setPrefs}
              corpusMeta={store.corpusMeta}
              setCorpusMeta={store.setCorpusMeta}
              userRecords={store.userRecords}
            />
          )}
        </main>
      </div>
    </div>
  );
}

export default App;
