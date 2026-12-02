import { ALL_88_CONSTELLATIONS } from '../data/constellations.js';

export const PROFILE_AVATARS = [
  '🦁', '🦄', '🚀', '🦖', '🦋', '🐼',
  '🦊', '🌟', '🐱', '🐶', '🎨', '⚽',
  '🐰', '🐙', '🤖', '🌈'
];

export const PROFILE_ACCENT_COLORS = [
  0xFF4F46E5, // Indigo
  0xFF0EA5E9, // Sky Blue
  0xFF10B981, // Emerald
  0xFFF59E0B, // Amber
  0xFFEC4899, // Pink
  0xFF8B5CF6, // Violet
  0xFFEF4444, // Coral Red
  0xFF14B8A6  // Teal
];

export const DEFAULT_PRESETS = [
  { title: 'Finished Homework', defaultPoints: 15, emoji: '📚' },
  { title: 'Cleaned Room', defaultPoints: 15, emoji: '🧹' },
  { title: 'Brushed Teeth', defaultPoints: 5, emoji: '🪥' },
  { title: 'Kind Words & Sharing', defaultPoints: 10, emoji: '💛' },
  { title: 'Helped with Chores', defaultPoints: 10, emoji: '🤝' },
  { title: 'Ate Healthy Meal', defaultPoints: 10, emoji: '🥦' },
  { title: 'Bedtime on Time', defaultPoints: 10, emoji: '🌙' },
  { title: 'Reading Time', defaultPoints: 10, emoji: '📖' },

  { title: 'Too Much Screen Time', defaultPoints: -10, emoji: '📱' },
  { title: 'Tantrum or Yelling', defaultPoints: -15, emoji: '⚡' },
  { title: 'Refused Chores', defaultPoints: -10, emoji: '🙅' },
  { title: 'Unkind Words / Fighting', defaultPoints: -15, emoji: '🌩️' },
  { title: 'Left Mess Behind', defaultPoints: -5, emoji: '🧸' },
  { title: 'Stayed Up Past Bedtime', defaultPoints: -10, emoji: '🦉' }
];

export function argbHexToCss(argbHex) {
  const num = Number(argbHex) >>> 0;
  const r = (num >> 16) & 0xff;
  const g = (num >> 8) & 0xff;
  const b = num & 0xff;
  return `rgb(${r}, ${g}, ${b})`;
}

export function argbHexToDarkerCss(argbHex, factor = 0.72) {
  const num = Number(argbHex) >>> 0;
  const r = Math.round(((num >> 16) & 0xff) * factor);
  const g = Math.round(((num >> 8) & 0xff) * factor);
  const b = Math.round((num & 0xff) * factor);
  return `rgb(${r}, ${g}, ${b})`;
}

export function argbHexToRgba(argbHex, alpha = 0.18) {
  const num = Number(argbHex) >>> 0;
  const r = (num >> 16) & 0xff;
  const g = (num >> 8) & 0xff;
  const b = num & 0xff;
  return `rgba(${r}, ${g}, ${b}, ${alpha})`;
}

export function currentYearMonth() {
  const d = new Date();
  return { year: d.getFullYear(), month: d.getMonth() + 1 };
}

export function shiftYearMonth(ym, deltaMonths) {
  const total = ym.year * 12 + (ym.month - 1) + deltaMonths;
  const year = Math.floor(total / 12);
  const month = (((total % 12) + 12) % 12) + 1;
  return { year, month };
}

export function compareYearMonth(a, b) {
  if (a.year !== b.year) return a.year - b.year;
  return a.month - b.month;
}

export function yearMonthRangeMillis(ym) {
  const start = new Date(ym.year, ym.month - 1, 1, 0, 0, 0, 0).getTime();
  const end = new Date(ym.year, ym.month, 1, 0, 0, 0, 0).getTime();
  return { start, end };
}

export function formatMonthYear(ym) {
  const d = new Date(ym.year, ym.month - 1, 1);
  return d.toLocaleDateString(undefined, { month: 'long', year: 'numeric' });
}

export function formatMonthName(monthNum) {
  const d = new Date(2026, monthNum - 1, 1);
  return d.toLocaleDateString(undefined, { month: 'long' });
}

export function formatShortMonthName(monthNum) {
  const d = new Date(2026, monthNum - 1, 1);
  return d.toLocaleDateString(undefined, { month: 'short' });
}

export function getConstellationsForMonth(month) {
  const safeMonth = Math.min(Math.max(month, 1), 12);
  return ALL_88_CONSTELLATIONS
    .filter((c) => c.month === safeMonth)
    .sort((a, b) => a.requiredStars - b.requiredStars);
}

export function computeMonthlySummary(yearMonth, profile, entries) {
  const goodEntries = entries.filter((e) => e.points > 0);
  const unwantedEntries = entries.filter((e) => e.points < 0);

  const totalGoodPoints = goodEntries.reduce((sum, e) => sum + e.points, 0);
  const totalUnwantedPoints = unwantedEntries.reduce((sum, e) => sum + e.points, 0);
  const netScore = totalGoodPoints + totalUnwantedPoints;
  const goodCount = goodEntries.length;
  const unwantedCount = unwantedEntries.length;
  const totalCount = entries.length;

  const totalAbs = totalGoodPoints + Math.abs(totalUnwantedPoints);
  const positivityRatio = totalAbs === 0 ? 1 : totalGoodPoints / totalAbs;
  const goalProgress = profile.monthlyGoal <= 0 ? 1 : Math.min(Math.max(netScore / profile.monthlyGoal, 0), 1);
  const goalReached = netScore >= profile.monthlyGoal;
  const pointsRemainingToGoal = Math.max(profile.monthlyGoal - netScore, 0);

  const ratio = profile.monthlyGoal > 0 ? netScore / profile.monthlyGoal : 0;
  let rank;
  if (entries.length === 0) {
    rank = { title: 'Fresh Start', emoji: '🌱', message: 'Ready to earn your first Stars!' };
  } else if (ratio >= 1.25) {
    rank = { title: 'Kudoz Legend', emoji: '👑', message: 'Legendary mission! Above and beyond!' };
  } else if (ratio >= 1.0) {
    rank = { title: 'Super Champion', emoji: '🏆', message: 'Monthly Mission complete! Time to celebrate!' };
  } else if (ratio >= 0.7) {
    rank = { title: 'Habit Hero', emoji: '🦸', message: 'Awesome Stars — almost at the Mission Goal!' };
  } else if (ratio >= 0.4) {
    rank = { title: 'Rising Star', emoji: '⭐', message: 'Great momentum, keep dodging those Zaps!' };
  } else if (netScore >= 0) {
    rank = { title: 'Brave Explorer', emoji: '🚀', message: 'Every Star builds awesome daily habits!' };
  } else {
    rank = { title: 'Shields Up', emoji: '🛡️', message: 'A few Zaps this month — tomorrow is a fresh mission!' };
  }

  const groupStats = (list) => {
    const map = new Map();
    for (const item of list) {
      const key = item.title.trim();
      const prev = map.get(key) || { title: key, count: 0, totalPoints: 0 };
      prev.count += 1;
      prev.totalPoints += item.points;
      map.set(key, prev);
    }
    return Array.from(map.values());
  };

  const topGoodHabits = groupStats(goodEntries)
    .sort((a, b) => b.totalPoints - a.totalPoints)
    .slice(0, 5);
  const topUnwantedHabits = groupStats(unwantedEntries)
    .sort((a, b) => a.totalPoints - b.totalPoints)
    .slice(0, 5);

  const monthlyConstellations = getConstellationsForMonth(yearMonth.month);
  const unlockedConstellations = monthlyConstellations.filter((c) => netScore >= c.requiredStars);
  const highestUnlockedConstellation = unlockedConstellations.length
    ? unlockedConstellations[unlockedConstellations.length - 1]
    : null;
  const nextConstellation = monthlyConstellations.find((c) => netScore < c.requiredStars) || null;
  const starsToNextConstellation = nextConstellation
    ? Math.max(nextConstellation.requiredStars - netScore, 0)
    : 0;

  return {
    yearMonth,
    profile,
    entries,
    totalGoodPoints,
    totalUnwantedPoints,
    netScore,
    goodCount,
    unwantedCount,
    totalCount,
    positivityRatio,
    goalProgress,
    goalReached,
    pointsRemainingToGoal,
    rank,
    topGoodHabits,
    topUnwantedHabits,
    monthlyConstellations,
    unlockedConstellations,
    highestUnlockedConstellation,
    nextConstellation,
    starsToNextConstellation
  };
}

export function formatShareableReport(summary) {
  const monthLabel = formatMonthYear(summary.yearMonth);
  const lines = [
    `🚀 Kudoz Monthly Mission Report — ${monthLabel} 🚀`,
    `Hero: ${summary.profile.avatarEmoji} ${summary.profile.name}`,
    `Mission Badge: ${summary.rank.emoji} ${summary.rank.title}`,
    '',
    '📊 Cumulative Mission Score',
    `• Net Score: ${summary.netScore >= 0 ? `+${summary.netScore}` : summary.netScore} ⭐ (Mission Goal: ${summary.profile.monthlyGoal} ⭐)`,
    `• Stars Earned: +${summary.totalGoodPoints} ⭐ (${summary.goodCount} entries)`,
    `• Zaps Taken: ${summary.totalUnwantedPoints} ⚡ (${summary.unwantedCount} entries)`
  ];

  if (summary.profile.rewardTitle?.trim()) {
    const status = summary.goalReached
      ? '✅ Unlocked!'
      : `⏳ ${summary.pointsRemainingToGoal} ⭐ to go`;
    lines.push(`• Mission Reward: ${summary.profile.rewardTitle} (${status})`);
  }

  if (summary.topGoodHabits.length > 0) {
    lines.push('', '⭐ Top Star Habits:');
    for (const stat of summary.topGoodHabits) {
      lines.push(`  - ${stat.title}: +${stat.totalPoints} ⭐ (${stat.count}x)`);
    }
  }

  if (summary.topUnwantedHabits.length > 0) {
    lines.push('', '⚡ Zaps to Dodge Next Month:');
    for (const stat of summary.topUnwantedHabits) {
      lines.push(`  - ${stat.title}: ${stat.totalPoints} ⚡ (${stat.count}x)`);
    }
  }

  const notedEntries = summary.entries.filter((e) => e.notes?.trim());
  if (notedEntries.length > 0) {
    lines.push('', '📝 Mission Log Notes:');
    for (const entry of notedEntries.slice(0, 10)) {
      const pts = entry.points >= 0 ? `+${entry.points} ⭐` : `${entry.points} ⚡`;
      lines.push(`  - ${entry.title} (${pts}): ${entry.notes}`);
    }
  }

  return lines.join('\n');
}
