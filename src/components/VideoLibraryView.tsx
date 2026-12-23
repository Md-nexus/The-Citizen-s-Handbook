import React, { useState } from 'react';
import { ExternalLink, Plus, Video } from 'lucide-react';
import type { VideoCatalogItem, VideoVerificationStatus } from '../types/handbook';
import { StatusTag, reviewStatusTone } from './StatusTag';

interface VideoLibraryViewProps {
  videos: VideoCatalogItem[];
  setVideos: React.Dispatch<React.SetStateAction<VideoCatalogItem[]>>;
}

const STATUS_FILTERS: Array<'all' | VideoVerificationStatus> = [
  'all',
  'official',
  'verified',
  'reviewed',
  'community_submitted',
  'disputed',
  'removed',
];

export const VideoLibraryView: React.FC<VideoLibraryViewProps> = ({ videos, setVideos }) => {
  const [filter, setFilter] = useState<'all' | VideoVerificationStatus>('all');
  const [title, setTitle] = useState('');
  const [creator, setCreator] = useState('');
  const [url, setUrl] = useState('');
  const [agencyTag, setAgencyTag] = useState('Police (NPF)');
  const [description, setDescription] = useState('');

  const filtered = videos.filter((v) => (filter === 'all' ? true : v.verificationStatus === filter));

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    if (!title.trim() || !description.trim()) return;
    const item: VideoCatalogItem = {
      id: `vid-sub-${Date.now()}`,
      title: title.trim(),
      description: description.trim(),
      creator: creator.trim() || 'Community contributor',
      sourceUrl: url.trim(),
      agencyTag,
      topicTags: ['community'],
      jurisdiction: 'NG',
      // Community submissions NEVER appear verified automatically (§13.3, D-057).
      verificationStatus: 'community_submitted',
      whatWasChecked: 'Saved locally as unreviewed submission. Not moderated or rights-cleared.',
      licenceStatus: 'unknown',
      contentType: 'educational',
      isUserSubmitted: true,
      addedAt: new Date().toISOString().slice(0, 10),
    };
    setVideos((prev) => [item, ...prev]);
    setTitle('');
    setCreator('');
    setUrl('');
    setDescription('');
  };

  return (
    <div className="space-y-6">
      <header className="border-b border-[#D6CEBE] pb-5 space-y-2">
        <div className="flex flex-wrap items-center gap-2">
          <StatusTag label="6 verification tiers (§13.3)" tone="forest" />
          <StatusTag label="Rights-cleared only (§13.6)" tone="terracotta" />
        </div>
        <h1 className="font-display text-3xl font-semibold text-[#1C1917]">Video Library</h1>
        <p className="text-sm text-[#57534E] max-w-3xl leading-relaxed">
          Educational media supplements verified legal sources — it never replaces statutes or court
          judgments. Public availability online does not grant redistribution rights (T-012).
        </p>
      </header>

      <div className="flex flex-wrap gap-1.5">
        {STATUS_FILTERS.map((s) => (
          <button
            key={s}
            type="button"
            onClick={() => setFilter(s)}
            className={`border px-2.5 py-1 font-mono text-[11px] uppercase cursor-pointer ${
              filter === s
                ? 'border-[#14532D] bg-[#14532D] text-[#F7F4EE]'
                : 'border-[#D6CEBE] bg-[#FBF9F5] text-[#57534E]'
            }`}
          >
            {s}
          </button>
        ))}
      </div>

      <div className="grid md:grid-cols-2 lg:grid-cols-3 gap-4">
        {filtered.length === 0 ? (
          <div className="md:col-span-2 lg:col-span-3 border border-[#D6CEBE] bg-[#FBF9F5] p-6 text-sm text-[#57534E]">
            No entries currently carry status <code className="font-mono">{filter}</code>.
          </div>
        ) : (
          filtered.map((vid) => (
            <article
              key={vid.id}
              className="border border-[#D6CEBE] bg-white p-4 flex flex-col justify-between gap-4"
            >
              <div className="space-y-2.5">
                <div className="flex flex-wrap items-center justify-between gap-2">
                  <StatusTag
                    label={vid.verificationStatus}
                    tone={reviewStatusTone(vid.verificationStatus)}
                  />
                  <span className="font-mono text-[10px] uppercase text-[#78716C]">
                    licence: {vid.licenceStatus}
                  </span>
                </div>
                <div className="h-24 bg-[#EBE6DF] border border-[#D6CEBE] flex items-center justify-center text-[#57534E]">
                  <Video className="w-6 h-6 opacity-60" />
                </div>
                <h2 className="font-display text-lg font-medium text-[#1C1917] leading-snug">
                  {vid.title}
                </h2>
                <p className="text-xs text-[#57534E] leading-relaxed">{vid.description}</p>
                <div className="text-[11px] text-[#1C1917] bg-[#FBF9F5] border border-[#D6CEBE] p-2">
                  <strong>Checked:</strong> {vid.whatWasChecked}
                </div>
              </div>

              <div className="flex items-center justify-between gap-2 pt-2 border-t border-[#D6CEBE] font-mono text-[10px] text-[#78716C]">
                <span>{vid.agencyTag} · {vid.jurisdiction}</span>
                {vid.sourceUrl ? (
                  <a
                    href={vid.sourceUrl}
                    target="_blank"
                    rel="noreferrer"
                    className="text-[#14532D] flex items-center gap-1 hover:underline"
                  >
                    Source <ExternalLink className="w-3 h-3" />
                  </a>
                ) : (
                  <span>No media URL</span>
                )}
              </div>
            </article>
          ))
        )}
      </div>

      {/* Community submission form */}
      <form
        onSubmit={handleSubmit}
        className="border border-[#D6CEBE] bg-[#FBF9F5] p-5 space-y-3 max-w-2xl"
      >
        <h2 className="font-display text-lg font-medium text-[#1C1917] flex items-center gap-2">
          <Plus className="w-4 h-4 text-[#14532D]" /> Log Community Metadata Suggestion (Local)
        </h2>
        <p className="text-xs text-[#57534E]">
          Submissions enter strictly as <code className="font-mono">community_submitted</code> with
          licence <code className="font-mono">unknown</code> until moderated. Nothing is uploaded.
        </p>
        <div className="grid sm:grid-cols-2 gap-2">
          <input
            type="text"
            required
            value={title}
            onChange={(e) => setTitle(e.target.value)}
            placeholder="Video title"
            className="border border-[#D6CEBE] bg-white px-3 py-2 text-sm"
          />
          <input
            type="text"
            value={creator}
            onChange={(e) => setCreator(e.target.value)}
            placeholder="Creator / publisher"
            className="border border-[#D6CEBE] bg-white px-3 py-2 text-sm"
          />
        </div>
        <div className="grid sm:grid-cols-2 gap-2">
          <input
            type="url"
            value={url}
            onChange={(e) => setUrl(e.target.value)}
            placeholder="Original source URL (optional)"
            className="border border-[#D6CEBE] bg-white px-3 py-2 text-sm"
          />
          <input
            type="text"
            value={agencyTag}
            onChange={(e) => setAgencyTag(e.target.value)}
            placeholder="Agency tag"
            className="border border-[#D6CEBE] bg-white px-3 py-2 text-sm"
          />
        </div>
        <textarea
          required
          rows={2}
          value={description}
          onChange={(e) => setDescription(e.target.value)}
          placeholder="Brief description of what educational topic this clip explains…"
          className="w-full border border-[#D6CEBE] bg-white px-3 py-2 text-sm"
        />
        <button
          type="submit"
          className="bg-[#14532D] hover:bg-[#114224] text-[#F7F4EE] px-4 py-2 text-xs font-medium cursor-pointer"
        >
          Add unreviewed catalogue entry
        </button>
      </form>
    </div>
  );
};
