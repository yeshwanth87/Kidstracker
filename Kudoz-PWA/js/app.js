import {
  PROFILE_ACCENT_COLORS,
  PROFILE_AVATARS,
  argbHexToCss,
  argbHexToDarkerCss,
  argbHexToRgba,
  compareYearMonth,
  computeMonthlySummary,
  currentYearMonth,
  formatMonthName,
  formatMonthYear,
  formatShareableReport,
  formatShortMonthName,
  getConstellationsForMonth,
  shiftYearMonth
} from './models.js';
import {
  disableParentPin,
  isPinEnabled,
  setParentPin,
  verifyParentPin
} from './security.js';
import {
  buildBackupJson,
  buildCsv,
  parseBackupJson,
  shareOrDownloadFile
} from './exporter.js';
import { KudozStore } from './storage.js';
import {
  CloudSyncManager,
  readStoredFirebaseConfig,
  saveFirebaseWebConfig
} from './cloud.js';

const store = new KudozStore();
const cloud = new CloudSyncManager(() => render());

const state = {
  tab: 'home',
  selectedProfileId: store.getProfiles()[0]?.id ?? null,
  currentMonth: currentYearMonth(),
  reportMonth: currentYearMonth(),
  homeFilter: 'all',
  parentUnlocked: !isPinEnabled(),
  toastTimer: null
};

// DOM references
const mainEl = document.getElementById('main-content');
const lockPillBtn = document.getElementById('lock-pill-btn');
const toastEl = document.getElementById('toast');
const jsonImportInput = document.getElementById('json-import-input');

// Helper to create elements safely without innerHTML
function el(tag, className, text) {
  const node = document.createElement(tag);
  if (className) node.className = className;
  if (text !== undefined && text !== null) node.textContent = String(text);
  return node;
}

function showToast(message) {
  toastEl.textContent = message;
  toastEl.hidden = false;
  clearTimeout(state.toastTimer);
  state.toastTimer = setTimeout(() => {
    toastEl.hidden = true;
  }, 3000);
}

// Install Safari fallback for <dialog closedby="any"> + clear returnValue on close
function setupDialogBehavior() {
  const supportsClosedBy = 'closedBy' in HTMLDialogElement.prototype;
  for (const dialog of document.querySelectorAll('dialog')) {
    dialog.addEventListener('close', () => {
      dialog.returnValue = '';
    });

    if (!supportsClosedBy && dialog.getAttribute('closedby') === 'any') {
      let pressedOutside = false;
      const isOutside = (e) => {
        const r = dialog.getBoundingClientRect();
        return e.clientX < r.left || e.clientX > r.right || e.clientY < r.top || e.clientY > r.bottom;
      };
      dialog.addEventListener('pointerdown', (e) => {
        pressedOutside = isOutside(e);
      });
      dialog.addEventListener('pointerup', (e) => {
        if (pressedOutside && isOutside(e)) {
          dialog.close();
        }
        pressedOutside = false;
      });
    }
  }
}

function getSelectedProfile() {
  const profiles = store.getProfiles();
  return profiles.find((p) => p.id === state.selectedProfileId) ?? profiles[0] ?? null;
}

function getProfileScoresThisMonth() {
  const map = new Map();
  for (const entry of store.getAllEntriesForMonth(state.currentMonth)) {
    map.set(entry.profileId, (map.get(entry.profileId) || 0) + entry.points);
  }
  return map;
}

function triggerAutoCloudSync() {
  if (!cloud.state.isSignedIn) return;
  cloud.pushBackupToCloud(store.getBackupSnapshot()).catch(() => {});
}

// Parent PIN Gate
let pendingParentAction = null;
function requireParentAccess(action) {
  if (!isPinEnabled() || state.parentUnlocked) {
    action();
  } else {
    pendingParentAction = action;
    openPinDialog('unlock');
  }
}

// Navigation
document.querySelectorAll('.nav-btn').forEach((btn) => {
  btn.addEventListener('click', () => {
    state.tab = btn.dataset.tab;
    document.querySelectorAll('.nav-btn').forEach((b) => {
      b.classList.toggle('is-active', b === btn);
    });
    render();
  });
});

lockPillBtn.addEventListener('click', () => {
  if (!isPinEnabled()) return;
  if (state.parentUnlocked) {
    state.parentUnlocked = false;
    showToast('Kid View locked 🔒');
    render();
  } else {
    pendingParentAction = () => showToast('Parent Mode unlocked 🔓');
    openPinDialog('unlock');
  }
});

// ======================== RENDERING ========================

function render() {
  const pinEnabled = isPinEnabled();
  lockPillBtn.hidden = !pinEnabled;
  if (pinEnabled) {
    lockPillBtn.classList.toggle('is-unlocked', state.parentUnlocked);
    lockPillBtn.textContent = state.parentUnlocked ? '🔓 Parent' : '🔒 Kid View';
  }

  mainEl.replaceChildren();
  if (state.tab === 'home') {
    renderHome();
  } else if (state.tab === 'mission') {
    renderMissionReport();
  } else {
    renderProfiles();
  }
}

function buildProfileSwitcher(includeAddButton) {
  const row = el('div', 'h-scroll');
  const profiles = store.getProfiles();
  const selected = getSelectedProfile();
  const scores = getProfileScoresThisMonth();

  for (const profile of profiles) {
    const isSelected = selected && profile.id === selected.id;
    const accent = argbHexToCss(profile.accentColorHex);
    const score = scores.get(profile.id) || 0;
    const scoreText = score >= 0 ? `+${score}` : `${score}`;

    const btn = el('button', 'profile-chip');
    btn.type = 'button';
    if (isSelected) {
      btn.style.borderColor = accent;
      btn.style.background = argbHexToRgba(profile.accentColorHex, 0.14);
    }

    const avatar = el('span', 'avatar-circle', profile.avatarEmoji);
    avatar.style.background = argbHexToRgba(profile.accentColorHex, 0.22);

    const textCol = el('div');
    const nameNode = el('div', 'profile-chip-name', profile.name);
    const scoreNode = el('div', `profile-chip-score ${score >= 0 ? 'good-text' : 'bad-text'}`, `${scoreText} ⭐`);
    textCol.append(nameNode, scoreNode);

    btn.append(avatar, textCol);
    btn.addEventListener('click', () => {
      state.selectedProfileId = profile.id;
      render();
    });
    row.appendChild(btn);
  }

  if (includeAddButton) {
    const addBtn = el('button', 'profile-chip is-add', '+ Add Kid');
    addBtn.type = 'button';
    addBtn.addEventListener('click', () => {
      requireParentAccess(() => openProfileDialog(null));
    });
    row.appendChild(addBtn);
  }

  return row;
}

function buildEntryCard(entry) {
  const isGood = entry.points >= 0;
  const card = el('article', 'entry-card');

  const top = el('div', 'entry-top');
  const badge = el('div', `entry-badge ${isGood ? 'good-bg' : 'bad-bg'}`, isGood ? '⭐' : '⚡');

  const meta = el('div', 'entry-meta');
  const dt = new Date(entry.timestamp);
  const dateLabel = dt.toLocaleDateString(undefined, { month: 'short', day: 'numeric' }) +
    ' • ' +
    dt.toLocaleTimeString(undefined, { hour: 'numeric', minute: '2-digit' });
  meta.append(el('div', 'entry-title', entry.title), el('div', 'entry-date', dateLabel));

  const pill = el('div', `points-pill ${isGood ? 'good-bg' : 'bad-bg'}`, isGood ? `+${entry.points} ⭐` : `${entry.points} ⚡`);
  top.append(badge, meta, pill);
  card.appendChild(top);

  if (entry.notes && entry.notes.trim()) {
    const noteBox = el('div', 'entry-note');
    noteBox.append(el('span', '', '📝'), el('span', '', entry.notes));
    card.appendChild(noteBox);
  }

  const actions = el('div', 'entry-actions');
  const editBtn = el('button', 'icon-btn', '✏️');
  editBtn.type = 'button';
  editBtn.setAttribute('aria-label', 'Edit entry');
  editBtn.addEventListener('click', () => {
    requireParentAccess(() => openEntryDialog(entry.points >= 0, entry));
  });

  const delBtn = el('button', 'icon-btn', '🗑️');
  delBtn.type = 'button';
  delBtn.setAttribute('aria-label', 'Delete entry');
  delBtn.addEventListener('click', () => {
    requireParentAccess(() => {
      const amount = entry.points >= 0 ? `+${entry.points} ⭐` : `${entry.points} ⚡`;
      openConfirmDialog('Delete Entry?', `Remove "${entry.title}" (${amount})?`, 'Delete', () => {
        store.deleteEntry(entry.id);
        triggerAutoCloudSync();
        showToast('Entry removed');
        render();
      });
    });
  });

  actions.append(editBtn, delBtn);
  card.appendChild(actions);
  return card;
}

function renderHome() {
  const profiles = store.getProfiles();
  if (profiles.length === 0) {
    const wrap = el('div', 'px-16');
    const empty = el('div', 'empty-card');
    empty.append(
      el('div', '', '🌟'),
      el('h2', '', 'Welcome to Kudoz!'),
      el('p', 'muted-text', 'Award ⭐ Stars for great daily habits, log ⚡ Zaps for unwanted routines with notes, and celebrate every Monthly Mission!')
    );
    const createBtn = el('button', 'btn-primary full-width', '+ Create First Child Profile');
    createBtn.type = 'button';
    createBtn.addEventListener('click', () => requireParentAccess(() => openProfileDialog(null)));
    empty.appendChild(createBtn);
    wrap.appendChild(empty);
    mainEl.appendChild(wrap);
    return;
  }

  mainEl.appendChild(buildProfileSwitcher(true));

  const profile = getSelectedProfile();
  const entries = store.getEntriesForMonth(profile.id, state.currentMonth);
  const summary = computeMonthlySummary(state.currentMonth, profile, entries);

  // Hero Score Card
  const heroWrap = el('div', 'px-16');
  const hero = el('section', 'hero-card');
  const accent = argbHexToCss(profile.accentColorHex);
  const darkAccent = argbHexToDarkerCss(profile.accentColorHex, 0.72);
  hero.style.background = `linear-gradient(135deg, ${accent}, ${darkAccent})`;

  const heroTop = el('div', 'hero-top');
  const profRow = el('div', 'hero-profile-row');
  const bigAvatar = el('div', 'avatar-circle lg', profile.avatarEmoji);
  bigAvatar.style.background = 'rgba(255,255,255,0.22)';
  const nameCol = el('div');
  nameCol.append(
    el('div', 'profile-chip-name', profile.name),
    el('div', 'mini-stat-label', formatMonthYear(summary.yearMonth))
  );
  profRow.append(bigAvatar, nameCol);

  const badges = el('div', 'hero-badges');
  if (summary.highestUnlockedConstellation) {
    const c = summary.highestUnlockedConstellation;
    const cBtn = el('button', 'hero-badge is-constellation', `${c.emoji} ${c.name}`);
    cBtn.type = 'button';
    cBtn.addEventListener('click', () => openConstellationDialog(c, summary.netScore));
    badges.appendChild(cBtn);
  }
  badges.appendChild(el('span', 'hero-badge', `${summary.rank.emoji} ${summary.rank.title}`));
  heroTop.append(profRow, badges);

  const scoreRow = el('div', 'hero-score-row');
  const netStr = summary.netScore >= 0 ? `+${summary.netScore}` : `${summary.netScore}`;
  scoreRow.append(
    el('div', 'hero-score', `${netStr} ⭐`),
    el('div', 'small', `Goal: ${profile.monthlyGoal} ⭐`)
  );

  const track = el('div', 'progress-track');
  const fill = el('div', 'progress-fill');
  fill.style.width = `${Math.round(summary.goalProgress * 100)}%`;
  track.appendChild(fill);

  const atlasBtn = el('button', 'atlas-bar-btn');
  atlasBtn.type = 'button';
  const nextC = summary.nextConstellation;
  const nextLabel = nextC
    ? `🌌 Next: ${nextC.emoji} ${nextC.name} (${summary.starsToNextConstellation} ⭐ to go)`
    : `🌌 All ${summary.monthlyConstellations.length} Constellations Discovered! 🎉`;
  atlasBtn.append(el('span', '', nextLabel), el('span', 'atlas-bar-cta', '🔭 88 Atlas'));
  atlasBtn.addEventListener('click', () => openAtlasDialog(summary.yearMonth.month, summary.netScore));

  hero.append(heroTop, scoreRow, track, atlasBtn);

  if (profile.rewardTitle && profile.rewardTitle.trim()) {
    const rewardText = summary.goalReached
      ? `🏆 Mission Reward Unlocked: ${profile.rewardTitle}!`
      : `🏆 ${summary.pointsRemainingToGoal} ⭐ to unlock: ${profile.rewardTitle}`;
    hero.appendChild(el('div', 'small', rewardText));
  }

  const miniStats = el('div', 'hero-mini-stats');
  const addMini = (label, value, count) => {
    const box = el('div');
    box.append(el('div', 'mini-stat-label', label), el('div', 'mini-stat-value', value), el('div', 'mini-stat-count', count));
    miniStats.appendChild(box);
  };
  addMini('Stars (+)', `+${summary.totalGoodPoints} ⭐`, `${summary.goodCount}x`);
  addMini('Zaps (-)', `${summary.totalUnwantedPoints} ⚡`, `${summary.unwantedCount}x`);
  addMini('Star Rate', `${Math.round(summary.positivityRatio * 100)}%`, `${summary.totalCount} total`);
  hero.appendChild(miniStats);

  heroWrap.appendChild(hero);
  mainEl.appendChild(heroWrap);

  // Quick Action Buttons
  const actionsWrap = el('div', 'px-16 action-grid-2');
  const goodBtn = el('button', 'btn-good', '⭐ Add Stars');
  goodBtn.type = 'button';
  goodBtn.addEventListener('click', () => requireParentAccess(() => openEntryDialog(true, null)));
  const zapBtn = el('button', 'btn-zap', '⚡ Log Zap');
  zapBtn.type = 'button';
  zapBtn.addEventListener('click', () => requireParentAccess(() => openEntryDialog(false, null)));
  actionsWrap.append(goodBtn, zapBtn);
  mainEl.appendChild(actionsWrap);

  // Filter Header
  const filteredEntries = entries.filter((e) => {
    if (state.homeFilter === 'good') return e.points > 0;
    if (state.homeFilter === 'unwanted') return e.points < 0;
    return true;
  });

  const filterSection = el('div', 'px-16 stack-sm');
  const header = el('div', 'section-header');
  header.append(el('h2', 'section-title', "This Month's Mission Log"), el('span', 'muted-text small', `${filteredEntries.length} entries`));

  const chipRow = el('div', 'chip-row');
  [
    ['all', 'All'],
    ['good', '⭐ Stars (+)'],
    ['unwanted', '⚡ Zaps (-)']
  ].forEach(([key, label]) => {
    const chip = el('button', `filter-chip ${state.homeFilter === key ? 'is-selected' : ''}`, label);
    chip.type = 'button';
    chip.addEventListener('click', () => {
      state.homeFilter = key;
      render();
    });
    chipRow.appendChild(chip);
  });
  filterSection.append(header, chipRow);
  mainEl.appendChild(filterSection);

  // Entries List
  const listWrap = el('div', 'px-16 stack-sm');
  if (filteredEntries.length === 0) {
    const empty = el('div', 'empty-card');
    empty.append(
      el('div', '', '✨'),
      el('strong', '', 'No mission entries yet'),
      el('p', 'muted-text small', `Tap Add Stars or Log Zap above to record ${profile.name}'s daily wins and notes.`)
    );
    listWrap.appendChild(empty);
  } else {
    for (const entry of filteredEntries) {
      listWrap.appendChild(buildEntryCard(entry));
    }
  }
  mainEl.appendChild(listWrap);
}

function renderMissionReport() {
  const profiles = store.getProfiles();
  if (profiles.length === 0) {
    const wrap = el('div', 'px-16');
    wrap.appendChild(el('p', 'muted-text center-text', 'Create a child profile first to view their Monthly Mission Report.'));
    mainEl.appendChild(wrap);
    return;
  }

  mainEl.appendChild(buildProfileSwitcher(false));

  const profile = getSelectedProfile();
  const entries = store.getEntriesForMonth(profile.id, state.reportMonth);
  const summary = computeMonthlySummary(state.reportMonth, profile, entries);
  const nowYm = currentYearMonth();
  const isCurrent = compareYearMonth(state.reportMonth, nowYm) === 0;
  const monthTitle = formatMonthYear(state.reportMonth);

  // Month Navigator
  const navWrap = el('div', 'px-16');
  const navCard = el('div', 'card section-header');
  const prevBtn = el('button', 'icon-btn', '◀');
  prevBtn.type = 'button';
  prevBtn.setAttribute('aria-label', 'Previous month');
  prevBtn.addEventListener('click', () => {
    state.reportMonth = shiftYearMonth(state.reportMonth, -1);
    render();
  });

  const navCenter = el('div', 'center-text');
  navCenter.append(
    el('strong', '', monthTitle),
    el('div', 'muted-text small', isCurrent ? '🚀 Monthly Mission Report' : '📦 Archived Mission Report')
  );

  const nextBtn = el('button', 'icon-btn', '▶');
  nextBtn.type = 'button';
  nextBtn.disabled = isCurrent;
  nextBtn.setAttribute('aria-label', 'Next month');
  nextBtn.addEventListener('click', () => {
    const next = shiftYearMonth(state.reportMonth, 1);
    if (compareYearMonth(next, nowYm) <= 0) {
      state.reportMonth = next;
      render();
    }
  });
  navCard.append(prevBtn, navCenter, nextBtn);
  navWrap.appendChild(navCard);
  mainEl.appendChild(navWrap);

  // Cumulative Final Score Card
  const scoreWrap = el('div', 'px-16');
  const scoreCard = el('section', 'card center-text stack-sm');
  const rankBadge = el('div', 'avatar-circle lg', summary.rank.emoji);
  rankBadge.style.margin = '0 auto';
  rankBadge.style.background = argbHexToRgba(profile.accentColorHex, 0.16);
  const netStr = summary.netScore >= 0 ? `+${summary.netScore}` : `${summary.netScore}`;
  const bigScore = el('div', `hero-score ${summary.netScore >= 0 ? 'good-text' : 'bad-text'}`, `${netStr} ⭐`);

  const goalPill = el('div', 'entry-note');
  goalPill.style.justifyContent = 'center';
  if (summary.goalReached) {
    goalPill.style.background = 'var(--amber-soft)';
  }
  const rewardTxt = summary.goalReached && profile.rewardTitle
    ? `🏆 Mission Complete! Reward: ${profile.rewardTitle}`
    : summary.goalReached
      ? `🏆 Monthly Mission Goal of ${profile.monthlyGoal} ⭐ Reached!`
      : profile.rewardTitle
        ? `🏆 ${summary.pointsRemainingToGoal} ⭐ away from ${profile.rewardTitle}`
        : `🏆 ${summary.pointsRemainingToGoal} ⭐ away from Mission Goal (${profile.monthlyGoal} ⭐)`;
  goalPill.textContent = rewardTxt;

  const shareBtn = el('button', 'btn-primary full-width', '📤 Share Monthly Mission Report');
  shareBtn.type = 'button';
  shareBtn.addEventListener('click', async () => {
    const text = formatShareableReport(summary);
    const subject = `Kudoz Monthly Mission Report - ${profile.name} (${monthTitle})`;
    if (navigator.share) {
      try {
        await navigator.share({ title: subject, text });
        return;
      } catch {
        // User cancelled or unsupported
      }
    }
    if (navigator.clipboard?.writeText) {
      await navigator.clipboard.writeText(text);
      showToast('Report copied to clipboard!');
    }
  });

  scoreCard.append(
    rankBadge,
    el('strong', '', `${profile.avatarEmoji} ${profile.name} • ${summary.rank.title}`),
    bigScore,
    el('p', 'muted-text small', summary.rank.message),
    goalPill,
    shareBtn
  );
  scoreWrap.appendChild(scoreCard);
  mainEl.appendChild(scoreWrap);

  // Constellation Voyage Carousel
  const voyWrap = el('div', 'px-16');
  const voyCard = el('section', 'card stack-sm');
  const voyHeader = el('div', 'section-header');
  const voyLeft = el('div');
  voyLeft.append(
    el('strong', '', `🌌 ${formatMonthName(summary.yearMonth.month)} Constellation Voyage`),
    el('div', 'muted-text small', `${summary.unlockedConstellations.length} of ${summary.monthlyConstellations.length} Discovered`)
  );
  const atlasBtn = el('button', 'filter-chip', '🔭 88 Atlas');
  atlasBtn.type = 'button';
  atlasBtn.addEventListener('click', () => openAtlasDialog(summary.yearMonth.month, summary.netScore));
  voyHeader.append(voyLeft, atlasBtn);

  const carousel = el('div', 'h-scroll');
  carousel.style.paddingInline = '0';
  for (const c of summary.monthlyConstellations) {
    const unlocked = summary.netScore >= c.requiredStars;
    const item = el('button', `constell-pill-card ${unlocked ? 'is-unlocked' : ''}`);
    item.type = 'button';
    item.append(
      el('div', 'avatar-circle', unlocked ? c.emoji : '🔒'),
      el('strong', 'small', c.name),
      el('span', 'small', unlocked ? `★ ${c.requiredStars} ⭐` : `🔒 ${c.requiredStars} ⭐`)
    );
    item.addEventListener('click', () => openConstellationDialog(c, summary.netScore));
    carousel.appendChild(item);
  }
  voyCard.append(voyHeader, carousel);
  voyWrap.appendChild(voyCard);
  mainEl.appendChild(voyWrap);

  // Positivity Breakdown
  const posWrap = el('div', 'px-16');
  const posCard = el('section', 'card stack-sm');
  posCard.appendChild(el('strong', '', 'Stars vs. Zaps Breakdown'));
  const ratioBar = el('div', 'ratio-bar');
  if (summary.totalGoodPoints > 0 || summary.totalUnwantedPoints < 0) {
    const goodPct = Math.round(summary.positivityRatio * 100);
    const gSeg = el('div');
    gSeg.style.width = `${goodPct}%`;
    gSeg.style.background = 'var(--good-green)';
    const bSeg = el('div');
    bSeg.style.width = `${100 - goodPct}%`;
    bSeg.style.background = 'var(--unwanted-red)';
    ratioBar.append(gSeg, bSeg);
  }
  const boxes = el('div', 'action-grid-2');
  const gBox = el('div', 'card good-bg');
  gBox.append(el('div', 'small', 'Stars Earned'), el('strong', '', `+${summary.totalGoodPoints} ⭐`), el('div', 'small', `${summary.goodCount} star wins`));
  const bBox = el('div', 'card bad-bg');
  bBox.append(el('div', 'small', 'Zaps'), el('strong', '', `${summary.totalUnwantedPoints} ⚡`), el('div', 'small', `${summary.unwantedCount} zaps logged`));
  boxes.append(gBox, bBox);
  posCard.append(ratioBar, boxes);
  posWrap.appendChild(posCard);
  mainEl.appendChild(posWrap);

  // Habit Insights
  const renderInsights = (title, subtitle, stats, isPositive) => {
    if (!stats.length) return;
    const wrap = el('div', 'px-16');
    const card = el('section', 'card stack-sm');
    card.append(el('strong', '', title), el('div', 'muted-text small', subtitle));
    for (const st of stats) {
      const row = el('div', 'section-header');
      const left = el('div');
      left.append(el('div', '', st.title), el('div', 'muted-text small', `Logged ${st.count} ${st.count === 1 ? 'time' : 'times'}`));
      const pill = el('span', `points-pill ${isPositive ? 'good-bg' : 'bad-bg'}`, st.totalPoints >= 0 ? `+${st.totalPoints} ⭐` : `${st.totalPoints} ⚡`);
      row.append(left, pill);
      card.appendChild(row);
    }
    wrap.appendChild(card);
    mainEl.appendChild(wrap);
  };
  renderInsights('Top Star Habits ⭐', 'Strengths to celebrate this month', summary.topGoodHabits, true);
  renderInsights('Zaps to Dodge ⚡', 'Focus areas to power up next month', summary.topUnwantedHabits, false);

  // Log
  const logWrap = el('div', 'px-16 stack-sm');
  const logHeader = el('div', 'section-header');
  logHeader.append(el('h2', 'section-title', 'Mission Log & Notes'), el('span', 'muted-text small', `${summary.entries.length} entries`));
  logWrap.appendChild(logHeader);
  if (summary.entries.length === 0) {
    const empty = el('div', 'empty-card');
    empty.appendChild(el('p', 'muted-text small', `No Stars or Zaps were recorded for ${profile.name} in ${monthTitle}.`));
    logWrap.appendChild(empty);
  } else {
    for (const entry of summary.entries) {
      logWrap.appendChild(buildEntryCard(entry));
    }
  }
  mainEl.appendChild(logWrap);
}

function renderProfiles() {
  const wrap = el('div', 'px-16 stack-sm');

  // Header
  const header = el('div', 'section-header');
  const titleCol = el('div');
  titleCol.append(el('h2', 'section-title', 'Kid Profiles'), el('div', 'muted-text small', "Manage each child's goals and rewards"));
  const addBtn = el('button', 'btn-primary', '+ Add Kid');
  addBtn.type = 'button';
  addBtn.addEventListener('click', () => requireParentAccess(() => openProfileDialog(null)));
  header.append(titleCol, addBtn);
  wrap.appendChild(header);

  const profiles = store.getProfiles();
  const scores = getProfileScoresThisMonth();
  if (profiles.length === 0) {
    const empty = el('div', 'empty-card');
    empty.append(el('div', '', '👨‍👩‍👧‍👦'), el('strong', '', 'No child profiles yet'));
    wrap.appendChild(empty);
  } else {
    for (const profile of profiles) {
      const score = scores.get(profile.id) || 0;
      const scoreText = score >= 0 ? `+${score}` : `${score}`;
      const card = el('div', 'card row-gap');
      const avatar = el('div', 'avatar-circle lg', profile.avatarEmoji);
      avatar.style.background = argbHexToRgba(profile.accentColorHex, 0.18);

      const info = el('div', 'flex-1');
      info.append(
        el('strong', '', profile.name),
        el('div', `small ${score >= 0 ? 'good-text' : 'bad-text'}`, `This month: ${scoreText} / ${profile.monthlyGoal} ⭐`)
      );
      if (profile.rewardTitle) {
        info.append(el('div', 'muted-text small', `🏆 Reward: ${profile.rewardTitle}`));
      }

      const editBtn = el('button', 'icon-btn', '✏️');
      editBtn.type = 'button';
      editBtn.setAttribute('aria-label', `Edit ${profile.name}`);
      editBtn.addEventListener('click', () => requireParentAccess(() => openProfileDialog(profile)));

      const delBtn = el('button', 'icon-btn', '🗑️');
      delBtn.type = 'button';
      delBtn.setAttribute('aria-label', `Delete ${profile.name}`);
      delBtn.addEventListener('click', () => {
        requireParentAccess(() => {
          openConfirmDialog(
            `Delete ${profile.name}?`,
            `This will permanently delete ${profile.name}'s profile and all recorded points and monthly history.`,
            'Delete',
            () => {
              store.deleteProfile(profile.id);
              if (state.selectedProfileId === profile.id) {
                state.selectedProfileId = store.getProfiles()[0]?.id ?? null;
              }
              triggerAutoCloudSync();
              showToast(`Deleted ${profile.name}'s profile`);
              render();
            }
          );
        });
      });

      card.append(avatar, info, editBtn, delBtn);
      wrap.appendChild(card);
    }
  }

  // Cloud Sync Card
  const cloudCard = el('section', 'card stack-sm');
  const cState = cloud.state;
  cloudCard.append(
    el('strong', '', cState.isSignedIn ? '☁️ Cloud Sync Connected' : '☁️ Cloud Sync & Parent Email'),
    el('p', 'muted-text small', cState.isSignedIn
      ? `Linked to ${cState.email || 'Parent Account'} — syncs across devices.`
      : 'Optional: Link your email to back up Stars & Zaps and sync across devices.')
  );
  if (!cState.isSignedIn) {
    const linkBtn = el('button', 'btn-primary full-width', 'Link Email / Sign In');
    linkBtn.type = 'button';
    linkBtn.addEventListener('click', () => requireParentAccess(() => openAccountDialog()));
    cloudCard.appendChild(linkBtn);
  } else {
    const row = el('div', 'action-grid-2');
    const upBtn = el('button', 'btn-primary', cState.isSyncing ? 'Syncing...' : 'Sync Up');
    upBtn.type = 'button';
    upBtn.disabled = cState.isSyncing;
    upBtn.addEventListener('click', () => {
      requireParentAccess(async () => {
        try {
          await cloud.pushBackupToCloud(store.getBackupSnapshot());
          showToast('Cloud backup updated!');
        } catch (err) {
          showToast(`Sync error: ${err.message}`);
        }
      });
    });

    const pullBtn = el('button', 'btn-outline', 'Pull Latest');
    pullBtn.type = 'button';
    pullBtn.disabled = cState.isSyncing;
    pullBtn.addEventListener('click', () => {
      requireParentAccess(async () => {
        try {
          const data = await cloud.pullBackupFromCloud();
          if (data.profiles.length === 0 && data.entries.length === 0) {
            showToast('No cloud data found yet.');
          } else {
            store.replaceAllData(data);
            state.selectedProfileId = store.getProfiles()[0]?.id ?? null;
            showToast(`Restored ${data.profiles.length} profile(s) & ${data.entries.length} entries!`);
            render();
          }
        } catch (err) {
          showToast(`Pull error: ${err.message}`);
        }
      });
    });
    row.append(upBtn, pullBtn);

    const footer = el('div', 'section-header');
    const signOutBtn = el('button', 'btn-text', 'Sign Out');
    signOutBtn.type = 'button';
    signOutBtn.addEventListener('click', () => {
      requireParentAccess(async () => {
        await cloud.signOut();
        showToast('Signed out. Local data remains safely on this device.');
        render();
      });
    });
    const delAccBtn = el('button', 'btn-text danger', 'Delete Account');
    delAccBtn.type = 'button';
    delAccBtn.addEventListener('click', () => {
      requireParentAccess(() => {
        openConfirmDialog(
          'Delete Cloud Account?',
          'This permanently deletes your Kudoz cloud account and all synced cloud data.',
          'Delete',
          async () => {
            try {
              await cloud.deleteAccountAndCloudData();
              showToast('Cloud account & cloud data permanently deleted.');
              render();
            } catch (err) {
              showToast(`Could not delete account: ${err.message}`);
            }
          }
        );
      });
    });
    footer.append(signOutBtn, delAccBtn);
    cloudCard.append(row, footer);
  }
  wrap.appendChild(cloudCard);

  // Export & Backup Card
  const expCard = el('section', 'card stack-sm');
  expCard.append(
    el('strong', '', '📊 Export & Backup Data'),
    el('p', 'muted-text small', 'Export spreadsheets (.csv) for Excel/Numbers/Sheets or save/restore full JSON backups.')
  );
  const csvBtn = el('button', 'btn-primary full-width', 'Export CSV Spreadsheet');
  csvBtn.type = 'button';
  csvBtn.addEventListener('click', () => {
    requireParentAccess(async () => {
      const snap = store.getBackupSnapshot();
      const csv = buildCsv(snap.profiles, snap.entries);
      const dateTag = new Date().toISOString().slice(0, 10);
      await shareOrDownloadFile(`kudoz-export-${dateTag}.csv`, 'text/csv', csv, `Kudoz Export (${dateTag})`);
    });
  });
  const expRow = el('div', 'action-grid-2');
  const saveJsonBtn = el('button', 'btn-outline', 'Save Backup');
  saveJsonBtn.type = 'button';
  saveJsonBtn.addEventListener('click', () => {
    requireParentAccess(async () => {
      const snap = store.getBackupSnapshot();
      const json = buildBackupJson(snap.profiles, snap.entries, snap.presets);
      const dateTag = new Date().toISOString().slice(0, 10);
      await shareOrDownloadFile(`kudoz-backup-${dateTag}.json`, 'application/json', json, `Kudoz Backup (${dateTag})`);
    });
  });
  const restoreBtn = el('button', 'btn-outline', 'Restore');
  restoreBtn.type = 'button';
  restoreBtn.addEventListener('click', () => requireParentAccess(() => jsonImportInput.click()));
  expRow.append(saveJsonBtn, restoreBtn);
  expCard.append(csvBtn, expRow);
  wrap.appendChild(expCard);

  // Parent PIN Card
  const pinCard = el('section', 'card stack-sm');
  const pinOn = isPinEnabled();
  pinCard.append(
    el('strong', '', '🔒 Parent PIN Lock'),
    el('p', 'muted-text small', !pinOn
      ? 'Off — anyone can add Stars, Zaps, or edit profiles.'
      : state.parentUnlocked
        ? 'Enabled (Parent Mode Unlocked) — tap Lock before handing device to kids.'
        : 'Enabled (Kid View Active) — kids can view scores, parents need PIN to edit.')
  );
  if (!pinOn) {
    const enableBtn = el('button', 'btn-primary full-width', 'Enable 4-Digit Parent PIN');
    enableBtn.type = 'button';
    enableBtn.addEventListener('click', () => openPinDialog('setup'));
    pinCard.appendChild(enableBtn);
  } else {
    const pinRow = el('div', 'action-grid-2');
    const toggleBtn = el('button', state.parentUnlocked ? 'btn-primary' : 'btn-good', state.parentUnlocked ? 'Lock Now' : 'Unlock');
    toggleBtn.type = 'button';
    toggleBtn.addEventListener('click', () => {
      if (state.parentUnlocked) {
        state.parentUnlocked = false;
        showToast('Kid View locked 🔒');
        render();
      } else {
        pendingParentAction = () => showToast('Parent Mode unlocked 🔓');
        openPinDialog('unlock');
      }
    });
    const changeBtn = el('button', 'btn-outline', 'Change PIN');
    changeBtn.type = 'button';
    changeBtn.addEventListener('click', () => requireParentAccess(() => openPinDialog('setup')));
    pinRow.append(toggleBtn, changeBtn);

    const disableBtn = el('button', 'btn-text danger', 'Turn Off Parent PIN');
    disableBtn.type = 'button';
    disableBtn.addEventListener('click', () => {
      requireParentAccess(() => {
        disableParentPin();
        state.parentUnlocked = true;
        showToast('Parent PIN lock disabled');
        render();
      });
    });
    pinCard.append(pinRow, disableBtn);
  }
  wrap.appendChild(pinCard);

  // Presets Card
  const presetsCard = el('section', 'card stack-sm');
  presetsCard.append(
    el('strong', '', '🎛️ Quick Behavior Presets'),
    el('p', 'muted-text small', `${store.getPresets().length} presets configured for one-tap logging`)
  );
  const managePresetsBtn = el('button', 'btn-outline full-width', 'Customize Star & Zap Presets');
  managePresetsBtn.type = 'button';
  managePresetsBtn.addEventListener('click', () => requireParentAccess(() => openPresetsDialog()));
  presetsCard.appendChild(managePresetsBtn);
  wrap.appendChild(presetsCard);

  mainEl.appendChild(wrap);
}

// ======================== MODAL DIALOGS ========================

// 1. Add/Edit Entry Dialog
const entryDialog = document.getElementById('entry-dialog');
const entryForm = document.getElementById('entry-form');
const entryTitleInput = document.getElementById('entry-title-input');
const entryPointsInput = document.getElementById('entry-points-input');
const entryNotesInput = document.getElementById('entry-notes-input');
const entryDateInput = document.getElementById('entry-date-input');
let entryDialogState = { isPositive: true, editingEntry: null };

function updateEntryDialogUi() {
  const { isPositive, editingEntry } = entryDialogState;
  const profile = getSelectedProfile();
  document.getElementById('entry-dialog-title').textContent = editingEntry
    ? `Edit Entry for ${profile.name}`
    : `Log Behavior for ${profile.name}`;
  document.getElementById('entry-type-good').className = `seg-btn ${isPositive ? 'is-active-good' : ''}`;
  document.getElementById('entry-type-zap').className = `seg-btn ${!isPositive ? 'is-active-zap' : ''}`;
  document.getElementById('entry-presets-label').textContent = isPositive ? 'Quick Star Missions' : 'Common Zaps to Avoid';
  document.getElementById('entry-title-label').textContent = isPositive ? 'What earned Stars today?' : 'What caused a Zap?';
  document.getElementById('entry-points-label').textContent = isPositive ? 'Stars to Award ⭐' : 'Zaps to Deduct ⚡';
  const prefixEl = document.getElementById('entry-points-prefix');
  prefixEl.textContent = isPositive ? '+' : '-';
  prefixEl.className = `prefix-sign ${isPositive ? 'good-text' : 'bad-text'}`;

  const chipsEl = document.getElementById('entry-presets-chips');
  chipsEl.replaceChildren();
  const matching = store.getPresets().filter((p) => (p.defaultPoints >= 0) === isPositive);
  for (const preset of matching) {
    const absPts = Math.abs(preset.defaultPoints);
    const unit = preset.defaultPoints >= 0 ? `+${absPts} ⭐` : `-${absPts} ⚡`;
    const btn = el('button', 'preset-chip', `${preset.emoji} ${preset.title} (${unit})`);
    btn.type = 'button';
    btn.addEventListener('click', () => {
      entryTitleInput.value = preset.title;
      entryPointsInput.value = String(absPts);
      updateEntrySaveLabel();
    });
    chipsEl.appendChild(btn);
  }

  const quickRow = document.getElementById('entry-quick-points');
  quickRow.replaceChildren();
  for (const val of [5, 10, 15, 20, 25]) {
    const selected = entryPointsInput.value === String(val);
    const pill = el('button', 'point-pill', `${isPositive ? '+' : '-'}${val}`);
    pill.type = 'button';
    if (selected) {
      pill.style.borderColor = isPositive ? 'var(--good-green)' : 'var(--unwanted-red)';
      pill.style.background = isPositive ? 'var(--good-surface)' : 'var(--red-surface)';
      pill.style.color = isPositive ? 'var(--good-green)' : 'var(--unwanted-red)';
    }
    pill.addEventListener('click', () => {
      entryPointsInput.value = String(val);
      updateEntryDialogUi();
    });
    quickRow.appendChild(pill);
  }

  updateEntrySaveLabel();
}

function updateEntrySaveLabel() {
  const { isPositive, editingEntry } = entryDialogState;
  const pts = Math.min(Math.max(parseInt(entryPointsInput.value, 10) || 0, 0), 1000);
  const unit = isPositive ? `+${pts} ⭐` : `-${pts} ⚡`;
  const saveBtn = document.getElementById('entry-save-btn');
  saveBtn.textContent = editingEntry
    ? `Update Entry (${unit})`
    : isPositive
      ? `Award ${unit}`
      : `Log Zap (${unit})`;
  saveBtn.style.background = isPositive ? 'var(--good-green)' : 'var(--unwanted-red)';
}

function openEntryDialog(initialPositive, editingEntry) {
  entryDialogState = {
    isPositive: editingEntry ? editingEntry.points >= 0 : initialPositive,
    editingEntry
  };
  entryTitleInput.value = editingEntry ? editingEntry.title : '';
  entryPointsInput.value = editingEntry ? String(Math.abs(editingEntry.points)) : '10';
  entryNotesInput.value = editingEntry ? editingEntry.notes : '';
  const d = editingEntry ? new Date(editingEntry.timestamp) : new Date();
  entryDateInput.value = `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`;
  updateEntryDialogUi();
  entryDialog.showModal();
}

document.getElementById('entry-cancel-x').addEventListener('click', () => entryDialog.close());
document.getElementById('entry-type-good').addEventListener('click', () => {
  entryDialogState.isPositive = true;
  updateEntryDialogUi();
});
document.getElementById('entry-type-zap').addEventListener('click', () => {
  entryDialogState.isPositive = false;
  updateEntryDialogUi();
});
entryPointsInput.addEventListener('input', updateEntryDialogUi);

entryForm.addEventListener('submit', (e) => {
  e.preventDefault();
  const title = entryTitleInput.value.trim();
  const pts = Math.min(Math.max(parseInt(entryPointsInput.value, 10) || 0, 1), 1000);
  if (!title) return;
  const signedPoints = entryDialogState.isPositive ? pts : -pts;
  const [y, m, d] = entryDateInput.value.split('-').map(Number);
  const now = new Date();
  const timestamp = new Date(y, m - 1, d, now.getHours(), now.getMinutes(), now.getSeconds()).getTime();
  const notes = entryNotesInput.value.trim();

  if (entryDialogState.editingEntry) {
    store.updateEntry({
      ...entryDialogState.editingEntry,
      title,
      points: signedPoints,
      notes,
      timestamp
    });
    showToast('Entry updated');
  } else {
    const profile = getSelectedProfile();
    store.addEntry({
      profileId: profile.id,
      title,
      points: signedPoints,
      notes,
      timestamp
    });
    showToast(signedPoints >= 0 ? `Awarded ${title} (+${signedPoints} ⭐)` : `Logged Zap: ${title} (${signedPoints} ⚡)`);
  }
  triggerAutoCloudSync();
  entryDialog.close();
  render();
});

// 2. Profile Add/Edit Dialog
const profileDialog = document.getElementById('profile-dialog');
const profileForm = document.getElementById('profile-form');
let profileDialogState = { editingProfile: null, avatar: PROFILE_AVATARS[0], color: PROFILE_ACCENT_COLORS[0] };

function renderProfilePickers() {
  const preview = document.getElementById('profile-preview-avatar');
  preview.textContent = profileDialogState.avatar;
  preview.style.background = argbHexToRgba(profileDialogState.color, 0.22);

  const avGrid = document.getElementById('profile-avatar-grid');
  avGrid.replaceChildren();
  for (const emoji of PROFILE_AVATARS) {
    const btn = el('button', 'avatar-option', emoji);
    btn.type = 'button';
    if (emoji === profileDialogState.avatar) {
      btn.style.borderColor = argbHexToCss(profileDialogState.color);
      btn.style.background = argbHexToRgba(profileDialogState.color, 0.22);
    }
    btn.addEventListener('click', () => {
      profileDialogState.avatar = emoji;
      renderProfilePickers();
    });
    avGrid.appendChild(btn);
  }

  const colGrid = document.getElementById('profile-color-grid');
  colGrid.replaceChildren();
  for (const hex of PROFILE_ACCENT_COLORS) {
    const btn = el('button', 'color-option', hex === profileDialogState.color ? '✓' : '');
    btn.type = 'button';
    btn.style.background = argbHexToCss(hex);
    btn.addEventListener('click', () => {
      profileDialogState.color = hex;
      renderProfilePickers();
    });
    colGrid.appendChild(btn);
  }
}

function openProfileDialog(profile) {
  profileDialogState = {
    editingProfile: profile,
    avatar: profile ? profile.avatarEmoji : PROFILE_AVATARS[0],
    color: profile ? profile.accentColorHex : PROFILE_ACCENT_COLORS[0]
  };
  document.getElementById('profile-dialog-title').textContent = profile ? 'Edit Child Profile' : 'Add Child Profile';
  document.getElementById('profile-save-btn').textContent = profile ? 'Save Changes' : 'Create Profile';
  document.getElementById('profile-name-input').value = profile ? profile.name : '';
  document.getElementById('profile-goal-input').value = String(profile ? profile.monthlyGoal : 100);
  document.getElementById('profile-reward-input').value = profile ? profile.rewardTitle : '';
  renderProfilePickers();
  profileDialog.showModal();
}

document.getElementById('profile-cancel-x').addEventListener('click', () => profileDialog.close());
document.getElementById('profile-cancel-btn').addEventListener('click', () => profileDialog.close());
profileForm.addEventListener('submit', (e) => {
  e.preventDefault();
  const name = document.getElementById('profile-name-input').value.trim();
  const goal = Math.max(parseInt(document.getElementById('profile-goal-input').value, 10) || 100, 10);
  const reward = document.getElementById('profile-reward-input').value.trim();
  if (!name) return;

  if (profileDialogState.editingProfile) {
    store.updateProfile({
      ...profileDialogState.editingProfile,
      name,
      avatarEmoji: profileDialogState.avatar,
      accentColorHex: profileDialogState.color,
      monthlyGoal: goal,
      rewardTitle: reward
    });
    showToast(`Updated ${name}'s profile`);
  } else {
    const newId = store.addProfile({
      name,
      avatarEmoji: profileDialogState.avatar,
      accentColorHex: profileDialogState.color,
      monthlyGoal: goal,
      rewardTitle: reward
    });
    state.selectedProfileId = newId;
    showToast(`Added profile for ${name}`);
  }
  triggerAutoCloudSync();
  profileDialog.close();
  render();
});

// 3. Presets Manager Dialog
const presetsDialog = document.getElementById('presets-dialog');
let presetPositive = true;

function renderPresetsManageList() {
  document.getElementById('preset-type-good').classList.toggle('is-selected', presetPositive);
  document.getElementById('preset-type-zap').classList.toggle('is-selected', !presetPositive);
  const listEl = document.getElementById('presets-manage-list');
  listEl.replaceChildren();
  for (const preset of store.getPresets()) {
    const row = el('div', 'preset-manage-row');
    const title = el('span', 'flex-1 small', `${preset.emoji} ${preset.title}`);
    const pts = el('strong', `small ${preset.defaultPoints >= 0 ? 'good-text' : 'bad-text'}`,
      preset.defaultPoints >= 0 ? `+${preset.defaultPoints} ⭐` : `${preset.defaultPoints} ⚡`);
    const del = el('button', 'icon-btn', '🗑️');
    del.type = 'button';
    del.addEventListener('click', () => {
      store.deletePreset(preset.id);
      triggerAutoCloudSync();
      renderPresetsManageList();
      render();
    });
    row.append(title, pts, del);
    listEl.appendChild(row);
  }
}

function openPresetsDialog() {
  presetPositive = true;
  renderPresetsManageList();
  presetsDialog.showModal();
}

document.getElementById('presets-close-btn').addEventListener('click', () => presetsDialog.close());
document.getElementById('preset-type-good').addEventListener('click', () => {
  presetPositive = true;
  renderPresetsManageList();
});
document.getElementById('preset-type-zap').addEventListener('click', () => {
  presetPositive = false;
  renderPresetsManageList();
});
document.getElementById('preset-add-form').addEventListener('submit', (e) => {
  e.preventDefault();
  const titleInput = document.getElementById('preset-title-input');
  const ptsInput = document.getElementById('preset-points-input');
  const title = titleInput.value.trim();
  const pts = Math.min(Math.max(parseInt(ptsInput.value, 10) || 0, 1), 1000);
  if (!title) return;
  store.addPreset({
    title,
    defaultPoints: presetPositive ? pts : -pts,
    emoji: presetPositive ? '⭐' : '⚡'
  });
  titleInput.value = '';
  triggerAutoCloudSync();
  renderPresetsManageList();
  render();
});

// 4. Parent PIN Dialog
const pinDialog = document.getElementById('pin-dialog');
let pinMode = 'unlock';
let pinFirst = null;
let pinInput = '';

function updatePinDialogUi(errorMsg = '') {
  const titleEl = document.getElementById('pin-dialog-title');
  const subEl = document.getElementById('pin-dialog-subtitle');
  if (pinMode === 'unlock') {
    titleEl.textContent = 'Parent PIN Required';
    subEl.textContent = 'Enter your 4-digit Parent PIN to make changes.';
  } else if (pinFirst) {
    titleEl.textContent = 'Confirm Parent PIN';
    subEl.textContent = 'Re-enter your 4-digit PIN to confirm.';
  } else {
    titleEl.textContent = isPinEnabled() ? 'Set New Parent PIN' : 'Create Parent PIN';
    subEl.textContent = 'Choose a 4-digit PIN to protect Stars, Zaps, and profiles.';
  }

  const dots = document.querySelectorAll('#pin-dots .pin-dot');
  dots.forEach((d, idx) => d.classList.toggle('is-filled', idx < pinInput.length));
  document.getElementById('pin-error-msg').textContent = errorMsg;
}

function buildPinKeypad() {
  const pad = document.getElementById('pin-keypad');
  pad.replaceChildren();
  const keys = ['1', '2', '3', '4', '5', '6', '7', '8', '9', '', '0', '⌫'];
  for (const key of keys) {
    if (key === '') {
      pad.appendChild(el('span', 'pin-key is-ghost'));
      continue;
    }
    const btn = el('button', 'pin-key', key);
    btn.type = 'button';
    btn.addEventListener('click', () => handlePinKey(key));
    pad.appendChild(btn);
  }
}

async function handlePinKey(key) {
  if (key === '⌫') {
    if (pinInput.length > 0) {
      pinInput = pinInput.slice(0, -1);
      updatePinDialogUi('');
    }
    return;
  }
  if (pinInput.length >= 4) return;
  pinInput += key;
  updatePinDialogUi('');
  if (pinInput.length < 4) return;

  const completed = pinInput;
  if (pinMode === 'unlock') {
    const res = await verifyParentPin(completed);
    if (res.status === 'ok') {
      state.parentUnlocked = true;
      pinDialog.close();
      render();
      const action = pendingParentAction;
      pendingParentAction = null;
      action?.();
    } else if (res.status === 'locked') {
      pinInput = '';
      updatePinDialogUi(`Too many attempts. Try again in ${res.secondsRemaining}s.`);
    } else {
      pinInput = '';
      updatePinDialogUi(`Incorrect PIN. ${res.attemptsRemaining} attempt(s) left.`);
    }
  } else {
    if (!pinFirst) {
      pinFirst = completed;
      pinInput = '';
      updatePinDialogUi('');
    } else if (completed === pinFirst) {
      await setParentPin(completed);
      state.parentUnlocked = true;
      pinDialog.close();
      showToast('Parent PIN saved! Tap Parent in the top bar to lock Kid View.');
      render();
    } else {
      pinFirst = null;
      pinInput = '';
      updatePinDialogUi('PINs did not match. Start again.');
    }
  }
}

function openPinDialog(mode) {
  pinMode = mode;
  pinFirst = null;
  pinInput = '';
  buildPinKeypad();
  updatePinDialogUi('');
  pinDialog.showModal();
}

document.getElementById('pin-cancel-btn').addEventListener('click', () => {
  pendingParentAction = null;
  pinDialog.close();
});

// 5. Constellation Milestone & 88 Atlas Dialogs
const constellationDialog = document.getElementById('constellation-dialog');
function openConstellationDialog(c, currentScore) {
  document.getElementById('constellation-emoji').textContent = c.emoji;
  document.getElementById('constellation-dialog-title').textContent = c.name;
  document.getElementById('constellation-subtitle').textContent = `${c.englishTitle} • Month ${c.month}`;
  document.getElementById('constellation-meta').textContent = `Alpha Star: ${c.alphaStar} (Required: ${c.requiredStars} ⭐ • You have: ${currentScore} ⭐)`;
  document.getElementById('constellation-briefing').textContent = c.astronomyBriefing;
  document.getElementById('constellation-lesson').textContent = c.lifeLesson;
  constellationDialog.showModal();
}
document.getElementById('constellation-close-btn').addEventListener('click', () => constellationDialog.close());

const atlasDialog = document.getElementById('atlas-dialog');
let atlasState = { initialMonth: 1, selectedMonth: 1, currentScore: 0 };

function renderAtlasContent() {
  const chips = document.getElementById('atlas-month-chips');
  chips.replaceChildren();
  for (let m = 1; m <= 12; m += 1) {
    const isSel = m === atlasState.selectedMonth;
    const isCur = m === atlasState.initialMonth;
    const btn = el('button', `filter-chip ${isSel ? 'is-selected' : ''}`, `${isCur ? '★ ' : ''}${formatShortMonthName(m)}`);
    btn.type = 'button';
    btn.addEventListener('click', () => {
      atlasState.selectedMonth = m;
      renderAtlasContent();
    });
    chips.appendChild(btn);
  }

  const list = getConstellationsForMonth(atlasState.selectedMonth);
  const unlockedCount = atlasState.selectedMonth === atlasState.initialMonth
    ? list.filter((c) => atlasState.currentScore >= c.requiredStars).length
    : 0;
  const monthName = formatMonthName(atlasState.selectedMonth);

  const banner = document.getElementById('atlas-banner');
  banner.replaceChildren();
  const bLeft = el('div');
  bLeft.append(
    el('strong', 'small', `${monthName} Sky Expedition`),
    el('div', 'muted-text small', `${list.length} Constellations in this month's sky`)
  );
  const bBadge = el('span', 'points-pill', atlasState.selectedMonth === atlasState.initialMonth
    ? `${unlockedCount} / ${list.length} Unlocked`
    : 'Upcoming Month');
  bBadge.style.background = 'var(--amber-soft)';
  bBadge.style.color = 'var(--amber)';
  banner.append(bLeft, bBadge);

  const listEl = document.getElementById('atlas-list');
  listEl.replaceChildren();
  for (const c of list) {
    const unlocked = atlasState.selectedMonth === atlasState.initialMonth && atlasState.currentScore >= c.requiredStars;
    const item = el('button', `atlas-item ${unlocked ? 'is-unlocked' : ''}`);
    item.type = 'button';
    const icon = el('div', 'avatar-circle lg', unlocked ? c.emoji : '🔒');
    icon.style.background = unlocked ? 'var(--navy)' : 'var(--surface-variant)';
    const col = el('div', 'flex-1');
    col.append(
      el('strong', '', `${c.name} (${c.englishTitle})`),
      el('div', 'muted-text small', `Alpha Star: ${c.alphaStar}`),
      el('div', 'small', unlocked ? `✅ Discovered at ${c.requiredStars} ⭐ • Tap for briefing` : `🔒 Requires ${c.requiredStars} ⭐ in ${monthName}`)
    );
    item.append(icon, col);
    item.addEventListener('click', () => openConstellationDialog(c, atlasState.currentScore));
    listEl.appendChild(item);
  }
}

function openAtlasDialog(initialMonth, currentScore) {
  atlasState = { initialMonth, selectedMonth: initialMonth, currentScore };
  renderAtlasContent();
  atlasDialog.showModal();
}
document.getElementById('atlas-close-btn').addEventListener('click', () => atlasDialog.close());

// 6. Account Dialog
const accountDialog = document.getElementById('account-dialog');
let accountCreateMode = true;

function updateAccountModeUi() {
  document.getElementById('account-dialog-title').textContent = accountCreateMode ? 'Link Parent Email' : 'Sign In to Kudoz';
  document.getElementById('account-mode-signup').classList.toggle('is-selected', accountCreateMode);
  document.getElementById('account-mode-signin').classList.toggle('is-selected', !accountCreateMode);
  document.getElementById('account-mode-desc').textContent = accountCreateMode
    ? "Back up your kids' Stars, Zaps & notes securely and sync across phones."
    : "Sign in with your linked parent email to restore and sync your family's data.";
  document.getElementById('account-forgot-btn').hidden = accountCreateMode;
  document.getElementById('account-submit-btn').textContent = accountCreateMode ? 'Link & Sync' : 'Sign In & Sync';
  document.getElementById('firebase-web-config-box').hidden = Boolean(readStoredFirebaseConfig());
}

function openAccountDialog() {
  accountCreateMode = true;
  document.getElementById('account-error-msg').hidden = true;
  document.getElementById('account-info-msg').hidden = true;
  updateAccountModeUi();
  accountDialog.showModal();
}

document.getElementById('account-cancel-x').addEventListener('click', () => accountDialog.close());
document.getElementById('account-cancel-btn').addEventListener('click', () => accountDialog.close());
document.getElementById('account-mode-signup').addEventListener('click', () => {
  accountCreateMode = true;
  updateAccountModeUi();
});
document.getElementById('account-mode-signin').addEventListener('click', () => {
  accountCreateMode = false;
  updateAccountModeUi();
});

document.getElementById('account-forgot-btn').addEventListener('click', async () => {
  const email = document.getElementById('account-email-input').value.trim();
  const errEl = document.getElementById('account-error-msg');
  const infoEl = document.getElementById('account-info-msg');
  errEl.hidden = true;
  infoEl.hidden = true;
  try {
    await cloud.sendPasswordReset(email);
    infoEl.textContent = `Password reset email sent to ${email}.`;
    infoEl.hidden = false;
  } catch (err) {
    errEl.textContent = err.message;
    errEl.hidden = false;
  }
});

document.getElementById('account-form').addEventListener('submit', async (e) => {
  e.preventDefault();
  const email = document.getElementById('account-email-input').value.trim();
  const password = document.getElementById('account-password-input').value;
  const errEl = document.getElementById('account-error-msg');
  const infoEl = document.getElementById('account-info-msg');
  const submitBtn = document.getElementById('account-submit-btn');
  errEl.hidden = true;
  infoEl.hidden = true;

  if (!readStoredFirebaseConfig()) {
    const apiKey = document.getElementById('fb-apikey-input').value;
    const appId = document.getElementById('fb-appid-input').value;
    saveFirebaseWebConfig(apiKey, appId);
  }

  submitBtn.disabled = true;
  submitBtn.textContent = 'Please wait...';
  try {
    if (accountCreateMode) {
      await cloud.signUp(email, password);
      await cloud.pushBackupToCloud(store.getBackupSnapshot());
      accountDialog.close();
      showToast('Account linked & synced to cloud!');
    } else {
      await cloud.signIn(email, password);
      const data = await cloud.pullBackupFromCloud();
      if (data.profiles.length > 0) {
        store.replaceAllData(data);
        state.selectedProfileId = store.getProfiles()[0]?.id ?? null;
        showToast(`Signed in & restored ${data.profiles.length} child profile(s)!`);
      } else {
        const snap = store.getBackupSnapshot();
        if (snap.profiles.length > 0) {
          await cloud.pushBackupToCloud(snap);
        }
        showToast('Signed in & synced!');
      }
      accountDialog.close();
    }
    render();
  } catch (err) {
    errEl.textContent = err.message;
    errEl.hidden = false;
  } finally {
    submitBtn.disabled = false;
    updateAccountModeUi();
  }
});

// 7. Confirmation Dialog
const confirmDialog = document.getElementById('confirm-dialog');
let confirmHandler = null;
function openConfirmDialog(title, message, yesLabel, onConfirm) {
  document.getElementById('confirm-dialog-title').textContent = title;
  document.getElementById('confirm-dialog-message').textContent = message;
  document.getElementById('confirm-dialog-yes').textContent = yesLabel;
  confirmHandler = onConfirm;
  confirmDialog.showModal();
}
confirmDialog.addEventListener('close', () => {
  if (confirmDialog.returnValue === 'confirm') {
    confirmHandler?.();
  }
  confirmHandler = null;
});

// JSON File Restore
jsonImportInput.addEventListener('change', async () => {
  const file = jsonImportInput.files?.[0];
  jsonImportInput.value = '';
  if (!file) return;
  try {
    const text = await file.text();
    const parsed = parseBackupJson(text);
    store.replaceAllData(parsed);
    state.selectedProfileId = store.getProfiles()[0]?.id ?? null;
    triggerAutoCloudSync();
    showToast(`Restored ${parsed.profiles.length} profile(s) & ${parsed.entries.length} entries!`);
    render();
  } catch (err) {
    showToast(`Restore failed: ${err.message}`);
  }
});

// Service Worker Registration
if ('serviceWorker' in navigator) {
  window.addEventListener('load', () => {
    navigator.serviceWorker.register('./sw.js').catch(() => {});
  });
}

// Initial setup
setupDialogBehavior();
render();
