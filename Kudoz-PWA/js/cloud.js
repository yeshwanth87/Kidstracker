const CONFIG_STORAGE_KEY = 'kudoz_firebase_web_config_v1';
const FIREBASE_APP_URL = 'https://www.gstatic.com/firebasejs/11.10.0/firebase-app.js';
const FIREBASE_AUTH_URL = 'https://www.gstatic.com/firebasejs/11.10.0/firebase-auth.js';
const FIREBASE_FIRESTORE_URL = 'https://www.gstatic.com/firebasejs/11.10.0/firebase-firestore.js';

export const DEFAULT_PROJECT_META = {
  projectId: 'kudoz-kids-20261118',
  authDomain: 'kudoz-kids-20261118.firebaseapp.com',
  storageBucket: 'kudoz-kids-20261118.firebasestorage.app',
  messagingSenderId: '525788262045'
};

export function readStoredFirebaseConfig() {
  try {
    const raw = localStorage.getItem(CONFIG_STORAGE_KEY);
    if (!raw) return null;
    const parsed = JSON.parse(raw);
    if (parsed && parsed.apiKey && parsed.appId) {
      return { ...DEFAULT_PROJECT_META, ...parsed };
    }
    return null;
  } catch {
    return null;
  }
}

export function saveFirebaseWebConfig(apiKey, appId) {
  const cleanKey = apiKey.trim();
  const cleanAppId = appId.trim();
  if (!cleanKey || !cleanAppId) return null;
  const cfg = { ...DEFAULT_PROJECT_META, apiKey: cleanKey, appId: cleanAppId };
  localStorage.setItem(CONFIG_STORAGE_KEY, JSON.stringify(cfg));
  return cfg;
}

export class CloudSyncManager {
  constructor(onStateChange) {
    this.onStateChange = onStateChange;
    this.sdk = null;
    this.app = null;
    this.auth = null;
    this.db = null;
    this.state = {
      isConfigured: Boolean(readStoredFirebaseConfig()),
      isSignedIn: false,
      uid: null,
      email: null,
      isSyncing: false,
      lastSyncMillis: null
    };
  }

  emit(patch) {
    this.state = { ...this.state, ...patch };
    this.onStateChange?.(this.state);
  }

  async ensureInitialized() {
    const cfg = readStoredFirebaseConfig();
    if (!cfg) {
      this.emit({ isConfigured: false });
      throw new Error('Firebase Web config not set yet. Enter your Web apiKey and appId from Firebase Console.');
    }

    if (!this.sdk) {
      const [appMod, authMod, fsMod] = await Promise.all([
        import(FIREBASE_APP_URL),
        import(FIREBASE_AUTH_URL),
        import(FIREBASE_FIRESTORE_URL)
      ]);
      this.sdk = { appMod, authMod, fsMod };
      this.app = appMod.getApps().length ? appMod.getApps()[0] : appMod.initializeApp(cfg);
      this.auth = authMod.getAuth(this.app);
      this.db = fsMod.getFirestore(this.app);

      authMod.onAuthStateChanged(this.auth, (user) => {
        this.emit({
          isConfigured: true,
          isSignedIn: Boolean(user),
          uid: user ? user.uid : null,
          email: user ? user.email : null
        });
      });
    }
    this.emit({ isConfigured: true });
  }

  async signUp(email, password) {
    await this.ensureInitialized();
    const cred = await this.sdk.authMod.createUserWithEmailAndPassword(this.auth, email.trim(), password);
    return cred.user.uid;
  }

  async signIn(email, password) {
    await this.ensureInitialized();
    const cred = await this.sdk.authMod.signInWithEmailAndPassword(this.auth, email.trim(), password);
    return cred.user.uid;
  }

  async sendPasswordReset(email) {
    await this.ensureInitialized();
    await this.sdk.authMod.sendPasswordResetEmail(this.auth, email.trim());
  }

  async signOut() {
    if (this.auth && this.sdk) {
      await this.sdk.authMod.signOut(this.auth);
    }
    this.emit({ isSignedIn: false, uid: null, email: null, isSyncing: false });
  }

  async pushBackupToCloud(backup) {
    await this.ensureInitialized();
    const user = this.auth.currentUser;
    if (!user) throw new Error('Not signed in.');

    const { doc, setDoc, collection, getDocs, writeBatch } = this.sdk.fsMod;
    const userDocRef = doc(this.db, 'users', user.uid);

    this.emit({ isSyncing: true });
    try {
      await setDoc(userDocRef, {
        email: (user.email || '').slice(0, 254),
        updatedAt: Date.now()
      });

      const desiredProfiles = new Map();
      for (const p of backup.profiles) {
        if (p.id > 0) {
          desiredProfiles.set(String(p.id), {
            id: p.id,
            name: (p.name || 'Child').trim().slice(0, 80) || 'Child',
            avatarEmoji: (p.avatarEmoji || '🦁').slice(0, 16) || '🦁',
            accentColorHex: Number(p.accentColorHex) || 0xFF4F46E5,
            monthlyGoal: Math.min(Math.max(Number(p.monthlyGoal) || 100, 10), 100000),
            rewardTitle: (p.rewardTitle || '').trim().slice(0, 120),
            createdAt: Math.max(Number(p.createdAt) || 0, 0)
          });
        }
      }
      await this.syncSubcollection(userDocRef, 'profiles', desiredProfiles, { collection, getDocs, doc, writeBatch });

      const desiredEntries = new Map();
      for (const e of backup.entries) {
        if (e.id > 0 && e.profileId > 0 && e.points !== 0) {
          desiredEntries.set(String(e.id), {
            id: e.id,
            profileId: e.profileId,
            title: (e.title || 'Entry').trim().slice(0, 120) || 'Entry',
            points: Math.min(Math.max(Number(e.points), -1000), 1000),
            notes: (e.notes || '').trim().slice(0, 1000),
            timestamp: Math.max(Number(e.timestamp) || 0, 0)
          });
        }
      }
      await this.syncSubcollection(userDocRef, 'entries', desiredEntries, { collection, getDocs, doc, writeBatch });

      const desiredPresets = new Map();
      for (const pr of backup.presets) {
        if (pr.id > 0 && pr.defaultPoints !== 0) {
          desiredPresets.set(String(pr.id), {
            id: pr.id,
            title: (pr.title || 'Habit').trim().slice(0, 120) || 'Habit',
            defaultPoints: Math.min(Math.max(Number(pr.defaultPoints), -1000), 1000),
            emoji: (pr.emoji || '⭐').slice(0, 16) || '⭐'
          });
        }
      }
      await this.syncSubcollection(userDocRef, 'presets', desiredPresets, { collection, getDocs, doc, writeBatch });

      this.emit({ isSyncing: false, lastSyncMillis: Date.now() });
    } catch (err) {
      this.emit({ isSyncing: false });
      throw err;
    }
  }

  async pullBackupFromCloud() {
    await this.ensureInitialized();
    const user = this.auth.currentUser;
    if (!user) throw new Error('Not signed in.');

    const { doc, collection, getDocs } = this.sdk.fsMod;
    const userDocRef = doc(this.db, 'users', user.uid);

    this.emit({ isSyncing: true });
    try {
      const profilesSnap = await getDocs(collection(userDocRef, 'profiles'));
      const profiles = profilesSnap.docs
        .map((d) => d.data())
        .filter((d) => typeof d.id === 'number' && typeof d.name === 'string')
        .map((d) => ({
          id: d.id,
          name: d.name,
          avatarEmoji: d.avatarEmoji || '🦁',
          accentColorHex: d.accentColorHex ?? 0xFF4F46E5,
          monthlyGoal: d.monthlyGoal ?? 100,
          rewardTitle: d.rewardTitle || '',
          createdAt: d.createdAt ?? Date.now()
        }));

      const entriesSnap = await getDocs(collection(userDocRef, 'entries'));
      const entries = entriesSnap.docs
        .map((d) => d.data())
        .filter((d) => typeof d.id === 'number' && typeof d.profileId === 'number' && typeof d.title === 'string' && typeof d.points === 'number')
        .map((d) => ({
          id: d.id,
          profileId: d.profileId,
          title: d.title,
          points: d.points,
          notes: d.notes || '',
          timestamp: d.timestamp ?? Date.now()
        }));

      const presetsSnap = await getDocs(collection(userDocRef, 'presets'));
      const presets = presetsSnap.docs
        .map((d) => d.data())
        .filter((d) => typeof d.id === 'number' && typeof d.title === 'string' && typeof d.defaultPoints === 'number')
        .map((d) => ({
          id: d.id,
          title: d.title,
          defaultPoints: d.defaultPoints,
          emoji: d.emoji || '⭐'
        }));

      this.emit({ isSyncing: false, lastSyncMillis: Date.now() });
      return { profiles, entries, presets };
    } catch (err) {
      this.emit({ isSyncing: false });
      throw err;
    }
  }

  async deleteAccountAndCloudData() {
    await this.ensureInitialized();
    const user = this.auth.currentUser;
    if (!user) throw new Error('Not signed in.');

    const { doc, collection, getDocs, deleteDoc, writeBatch } = this.sdk.fsMod;
    const userDocRef = doc(this.db, 'users', user.uid);

    this.emit({ isSyncing: true });
    try {
      for (const name of ['entries', 'profiles', 'presets']) {
        const snap = await getDocs(collection(userDocRef, name));
        const docs = snap.docs;
        for (let i = 0; i < docs.length; i += 400) {
          const batch = writeBatch(this.db);
          docs.slice(i, i + 400).forEach((d) => batch.delete(d.ref));
          await batch.commit();
        }
      }
      await deleteDoc(userDocRef);
      await this.sdk.authMod.deleteUser(user);
      this.emit({ isSignedIn: false, uid: null, email: null, isSyncing: false });
    } catch (err) {
      this.emit({ isSyncing: false });
      throw err;
    }
  }

  async syncSubcollection(parentDocRef, name, desiredDocs, { collection, getDocs, doc, writeBatch }) {
    const colRef = collection(parentDocRef, name);
    const snap = await getDocs(colRef);
    const existingIds = new Set(snap.docs.map((d) => d.id));
    const toDelete = Array.from(existingIds).filter((id) => !desiredDocs.has(id));
    const entries = Array.from(desiredDocs.entries());

    for (let i = 0; i < entries.length; i += 400) {
      const batch = writeBatch(this.db);
      for (const [docId, payload] of entries.slice(i, i + 400)) {
        batch.set(doc(colRef, docId), payload);
      }
      await batch.commit();
    }

    for (let i = 0; i < toDelete.length; i += 400) {
      const batch = writeBatch(this.db);
      for (const docId of toDelete.slice(i, i + 400)) {
        batch.delete(doc(colRef, docId));
      }
      await batch.commit();
    }
  }
}
