import React, { useEffect, useRef, useState } from 'react';
import {
  CheckCircle2,
  Download,
  FileCheck,
  MapPin,
  Mic,
  ShieldAlert,
  Square,
  Trash2,
  Upload,
  Video,
} from 'lucide-react';
import type { IncidentReport, RecordingMetadata } from '../types/handbook';
import {
  formatBytes,
  formatDuration,
  sha256HexFromBlob,
  sha256HexFromText,
} from '../lib/crypto';
import { deleteMediaBlob, getMediaBlob, saveMediaBlob } from '../lib/mediaDb';
import { StatusTag } from './StatusTag';

interface RightsRecorderViewProps {
  recordings: RecordingMetadata[];
  setRecordings: React.Dispatch<React.SetStateAction<RecordingMetadata[]>>;
  incidents: IncidentReport[];
  setIncidents: React.Dispatch<React.SetStateAction<IncidentReport[]>>;
}

export const RightsRecorderView: React.FC<RightsRecorderViewProps> = ({
  recordings,
  setRecordings,
  incidents,
  setIncidents,
}) => {
  const [mode, setMode] = useState<'audio' | 'video'>('audio');
  const [isRecording, setIsRecording] = useState(false);
  const [elapsedSec, setElapsedSec] = useState(0);
  const [captureLocation, setCaptureLocation] = useState(false);
  const [statusMessage, setStatusMessage] = useState<string | null>(null);
  const [errorMessage, setErrorMessage] = useState<string | null>(null);
  const [verifyMessage, setVerifyMessage] = useState<{ id: string; ok: boolean; text: string } | null>(null);

  // External file hash tool
  const [externalFileResult, setExternalFileResult] = useState<{
    name: string;
    size: number;
    hash: string;
  } | null>(null);

  // Separate incident narrative report state (never alters original media — D-053)
  const [incTitle, setIncTitle] = useState('');
  const [incAgency, setIncAgency] = useState('Nigeria Police Force');
  const [incLocation, setIncLocation] = useState('');
  const [incNarrative, setIncNarrative] = useState('');
  const [incLinkedId, setIncLinkedId] = useState('');

  const mediaRecorderRef = useRef<MediaRecorder | null>(null);
  const streamRef = useRef<MediaStream | null>(null);
  const videoPreviewRef = useRef<HTMLVideoElement | null>(null);
  const chunksRef = useRef<Blob[]>([]);
  const timerRef = useRef<number | null>(null);
  const startedAtRef = useRef<number>(0);

  useEffect(() => {
    return () => {
      if (timerRef.current) window.clearInterval(timerRef.current);
      if (streamRef.current) {
        streamRef.current.getTracks().forEach((t) => t.stop());
      }
    };
  }, []);

  const stopStream = () => {
    if (streamRef.current) {
      streamRef.current.getTracks().forEach((t) => t.stop());
      streamRef.current = null;
    }
    if (videoPreviewRef.current) {
      videoPreviewRef.current.srcObject = null;
    }
  };

  const getOptionalCoords = async (): Promise<{
    latitude?: number;
    longitude?: number;
    accuracyMeters?: number;
  }> => {
    if (!captureLocation || !('geolocation' in navigator)) return {};
    return new Promise((resolve) => {
      navigator.geolocation.getCurrentPosition(
        (pos) =>
          resolve({
            latitude: pos.coords.latitude,
            longitude: pos.coords.longitude,
            accuracyMeters: pos.coords.accuracy,
          }),
        () => resolve({}),
        { enableHighAccuracy: false, timeout: 4000 }
      );
    });
  };

  const startRecording = async () => {
    setErrorMessage(null);
    setStatusMessage(null);
    if (!navigator.mediaDevices?.getUserMedia || typeof MediaRecorder === 'undefined') {
      setErrorMessage(
        'This browser does not support MediaRecorder. You can still hash and log an existing file below.'
      );
      return;
    }
    try {
      const stream = await navigator.mediaDevices.getUserMedia({
        audio: true,
        video: mode === 'video',
      });
      streamRef.current = stream;
      if (mode === 'video' && videoPreviewRef.current) {
        videoPreviewRef.current.srcObject = stream;
        await videoPreviewRef.current.play().catch(() => undefined);
      }

      const recorder = new MediaRecorder(stream);
      chunksRef.current = [];
      mediaRecorderRef.current = recorder;
      startedAtRef.current = Date.now();
      setElapsedSec(0);

      recorder.ondataavailable = (ev) => {
        if (ev.data.size > 0) chunksRef.current.push(ev.data);
      };

      recorder.onstop = async () => {
        if (timerRef.current) {
          window.clearInterval(timerRef.current);
          timerRef.current = null;
        }
        const durationSec = Math.max(1, Math.round((Date.now() - startedAtRef.current) / 1000));
        const mimeType = recorder.mimeType || (mode === 'video' ? 'video/webm' : 'audio/webm');
        const blob = new Blob(chunksRef.current, { type: mimeType });
        stopStream();
        setIsRecording(false);

        const hash = await sha256HexFromBlob(blob);
        const coords = await getOptionalCoords();
        const id = `rec-${Date.now()}`;
        const nowIso = new Date().toISOString();

        let hasBlob = false;
        try {
          await saveMediaBlob(id, blob);
          hasBlob = true;
        } catch {
          hasBlob = false;
        }

        const meta: RecordingMetadata = {
          id,
          title: `${mode === 'video' ? 'Video' : 'Audio'} capture (${new Date().toLocaleString()})`,
          kind: mode,
          mimeType,
          fileSizeBytes: blob.size,
          durationSec,
          createdAt: nowIso,
          sha256: hash,
          locationEnabled: captureLocation && typeof coords.latitude === 'number',
          ...coords,
          hasBlob,
          exportLog: [
            {
              id: `log-${Date.now()}`,
              timestamp: nowIso,
              action: 'hashed_at_capture',
              detail: `Original ${formatBytes(blob.size)} hashed locally with SHA-256.`,
            },
          ],
        };

        setRecordings((prev) => [meta, ...prev]);
        setStatusMessage(`Saved locally & hashed (${hash.slice(0, 12)}…). Nothing uploaded.`);
      };

      recorder.start(500);
      setIsRecording(true);
      timerRef.current = window.setInterval(() => {
        setElapsedSec(Math.round((Date.now() - startedAtRef.current) / 1000));
      }, 500);
    } catch (err) {
      stopStream();
      setIsRecording(false);
      setErrorMessage(
        `Could not start ${mode} recording: ${err instanceof Error ? err.message : 'permission denied'}. You can still hash any existing file below.`
      );
    }
  };

  const stopRecording = () => {
    if (mediaRecorderRef.current && mediaRecorderRef.current.state !== 'inactive') {
      mediaRecorderRef.current.stop();
    }
  };

  const handleExternalFileHash = async (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (!file) return;
    const hash = await sha256HexFromBlob(file);
    setExternalFileResult({ name: file.name, size: file.size, hash });
  };

  const handleReverify = async (rec: RecordingMetadata) => {
    const blob = await getMediaBlob(rec.id).catch(() => null);
    if (!blob) {
      setVerifyMessage({
        id: rec.id,
        ok: false,
        text: 'Original media blob unavailable in IndexedDB.',
      });
      return;
    }
    const recomputed = await sha256HexFromBlob(blob);
    const ok = recomputed === rec.sha256;
    const nowIso = new Date().toISOString();
    setRecordings((prev) =>
      prev.map((r) =>
        r.id === rec.id
          ? {
              ...r,
              exportLog: [
                ...r.exportLog,
                {
                  id: `log-${Date.now()}`,
                  timestamp: nowIso,
                  action: 'hash_reverified',
                  detail: ok
                    ? 'Re-verified SHA-256 matches original capture hash.'
                    : 'MISMATCH detected against original capture hash.',
                },
              ],
            }
          : r
      )
    );
    setVerifyMessage({
      id: rec.id,
      ok,
      text: ok
        ? 'Integrity check passed: SHA-256 matches original capture.'
        : 'WARNING: File hash does not match original capture hash.',
    });
  };

  const handleDownloadMedia = async (rec: RecordingMetadata) => {
    const blob = await getMediaBlob(rec.id).catch(() => null);
    if (!blob) return;
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = `${rec.id}.${rec.mimeType.includes('mp4') ? 'mp4' : 'webm'}`;
    a.click();
    URL.revokeObjectURL(url);

    setRecordings((prev) =>
      prev.map((r) =>
        r.id === rec.id
          ? {
              ...r,
              exportLog: [
                ...r.exportLog,
                {
                  id: `log-${Date.now()}`,
                  timestamp: new Date().toISOString(),
                  action: 'media_downloaded',
                  detail: 'Exported unmodified copy to device downloads.',
                },
              ],
            }
          : r
      )
    );
  };

  const handleExportEvidencePackage = async (rec: RecordingMetadata) => {
    const linkedIncident = incidents.find((i) => i.linkedRecordingIds.includes(rec.id));
    const payload = {
      package_type: 'citizens_handbook_evidence_manifest',
      package_version: '0.1.0',
      generated_at: new Date().toISOString(),
      notice:
        'A SHA-256 hash demonstrates file integrity relative to the time it was calculated. It does NOT prove truth, completeness, unaltered state before capture, or automatic court admissibility (D-051).',
      recording: {
        id: rec.id,
        title: rec.title,
        kind: rec.kind,
        mime_type: rec.mimeType,
        file_size_bytes: rec.fileSizeBytes,
        duration_sec: rec.durationSec,
        created_at: rec.createdAt,
        sha256: rec.sha256,
        ...(rec.locationEnabled
          ? {
              optional_location: {
                latitude: rec.latitude,
                longitude: rec.longitude,
                accuracy_meters: rec.accuracyMeters,
              },
            }
          : {}),
      },
      incident_statement_separate: linkedIncident ?? null,
      export_transfer_log: rec.exportLog,
      privacy_note: 'Private Ask-the-Law queries and unlinked location history are NOT attached.',
    };
    const json = JSON.stringify(payload, null, 2);
    const manifestHash = await sha256HexFromText(json);
    const blob = new Blob([JSON.stringify({ ...payload, manifest_sha256: manifestHash }, null, 2)], {
      type: 'application/json',
    });
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = `${rec.id}-evidence-manifest.json`;
    a.click();
    URL.revokeObjectURL(url);

    setRecordings((prev) =>
      prev.map((r) =>
        r.id === rec.id
          ? {
              ...r,
              exportLog: [
                ...r.exportLog,
                {
                  id: `log-${Date.now()}`,
                  timestamp: new Date().toISOString(),
                  action: 'manifest_exported',
                  detail: `Exported JSON evidence manifest (${manifestHash.slice(0, 10)}…).`,
                },
              ],
            }
          : r
      )
    );
  };

  const handleDeleteRecording = async (id: string) => {
    await deleteMediaBlob(id).catch(() => undefined);
    setRecordings((prev) => prev.filter((r) => r.id !== id));
    if (verifyMessage?.id === id) setVerifyMessage(null);
  };

  const handleSaveIncident = (e: React.FormEvent) => {
    e.preventDefault();
    if (!incTitle.trim() || !incNarrative.trim()) return;
    const nowIso = new Date().toISOString();
    const report: IncidentReport = {
      id: `inc-${Date.now()}`,
      title: incTitle.trim(),
      occurredAt: nowIso,
      agencyLabel: incAgency,
      locationText: incLocation.trim(),
      narrative: incNarrative.trim(),
      linkedRecordingIds: incLinkedId ? [incLinkedId] : [],
      updatedAt: nowIso,
    };
    setIncidents((prev) => [report, ...prev]);
    setIncTitle('');
    setIncLocation('');
    setIncNarrative('');
    setIncLinkedId('');
  };

  return (
    <div className="space-y-6">
      <header className="border-b border-[#D6CEBE] pb-5 space-y-2">
        <div className="flex flex-wrap items-center gap-2">
          <StatusTag label="Local-only storage (§12)" tone="forest" />
          <StatusTag label="Zero default upload" tone="ink" />
          <StatusTag label="Originals never altered" tone="terracotta" />
        </div>
        <h1 className="font-display text-3xl font-semibold text-[#1C1917]">Rights Recorder</h1>
        <p className="text-sm text-[#57534E] max-w-3xl leading-relaxed">
          Preserve audio/video captures locally in your browser (IndexedDB), generate real SHA-256
          hashes, keep an export/transfer log, and store separate factual incident notes.
        </p>
      </header>

      {/* Safety + Hash Disclaimer */}
      <div className="grid md:grid-cols-2 gap-3 text-xs leading-relaxed">
        <div className="border border-[#9A3412]/35 bg-[#9A3412]/8 p-3.5 flex items-start gap-2.5 text-[#1C1917]">
          <ShieldAlert className="w-4 h-4 text-[#9A3412] shrink-0 mt-0.5" />
          <div>
            <strong className="text-[#9A3412]">Safety first (D-052):</strong> Never endanger
            yourself to record an encounter or physically resist confiscation.
          </div>
        </div>
        <div className="border border-[#D6CEBE] bg-[#EBE6DF]/60 p-3.5 text-[#57534E]">
          <strong className="text-[#1C1917]">Hash limit (D-051):</strong> A SHA-256 hash shows
          whether a file changed after hashing. It does <strong>not</strong> prove truth,
          completeness, or automatic court admissibility (see RQ-008).
        </div>
      </div>

      {/* Capture Panel + External File Hasher */}
      <div className="grid lg:grid-cols-12 gap-5">
        <section className="lg:col-span-7 border border-[#1C1917]/20 bg-white p-5 space-y-4">
          <div className="flex flex-wrap items-center justify-between gap-2">
            <h2 className="font-display text-xl font-medium text-[#1C1917]">Capture New Evidence</h2>
            <div className="flex border border-[#D6CEBE]">
              <button
                type="button"
                disabled={isRecording}
                onClick={() => setMode('audio')}
                className={`px-3 py-1.5 text-xs font-medium flex items-center gap-1.5 cursor-pointer ${
                  mode === 'audio' ? 'bg-[#14532D] text-[#F7F4EE]' : 'text-[#57534E]'
                }`}
              >
                <Mic className="w-3.5 h-3.5" /> Audio
              </button>
              <button
                type="button"
                disabled={isRecording}
                onClick={() => setMode('video')}
                className={`px-3 py-1.5 text-xs font-medium flex items-center gap-1.5 cursor-pointer ${
                  mode === 'video' ? 'bg-[#14532D] text-[#F7F4EE]' : 'text-[#57534E]'
                }`}
              >
                <Video className="w-3.5 h-3.5" /> Video
              </button>
            </div>
          </div>

          {mode === 'video' && (
            <video
              ref={videoPreviewRef}
              muted
              playsInline
              className="w-full h-44 bg-[#0D1410] object-cover border border-[#D6CEBE]"
            />
          )}

          <label className="flex items-center gap-2 text-xs text-[#57534E] cursor-pointer">
            <input
              type="checkbox"
              checked={captureLocation}
              onChange={(e) => setCaptureLocation(e.target.checked)}
              disabled={isRecording}
            />
            <MapPin className="w-3.5 h-3.5" />
            <span>Attach optional location metadata at capture (off by default)</span>
          </label>

          <div className="flex flex-wrap items-center gap-3">
            {!isRecording ? (
              <button
                type="button"
                onClick={startRecording}
                className="bg-[#9A3412] hover:bg-[#7C2D12] text-[#F7F4EE] px-5 py-3 text-sm font-medium flex items-center gap-2 cursor-pointer"
              >
                {mode === 'video' ? <Video className="w-4 h-4" /> : <Mic className="w-4 h-4" />}
                <span>Start local {mode} recording</span>
              </button>
            ) : (
              <button
                type="button"
                onClick={stopRecording}
                className="bg-[#1C1917] text-[#F7F4EE] px-5 py-3 text-sm font-medium flex items-center gap-2 cursor-pointer"
              >
                <Square className="w-4 h-4 fill-current text-[#FCD34D]" />
                <span>Stop &amp; hash ({formatDuration(elapsedSec)})</span>
              </button>
            )}
          </div>

          {statusMessage && (
            <div className="border border-[#14532D]/35 bg-[#14532D]/8 p-3 text-xs text-[#14532D] font-mono">
              {statusMessage}
            </div>
          )}
          {errorMessage && (
            <div className="border border-[#9A3412]/35 bg-[#9A3412]/8 p-3 text-xs text-[#9A3412]">
              {errorMessage}
            </div>
          )}
        </section>

        {/* Hash an existing file offline */}
        <section className="lg:col-span-5 border border-[#D6CEBE] bg-[#FBF9F5] p-5 space-y-3">
          <h2 className="font-display text-lg font-medium text-[#1C1917] flex items-center gap-2">
            <FileCheck className="w-4 h-4 text-[#14532D]" />
            Hash Existing File Offline
          </h2>
          <p className="text-xs text-[#57534E] leading-relaxed">
            Compute a SHA-256 checksum on any photo, audio, video, or PDF directly on your device.
            The file is never uploaded.
          </p>
          <label className="border border-dashed border-[#1C1917]/30 bg-white hover:border-[#14532D] p-4 flex flex-col items-center justify-center gap-1.5 text-xs text-[#57534E] cursor-pointer">
            <Upload className="w-4 h-4 text-[#14532D]" />
            <span>Choose a local file to compute SHA-256</span>
            <input type="file" onChange={handleExternalFileHash} className="hidden" />
          </label>
          {externalFileResult && (
            <div className="border border-[#14532D]/30 bg-white p-3 space-y-1 text-xs">
              <div className="font-medium text-[#1C1917] truncate">{externalFileResult.name}</div>
              <div className="text-[#78716C]">{formatBytes(externalFileResult.size)}</div>
              <div className="font-mono text-[10px] break-all text-[#14532D] bg-[#14532D]/5 p-2">
                {externalFileResult.hash}
              </div>
            </div>
          )}
        </section>
      </div>

      {/* Saved Original Recordings */}
      <section className="space-y-3">
        <h2 className="font-display text-xl font-medium text-[#1C1917] border-b border-[#D6CEBE] pb-2">
          Preserved Originals ({recordings.length})
        </h2>
        {recordings.length === 0 ? (
          <div className="border border-[#D6CEBE] bg-[#FBF9F5] p-6 text-sm text-[#57534E]">
            No local captures recorded yet. Captures stay strictly inside your browser storage.
          </div>
        ) : (
          <div className="space-y-3">
            {recordings.map((rec) => (
              <article key={rec.id} className="border border-[#D6CEBE] bg-white p-4 space-y-3">
                <div className="flex flex-wrap items-start justify-between gap-2">
                  <div>
                    <div className="font-medium text-sm text-[#1C1917]">{rec.title}</div>
                    <div className="font-mono text-[11px] text-[#78716C]">
                      {rec.kind.toUpperCase()} · {formatDuration(rec.durationSec)} ·{' '}
                      {formatBytes(rec.fileSizeBytes)} · {new Date(rec.createdAt).toLocaleString()}
                    </div>
                  </div>
                  <StatusTag
                    label={rec.locationEnabled ? 'GPS opted-in' : 'No GPS attached'}
                    tone="neutral"
                  />
                </div>

                <div className="font-mono text-[11px] bg-[#1C1917] text-[#86EFAC] px-3 py-2 break-all">
                  SHA-256: {rec.sha256}
                </div>

                <div className="flex flex-wrap gap-2">
                  <button
                    type="button"
                    onClick={() => handleReverify(rec)}
                    className="border border-[#14532D]/40 text-[#14532D] hover:bg-[#14532D]/10 px-3 py-1.5 text-xs font-medium flex items-center gap-1 cursor-pointer"
                  >
                    <CheckCircle2 className="w-3.5 h-3.5" /> Re-verify hash
                  </button>
                  <button
                    type="button"
                    onClick={() => handleExportEvidencePackage(rec)}
                    className="bg-[#14532D] text-[#F7F4EE] hover:bg-[#114224] px-3 py-1.5 text-xs font-medium flex items-center gap-1 cursor-pointer"
                  >
                    <Download className="w-3.5 h-3.5" /> Export manifest JSON
                  </button>
                  <button
                    type="button"
                    onClick={() => handleDownloadMedia(rec)}
                    className="border border-[#D6CEBE] text-[#1C1917] hover:bg-[#EBE6DF]/60 px-3 py-1.5 text-xs font-medium cursor-pointer"
                  >
                    Download copy
                  </button>
                  <button
                    type="button"
                    onClick={() => handleDeleteRecording(rec.id)}
                    className="border border-[#9A3412]/35 text-[#9A3412] hover:bg-[#9A3412]/10 px-3 py-1.5 text-xs font-medium flex items-center gap-1 ml-auto cursor-pointer"
                  >
                    <Trash2 className="w-3.5 h-3.5" /> Delete
                  </button>
                </div>

                {verifyMessage?.id === rec.id && (
                  <div
                    className={`text-xs font-mono p-2 border ${
                      verifyMessage.ok
                        ? 'border-[#14532D]/40 bg-[#14532D]/8 text-[#14532D]'
                        : 'border-[#9A3412]/40 bg-[#9A3412]/8 text-[#9A3412]'
                    }`}
                  >
                    {verifyMessage.text}
                  </div>
                )}

                <div className="border-t border-[#D6CEBE] pt-2 text-[11px] text-[#78716C] space-y-1">
                  <div className="font-mono uppercase tracking-wider text-[10px]">
                    Export &amp; integrity log ({rec.exportLog.length})
                  </div>
                  {rec.exportLog.slice(-3).map((ev) => (
                    <div key={ev.id} className="font-mono">
                      {new Date(ev.timestamp).toLocaleTimeString()} · {ev.action}: {ev.detail}
                    </div>
                  ))}
                </div>
              </article>
            ))}
          </div>
        )}
      </section>

      {/* Separate Incident Narrative Report (D-053) */}
      <section className="grid lg:grid-cols-12 gap-5 pt-2">
        <form
          onSubmit={handleSaveIncident}
          className="lg:col-span-6 border border-[#D6CEBE] bg-[#FBF9F5] p-5 space-y-3"
        >
          <h2 className="font-display text-lg font-medium text-[#1C1917]">
            New Separate Incident Report (D-053)
          </h2>
          <p className="text-xs text-[#57534E]">
            Stored separately from original recordings so media hashes remain untouched.
          </p>
          <input
            type="text"
            required
            value={incTitle}
            onChange={(e) => setIncTitle(e.target.value)}
            placeholder="Short title (e.g., Roadside check near junction)"
            className="w-full border border-[#D6CEBE] bg-white px-3 py-2 text-sm"
          />
          <div className="grid sm:grid-cols-2 gap-2">
            <input
              type="text"
              value={incAgency}
              onChange={(e) => setIncAgency(e.target.value)}
              placeholder="Agency"
              className="border border-[#D6CEBE] bg-white px-3 py-2 text-sm"
            />
            <input
              type="text"
              value={incLocation}
              onChange={(e) => setIncLocation(e.target.value)}
              placeholder="State / location (optional)"
              className="border border-[#D6CEBE] bg-white px-3 py-2 text-sm"
            />
          </div>
          {recordings.length > 0 && (
            <select
              value={incLinkedId}
              onChange={(e) => setIncLinkedId(e.target.value)}
              className="w-full border border-[#D6CEBE] bg-white px-3 py-2 text-sm"
            >
              <option value="">No linked recording</option>
              {recordings.map((r) => (
                <option key={r.id} value={r.id}>
                  Link: {r.title}
                </option>
              ))}
            </select>
          )}
          <textarea
            required
            rows={4}
            value={incNarrative}
            onChange={(e) => setIncNarrative(e.target.value)}
            placeholder="Write factual observations only (what was said, time, context)…"
            className="w-full border border-[#D6CEBE] bg-white px-3 py-2 text-sm"
          />
          <button
            type="submit"
            className="bg-[#14532D] hover:bg-[#114224] text-[#F7F4EE] px-4 py-2 text-xs font-medium cursor-pointer"
          >
            Save incident report locally
          </button>
        </form>

        <div className="lg:col-span-6 space-y-3">
          <h2 className="font-display text-lg font-medium text-[#1C1917]">
            Saved Incident Notes ({incidents.length})
          </h2>
          {incidents.length === 0 ? (
            <div className="border border-[#D6CEBE] bg-[#FBF9F5] p-4 text-xs text-[#57534E]">
              No incident notes stored locally. Never use real personal incident data in public
              repository fixtures.
            </div>
          ) : (
            <div className="space-y-2.5">
              {incidents.map((inc) => (
                <article key={inc.id} className="border border-[#D6CEBE] bg-white p-4 space-y-1.5">
                  <div className="flex items-start justify-between gap-2">
                    <h3 className="font-medium text-sm text-[#1C1917]">{inc.title}</h3>
                    <button
                      type="button"
                      onClick={() =>
                        setIncidents((prev) => prev.filter((item) => item.id !== inc.id))
                      }
                      className="text-[#9A3412] hover:underline text-xs cursor-pointer"
                    >
                      Delete
                    </button>
                  </div>
                  <div className="font-mono text-[11px] text-[#78716C]">
                    {inc.agencyLabel} · {inc.locationText || 'Location omitted'} ·{' '}
                    {new Date(inc.occurredAt).toLocaleString()}
                  </div>
                  <p className="text-xs text-[#57534E] leading-relaxed whitespace-pre-wrap">
                    {inc.narrative}
                  </p>
                </article>
              ))}
            </div>
          )}
        </div>
      </section>
    </div>
  );
};
