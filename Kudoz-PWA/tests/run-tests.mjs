import assert from 'node:assert/strict';
import fs from 'node:fs';
import path from 'node:path';
import { ALL_88_CONSTELLATIONS } from '../data/constellations.js';
import {
  computeMonthlySummary,
  formatShareableReport,
  getConstellationsForMonth
} from '../js/models.js';
import {
  buildBackupJson,
  buildCsv,
  parseBackupJson
} from '../js/exporter.js';
import { generateSaltHex, hashPin } from '../js/security.js';

// 1. All 88 Constellations present across 12 months
assert.equal(ALL_88_CONSTELLATIONS.length, 88, 'Expected 88 constellations');
for (let m = 1; m <= 12; m += 1) {
  assert.ok(getConstellationsForMonth(m).length > 0, `Month ${m} should have constellations`);
}

// 2. MonthlySummary calculations & shareable report
const profile = {
  id: 1,
  name: 'Maya',
  avatarEmoji: '🦄',
  accentColorHex: 0xFF4F46E5,
  monthlyGoal: 100,
  rewardTitle: 'Zoo Trip'
};
const entries = [
  { id: 1, profileId: 1, title: 'Finished Homework', points: 15, notes: 'All math done!', timestamp: 1763400000000 },
  { id: 2, profileId: 1, title: 'Finished Homework', points: 15, notes: 'Super fast', timestamp: 1763401000000 },
  { id: 3, profileId: 1, title: 'Cleaned Room', points: 20, notes: '', timestamp: 1763402000000 },
  { id: 4, profileId: 1, title: 'Too Much Screen Time', points: -10, notes: 'Extra 30 mins', timestamp: 1763403000000 },
  { id: 5, profileId: 1, title: 'Tantrum', points: -15, notes: 'Before dinner', timestamp: 1763404000000 }
];
const summary = computeMonthlySummary({ year: 2026, month: 11 }, profile, entries);
assert.equal(summary.totalGoodPoints, 50);
assert.equal(summary.totalUnwantedPoints, -25);
assert.equal(summary.netScore, 25);
assert.equal(summary.goodCount, 3);
assert.equal(summary.unwantedCount, 2);
assert.equal(summary.goalReached, false);
assert.equal(summary.pointsRemainingToGoal, 75);
assert.equal(summary.topGoodHabits[0].title, 'Finished Homework');
assert.equal(summary.topGoodHabits[0].totalPoints, 30);
assert.equal(summary.topUnwantedHabits[0].title, 'Tantrum');

const report = formatShareableReport(summary);
assert.ok(report.includes('Monthly Mission Report'));
assert.ok(report.includes('Maya'));
assert.ok(report.includes('Zoo Trip'));

// 3. CSV & JSON backup round-trip
const csv = buildCsv([profile], [
  { id: 10, profileId: 1, title: 'Kind Words, Sharing', points: 15, notes: 'Shared "Lego" set\nwith brother', timestamp: 1763400000000 }
]);
assert.ok(csv.startsWith('Date,Time,Child Name,Type,Behavior,Stars/Zaps,Notes'));
assert.ok(csv.includes('"Kind Words, Sharing"'));
assert.ok(csv.includes('"Shared ""Lego"" set\nwith brother"'));

const json = buildBackupJson([profile], entries, [{ id: 1, title: 'Reading', defaultPoints: 10, emoji: '📖' }]);
const parsed = parseBackupJson(json);
assert.equal(parsed.profiles.length, 1);
assert.equal(parsed.profiles[0].name, 'Maya');
assert.equal(parsed.entries.length, 5);
assert.equal(parsed.presets.length, 1);

// 4. Web Crypto PBKDF2 PIN hashing
const s1 = generateSaltHex();
const s2 = generateSaltHex();
assert.notEqual(s1, s2);
const h1 = await hashPin('2468', s1);
const h1Again = await hashPin('2468', s1);
const h2 = await hashPin('2468', s2);
assert.equal(h1, h1Again);
assert.notEqual(h1, h2);

// 5. Required PWA assets exist
const pwaRoot = path.resolve(import.meta.dirname, '..');
for (const rel of ['index.html', 'styles.css', 'manifest.webmanifest', 'sw.js', 'icons/icon-512.png', 'icons/apple-touch-icon.png']) {
  assert.ok(fs.existsSync(path.join(pwaRoot, rel)), `Missing PWA asset: ${rel}`);
}

console.log('ALL KUDOZ PWA TESTS PASSED');
