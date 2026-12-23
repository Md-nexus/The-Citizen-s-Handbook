import React, { useState } from 'react';
import { Bookmark, CheckCircle2, Plus, Trash2 } from 'lucide-react';
import { PRACTICE_SCENARIOS } from '../data/handbookSeed';
import type { QuickRightsCard } from '../types/handbook';
import { StatusTag, reviewStatusTone } from './StatusTag';

interface PracticeAndCardsViewProps {
  quickCards: QuickRightsCard[];
  setQuickCards: React.Dispatch<React.SetStateAction<QuickRightsCard[]>>;
}

export const PracticeAndCardsView: React.FC<PracticeAndCardsViewProps> = ({
  quickCards,
  setQuickCards,
}) => {
  const [tab, setTab] = useState<'practice' | 'cards'>('practice');
  const [activeScenarioId, setActiveScenarioId] = useState(PRACTICE_SCENARIOS[0].id);
  const [selectedChoiceId, setSelectedChoiceId] = useState<string | null>(null);

  // Add custom card form
  const [newTopic, setNewTopic] = useState('');
  const [newPosition, setNewPosition] = useState('');
  const [newSource, setNewSource] = useState('');
  const [newJurisdiction, setNewJurisdiction] = useState('NG');

  const scenario =
    PRACTICE_SCENARIOS.find((s) => s.id === activeScenarioId) ?? PRACTICE_SCENARIOS[0];
  const selectedChoice = scenario.choices.find((c) => c.id === selectedChoiceId) ?? null;

  const toggleSave = (id: string) => {
    setQuickCards((prev) => prev.map((c) => (c.id === id ? { ...c, saved: !c.saved } : c)));
  };

  const handleAddCard = (e: React.FormEvent) => {
    e.preventDefault();
    if (!newTopic.trim() || !newPosition.trim()) return;
    const card: QuickRightsCard = {
      id: `card-user-${Date.now()}`,
      topic: newTopic.trim(),
      shortPosition: newPosition.trim(),
      sourceLabel: newSource.trim() || 'User note — unverified source',
      jurisdiction: newJurisdiction.trim() || 'NG',
      lastVerified: 'Unverified (personal card)',
      qualification: 'Personal study card saved locally in browser storage.',
      saved: true,
      isUserCreated: true,
      reviewStatus: 'unprocessed',
    };
    setQuickCards((prev) => [card, ...prev]);
    setNewTopic('');
    setNewPosition('');
    setNewSource('');
  };

  return (
    <div className="space-y-6">
      <header className="border-b border-[#D6CEBE] pb-5 space-y-2">
        <div className="flex flex-wrap items-center gap-2">
          <StatusTag label="Pre-encounter preparedness (§14)" tone="forest" />
          <StatusTag label="Unverified dev simulations" tone="terracotta" />
        </div>
        <h1 className="font-display text-3xl font-semibold text-[#1C1917]">
          Rights Practice &amp; Quick Rights Cards
        </h1>
        <p className="text-sm text-[#57534E] max-w-3xl leading-relaxed">
          Practise calm, safe responses before an encounter happens and save concise study cards
          for offline reference.
        </p>
      </header>

      <div className="flex border-b border-[#D6CEBE]">
        <button
          type="button"
          onClick={() => setTab('practice')}
          className={`px-4 py-2.5 text-sm font-medium border-b-2 cursor-pointer ${
            tab === 'practice'
              ? 'border-[#14532D] text-[#14532D]'
              : 'border-transparent text-[#57534E]'
          }`}
        >
          Scenario Simulations ({PRACTICE_SCENARIOS.length})
        </button>
        <button
          type="button"
          onClick={() => setTab('cards')}
          className={`px-4 py-2.5 text-sm font-medium border-b-2 cursor-pointer ${
            tab === 'cards'
              ? 'border-[#14532D] text-[#14532D]'
              : 'border-transparent text-[#57534E]'
          }`}
        >
          Quick Rights Cards ({quickCards.length})
        </button>
      </div>

      {tab === 'practice' ? (
        <div className="grid lg:grid-cols-12 gap-6 items-start">
          <div className="lg:col-span-4 border border-[#D6CEBE] bg-[#FBF9F5] divide-y divide-[#D6CEBE]">
            {PRACTICE_SCENARIOS.map((s) => (
              <button
                key={s.id}
                type="button"
                onClick={() => {
                  setActiveScenarioId(s.id);
                  setSelectedChoiceId(null);
                }}
                className={`w-full p-4 text-left cursor-pointer ${
                  s.id === scenario.id
                    ? 'bg-[#14532D] text-[#F7F4EE]'
                    : 'hover:bg-[#EBE6DF]/60 text-[#1C1917]'
                }`}
              >
                <div className="font-mono text-[10px] uppercase opacity-75">{s.agencyId}</div>
                <div className="font-medium text-sm mt-0.5">{s.title}</div>
              </button>
            ))}
          </div>

          <article className="lg:col-span-8 border border-[#1C1917]/20 bg-white p-5 sm:p-6 space-y-5">
            <div className="flex flex-wrap items-center justify-between gap-2 border-b border-[#D6CEBE] pb-3">
              <h2 className="font-display text-2xl font-semibold text-[#1C1917]">
                {scenario.title}
              </h2>
              <StatusTag
                label={scenario.reviewStatus}
                tone={reviewStatusTone(scenario.reviewStatus)}
              />
            </div>

            <div className="space-y-1.5">
              <div className="font-mono text-[10px] uppercase tracking-wider text-[#78716C]">
                Situation
              </div>
              <p className="text-base text-[#1C1917] leading-relaxed">{scenario.situation}</p>
            </div>

            <div className="space-y-2.5">
              <div className="text-sm font-medium text-[#1C1917]">{scenario.prompt}</div>
              <div className="space-y-2">
                {scenario.choices.map((ch) => {
                  const chosen = ch.id === selectedChoiceId;
                  return (
                    <button
                      key={ch.id}
                      type="button"
                      onClick={() => setSelectedChoiceId(ch.id)}
                      className={`w-full border p-3.5 text-left text-sm transition-colors cursor-pointer ${
                        chosen
                          ? ch.outcome === 'recommended'
                            ? 'border-[#14532D] bg-[#14532D]/10 text-[#1C1917]'
                            : 'border-[#9A3412] bg-[#9A3412]/10 text-[#1C1917]'
                          : 'border-[#D6CEBE] bg-[#FBF9F5] hover:border-[#14532D] text-[#1C1917]'
                      }`}
                    >
                      {ch.label}
                    </button>
                  );
                })}
              </div>
            </div>

            {selectedChoice && (
              <div
                className={`border p-4 space-y-3 ${
                  selectedChoice.outcome === 'recommended'
                    ? 'border-[#14532D]/40 bg-[#14532D]/6'
                    : 'border-[#9A3412]/40 bg-[#9A3412]/6'
                }`}
              >
                <div className="flex items-center gap-2 font-mono text-xs uppercase font-semibold">
                  <CheckCircle2
                    className={`w-4 h-4 ${
                      selectedChoice.outcome === 'recommended'
                        ? 'text-[#14532D]'
                        : 'text-[#9A3412]'
                    }`}
                  />
                  <span>
                    {selectedChoice.outcome === 'recommended'
                      ? 'Safer, calm approach'
                      : selectedChoice.outcome === 'caution'
                        ? 'Needs jurisdictional care'
                        : 'Higher risk — avoid'}
                  </span>
                </div>
                <p className="text-sm text-[#1C1917] leading-relaxed">{selectedChoice.feedback}</p>
                {selectedChoice.suggestedWording && (
                  <blockquote className="border-l-2 border-[#14532D] pl-3 font-display italic text-base text-[#1C1917]">
                    “{selectedChoice.suggestedWording}”
                  </blockquote>
                )}
              </div>
            )}

            <div className="border-t border-[#D6CEBE] pt-4 text-xs text-[#57534E] space-y-1.5">
              <div>
                <strong className="text-[#1C1917]">Status note:</strong> {scenario.legalPositionNote}
              </div>
              <div>
                <strong className="text-[#1C1917]">Research refs:</strong>{' '}
                <span className="font-mono">{scenario.researchRefs.join(', ')}</span>
              </div>
            </div>
          </article>
        </div>
      ) : (
        <div className="space-y-6">
          <div className="grid md:grid-cols-2 gap-4">
            {quickCards.map((card) => (
              <article
                key={card.id}
                className="border border-[#D6CEBE] bg-white p-5 flex flex-col justify-between gap-4"
              >
                <div className="space-y-2">
                  <div className="flex items-start justify-between gap-2">
                    <h2 className="font-display text-lg font-semibold text-[#1C1917]">
                      {card.topic}
                    </h2>
                    <button
                      type="button"
                      onClick={() => toggleSave(card.id)}
                      className={`p-1.5 border cursor-pointer ${
                        card.saved
                          ? 'border-[#14532D] bg-[#14532D] text-[#F7F4EE]'
                          : 'border-[#D6CEBE] text-[#78716C]'
                      }`}
                      title={card.saved ? 'Saved to Home' : 'Bookmark to Home'}
                    >
                      <Bookmark className="w-3.5 h-3.5" />
                    </button>
                  </div>
                  <p className="text-sm text-[#1C1917] leading-relaxed">{card.shortPosition}</p>
                  <p className="text-xs text-[#57534E] leading-relaxed">{card.qualification}</p>
                </div>

                <div className="border-t border-[#D6CEBE] pt-3 flex flex-wrap items-center justify-between gap-2 text-[11px] font-mono text-[#78716C]">
                  <span>
                    {card.jurisdiction} · {card.sourceLabel}
                  </span>
                  {card.isUserCreated && (
                    <button
                      type="button"
                      onClick={() =>
                        setQuickCards((prev) => prev.filter((c) => c.id !== card.id))
                      }
                      className="text-[#9A3412] flex items-center gap-1 cursor-pointer"
                    >
                      <Trash2 className="w-3 h-3" /> Delete
                    </button>
                  )}
                </div>
              </article>
            ))}
          </div>

          <form
            onSubmit={handleAddCard}
            className="border border-[#D6CEBE] bg-[#FBF9F5] p-5 space-y-3 max-w-2xl"
          >
            <h3 className="font-display text-lg font-medium text-[#1C1917] flex items-center gap-2">
              <Plus className="w-4 h-4 text-[#14532D]" /> Create Offline Study Card
            </h3>
            <div className="grid sm:grid-cols-3 gap-2">
              <input
                type="text"
                required
                value={newTopic}
                onChange={(e) => setNewTopic(e.target.value)}
                placeholder="Topic title"
                className="sm:col-span-2 border border-[#D6CEBE] bg-white px-3 py-2 text-sm"
              />
              <input
                type="text"
                value={newJurisdiction}
                onChange={(e) => setNewJurisdiction(e.target.value)}
                placeholder="NG or NG-LA"
                className="border border-[#D6CEBE] bg-white px-3 py-2 text-sm font-mono"
              />
            </div>
            <textarea
              required
              rows={2}
              value={newPosition}
              onChange={(e) => setNewPosition(e.target.value)}
              placeholder="Concise summary or reminder…"
              className="w-full border border-[#D6CEBE] bg-white px-3 py-2 text-sm"
            />
            <input
              type="text"
              value={newSource}
              onChange={(e) => setNewSource(e.target.value)}
              placeholder="Source citation / URL (optional)"
              className="w-full border border-[#D6CEBE] bg-white px-3 py-2 text-sm"
            />
            <button
              type="submit"
              className="bg-[#14532D] hover:bg-[#114224] text-[#F7F4EE] px-4 py-2 text-xs font-medium cursor-pointer"
            >
              Save card offline
            </button>
          </form>
        </div>
      )}
    </div>
  );
};
