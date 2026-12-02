import { DEFAULT_PRESETS, yearMonthRangeMillis } from './models.js';

const STORAGE_KEY = 'kudoz_store_v1';

function createInitialState() {
  const now = Date.now();
  const presets = DEFAULT_PRESETS.map((p, idx) => ({
    id: idx + 1,
    title: p.title,
    defaultPoints: p.defaultPoints,
    emoji: p.emoji
  }));
  const profiles = [
    {
      id: 1,
      name: 'Leo',
      avatarEmoji: '🦁',
      accentColorHex: 0xFF4F46E5,
      monthlyGoal: 50,
      rewardTitle: 'Weekend Trip to the Zoo',
      createdAt: now
    }
  ];
  const entries = [
    {
      id: 1,
      profileId: 1,
      title: 'Cleaned bedroom & toys',
      points: 5,
      notes: 'Great job tidying up!',
      timestamp: now - 86400000
    },
    {
      id: 2,
      profileId: 1,
      title: 'Helped set the dinner table',
      points: 3,
      notes: 'Very helpful!',
      timestamp: now - 86400000 * 2
    }
  ];

  return {
    profiles,
    entries,
    presets,
    nextProfileId: 2,
    nextEntryId: 3,
    nextPresetId: presets.length + 1
  };
}

export class KudozStore {
  constructor() {
    this.state = this.load();
  }

  load() {
    try {
      const raw = localStorage.getItem(STORAGE_KEY);
      if (!raw) {
        const seeded = createInitialState();
        localStorage.setItem(STORAGE_KEY, JSON.stringify(seeded));
        return seeded;
      }
      const parsed = JSON.parse(raw);
      return {
        profiles: Array.isArray(parsed.profiles) ? parsed.profiles : [],
        entries: Array.isArray(parsed.entries) ? parsed.entries : [],
        presets: Array.isArray(parsed.presets) ? parsed.presets : [],
        nextProfileId: Number(parsed.nextProfileId) || 1,
        nextEntryId: Number(parsed.nextEntryId) || 1,
        nextPresetId: Number(parsed.nextPresetId) || 1
      };
    } catch {
      const seeded = createInitialState();
      localStorage.setItem(STORAGE_KEY, JSON.stringify(seeded));
      return seeded;
    }
  }

  persist() {
    this.state.profiles.sort((a, b) => a.createdAt - b.createdAt);
    this.state.entries.sort((a, b) => b.timestamp - a.timestamp);
    this.state.presets.sort((a, b) => {
      const aPos = a.defaultPoints >= 0;
      const bPos = b.defaultPoints >= 0;
      if (aPos !== bPos) return aPos ? -1 : 1;
      return a.title.localeCompare(b.title);
    });
    localStorage.setItem(STORAGE_KEY, JSON.stringify(this.state));
  }

  getProfiles() {
    return this.state.profiles;
  }

  getPresets() {
    return this.state.presets;
  }

  getEntriesForMonth(profileId, ym) {
    const { start, end } = yearMonthRangeMillis(ym);
    return this.state.entries.filter(
      (e) => e.profileId === profileId && e.timestamp >= start && e.timestamp < end
    );
  }

  getAllEntriesForMonth(ym) {
    const { start, end } = yearMonthRangeMillis(ym);
    return this.state.entries.filter((e) => e.timestamp >= start && e.timestamp < end);
  }

  getBackupSnapshot() {
    return {
      profiles: [...this.state.profiles],
      entries: [...this.state.entries],
      presets: [...this.state.presets]
    };
  }

  replaceAllData(backup) {
    let maxPid = 0;
    const idMap = new Map();
    const profiles = backup.profiles.map((p) => {
      const id = p.id > 0 ? p.id : ++maxPid;
      maxPid = Math.max(maxPid, id);
      idMap.set(p.id, id);
      return { ...p, id };
    });

    let maxEid = 0;
    const entries = backup.entries.map((e) => {
      const id = e.id > 0 ? e.id : ++maxEid;
      maxEid = Math.max(maxEid, id);
      const profileId = idMap.get(e.profileId) ?? e.profileId;
      return { ...e, id, profileId };
    });

    let maxPrId = 0;
    const presets = backup.presets.map((pr) => {
      const id = pr.id > 0 ? pr.id : ++maxPrId;
      maxPrId = Math.max(maxPrId, id);
      return { ...pr, id };
    });

    this.state = {
      profiles,
      entries,
      presets,
      nextProfileId: maxPid + 1,
      nextEntryId: maxEid + 1,
      nextPresetId: maxPrId + 1
    };
    this.persist();
  }

  addProfile({ name, avatarEmoji, accentColorHex, monthlyGoal, rewardTitle }) {
    const id = this.state.nextProfileId++;
    this.state.profiles.push({
      id,
      name: name.trim().slice(0, 80),
      avatarEmoji: (avatarEmoji || '🦁').slice(0, 16),
      accentColorHex: Number(accentColorHex) || 0xFF4F46E5,
      monthlyGoal: Math.min(Math.max(Number(monthlyGoal) || 100, 10), 100000),
      rewardTitle: (rewardTitle || '').trim().slice(0, 120),
      createdAt: Date.now()
    });
    this.persist();
    return id;
  }

  updateProfile(profile) {
    const idx = this.state.profiles.findIndex((p) => p.id === profile.id);
    if (idx === -1) return;
    this.state.profiles[idx] = {
      ...this.state.profiles[idx],
      name: profile.name.trim().slice(0, 80),
      avatarEmoji: (profile.avatarEmoji || '🦁').slice(0, 16),
      accentColorHex: Number(profile.accentColorHex) || 0xFF4F46E5,
      monthlyGoal: Math.min(Math.max(Number(profile.monthlyGoal) || 100, 10), 100000),
      rewardTitle: (profile.rewardTitle || '').trim().slice(0, 120)
    };
    this.persist();
  }

  deleteProfile(profileId) {
    this.state.profiles = this.state.profiles.filter((p) => p.id !== profileId);
    this.state.entries = this.state.entries.filter((e) => e.profileId !== profileId);
    this.persist();
  }

  addEntry({ profileId, title, points, notes, timestamp }) {
    const safePoints = Math.min(Math.max(Number(points) || 0, -1000), 1000);
    if (safePoints === 0) return null;
    const id = this.state.nextEntryId++;
    this.state.entries.push({
      id,
      profileId,
      title: title.trim().slice(0, 120),
      points: safePoints,
      notes: (notes || '').trim().slice(0, 1000),
      timestamp: Math.max(Number(timestamp) || Date.now(), 0)
    });
    this.persist();
    return id;
  }

  updateEntry(entry) {
    const idx = this.state.entries.findIndex((e) => e.id === entry.id);
    if (idx === -1) return;
    const safePoints = Math.min(Math.max(Number(entry.points) || 0, -1000), 1000);
    if (safePoints === 0) return;
    this.state.entries[idx] = {
      ...this.state.entries[idx],
      title: entry.title.trim().slice(0, 120),
      points: safePoints,
      notes: (entry.notes || '').trim().slice(0, 1000),
      timestamp: Math.max(Number(entry.timestamp) || Date.now(), 0)
    };
    this.persist();
  }

  deleteEntry(entryId) {
    this.state.entries = this.state.entries.filter((e) => e.id !== entryId);
    this.persist();
  }

  addPreset({ title, defaultPoints, emoji }) {
    const safePoints = Math.min(Math.max(Number(defaultPoints) || 0, -1000), 1000);
    if (safePoints === 0) return null;
    const id = this.state.nextPresetId++;
    this.state.presets.push({
      id,
      title: title.trim().slice(0, 120),
      defaultPoints: safePoints,
      emoji: (emoji || (safePoints > 0 ? '⭐' : '⚡')).slice(0, 16)
    });
    this.persist();
    return id;
  }

  deletePreset(presetId) {
    this.state.presets = this.state.presets.filter((p) => p.id !== presetId);
    this.persist();
  }
}
