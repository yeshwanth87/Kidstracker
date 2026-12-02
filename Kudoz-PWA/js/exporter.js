function csvEscape(value) {
  const str = String(value ?? '');
  const needsQuotes = str.includes(',') || str.includes('"') || str.includes('\n') || str.includes('\r');
  return needsQuotes ? `"${str.replace(/"/g, '""')}"` : str;
}

function pad2(n) {
  return String(n).padStart(2, '0');
}

export function buildCsv(profiles, entries) {
  const profileMap = new Map(profiles.map((p) => [p.id, p]));
  const lines = ['Date,Time,Child Name,Type,Behavior,Stars/Zaps,Notes'];

  const sorted = [...entries].sort((a, b) => b.timestamp - a.timestamp);
  for (const entry of sorted) {
    const dt = new Date(entry.timestamp);
    const dateStr = `${dt.getFullYear()}-${pad2(dt.getMonth() + 1)}-${pad2(dt.getDate())}`;
    const timeStr = `${pad2(dt.getHours())}:${pad2(dt.getMinutes())}`;
    const childName = profileMap.get(entry.profileId)?.name ?? 'Unknown';
    const typeStr = entry.points >= 0 ? 'Star (+)' : 'Zap (-)';

    lines.push([
      csvEscape(dateStr),
      csvEscape(timeStr),
      csvEscape(childName),
      csvEscape(typeStr),
      csvEscape(entry.title),
      entry.points,
      csvEscape(entry.notes)
    ].join(','));
  }

  return `${lines.join('\n')}\n`;
}

export function buildBackupJson(profiles, entries, presets) {
  return JSON.stringify(
    {
      schemaVersion: 1,
      exportedAt: Date.now(),
      profiles,
      entries,
      presets
    },
    null,
    2
  );
}

export function parseBackupJson(jsonString) {
  const root = JSON.parse(jsonString);
  if (!root || typeof root !== 'object') {
    throw new Error('Invalid backup JSON file.');
  }

  const now = Date.now();
  const profiles = (Array.isArray(root.profiles) ? root.profiles : []).map((obj) => {
    if (typeof obj.name !== 'string') throw new Error('Invalid profile in backup.');
    return {
      id: Number(obj.id) || 0,
      name: obj.name,
      avatarEmoji: typeof obj.avatarEmoji === 'string' ? obj.avatarEmoji : '🦁',
      accentColorHex: Number(obj.accentColorHex) || 0xFF4F46E5,
      monthlyGoal: Number(obj.monthlyGoal) || 100,
      rewardTitle: typeof obj.rewardTitle === 'string' ? obj.rewardTitle : '',
      createdAt: Number(obj.createdAt) || now
    };
  });

  const entries = (Array.isArray(root.entries) ? root.entries : []).map((obj) => {
    if (typeof obj.title !== 'string' || !Number.isFinite(Number(obj.profileId)) || !Number.isFinite(Number(obj.points))) {
      throw new Error('Invalid entry in backup.');
    }
    return {
      id: Number(obj.id) || 0,
      profileId: Number(obj.profileId),
      title: obj.title,
      points: Number(obj.points),
      notes: typeof obj.notes === 'string' ? obj.notes : '',
      timestamp: Number(obj.timestamp) || now
    };
  });

  const presets = (Array.isArray(root.presets) ? root.presets : []).map((obj) => {
    if (typeof obj.title !== 'string' || !Number.isFinite(Number(obj.defaultPoints))) {
      throw new Error('Invalid preset in backup.');
    }
    return {
      id: Number(obj.id) || 0,
      title: obj.title,
      defaultPoints: Number(obj.defaultPoints),
      emoji: typeof obj.emoji === 'string' ? obj.emoji : '⭐'
    };
  });

  return { profiles, entries, presets };
}

export async function shareOrDownloadFile(fileName, mimeType, content, title) {
  const file = new File([content], fileName, { type: mimeType });
  if (navigator.canShare && navigator.canShare({ files: [file] })) {
    await navigator.share({ title, files: [file] });
    return 'shared';
  }
  const blob = new Blob([content], { type: mimeType });
  const url = URL.createObjectURL(blob);
  const a = document.createElement('a');
  a.href = url;
  a.download = fileName;
  document.body.appendChild(a);
  a.click();
  a.remove();
  setTimeout(() => URL.revokeObjectURL(url), 1000);
  return 'downloaded';
}
