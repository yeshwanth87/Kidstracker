const PIN_STORAGE_KEY = 'kudoz_pin_security_v1';
const PBKDF2_ITERATIONS = 120000;
const MAX_FAILED_ATTEMPTS = 5;

function toHex(bytes) {
  return Array.from(bytes, (b) => b.toString(16).padStart(2, '0')).join('');
}

function constantTimeEqual(a, b) {
  if (typeof a !== 'string' || typeof b !== 'string' || a.length !== b.length) {
    return false;
  }
  let diff = 0;
  for (let i = 0; i < a.length; i += 1) {
    diff |= a.charCodeAt(i) ^ b.charCodeAt(i);
  }
  return diff === 0;
}

export function generateSaltHex() {
  const bytes = new Uint8Array(32);
  crypto.getRandomValues(bytes);
  return toHex(bytes);
}

export async function hashPin(pin, saltHex) {
  const enc = new TextEncoder();
  const keyMaterial = await crypto.subtle.importKey(
    'raw',
    enc.encode(pin),
    'PBKDF2',
    false,
    ['deriveBits']
  );
  const bits = await crypto.subtle.deriveBits(
    {
      name: 'PBKDF2',
      salt: enc.encode(saltHex),
      iterations: PBKDF2_ITERATIONS,
      hash: 'SHA-256'
    },
    keyMaterial,
    256
  );
  return toHex(new Uint8Array(bits));
}

function readPinRecord() {
  try {
    const raw = localStorage.getItem(PIN_STORAGE_KEY);
    return raw ? JSON.parse(raw) : {};
  } catch {
    return {};
  }
}

function writePinRecord(record) {
  localStorage.setItem(PIN_STORAGE_KEY, JSON.stringify(record));
}

export function isPinEnabled() {
  const rec = readPinRecord();
  return Boolean(rec.enabled && rec.salt && rec.hash);
}

export async function setParentPin(pin) {
  const salt = generateSaltHex();
  const hash = await hashPin(pin, salt);
  writePinRecord({
    enabled: true,
    salt,
    hash,
    failedAttempts: 0,
    lockoutUntil: 0
  });
}

export async function verifyParentPin(pin) {
  const rec = readPinRecord();
  if (!rec.salt || !rec.hash) {
    return { status: 'invalid', attemptsRemaining: MAX_FAILED_ATTEMPTS };
  }

  const now = Date.now();
  if (rec.lockoutUntil && now < rec.lockoutUntil) {
    const secondsRemaining = Math.ceil((rec.lockoutUntil - now) / 1000);
    return { status: 'locked', secondsRemaining };
  }

  const actual = await hashPin(pin, rec.salt);
  if (constantTimeEqual(actual, rec.hash)) {
    rec.failedAttempts = 0;
    rec.lockoutUntil = 0;
    writePinRecord(rec);
    return { status: 'ok' };
  }

  const failed = (rec.failedAttempts || 0) + 1;
  rec.failedAttempts = failed;
  if (failed >= MAX_FAILED_ATTEMPTS) {
    const overflow = failed - MAX_FAILED_ATTEMPTS;
    const cooldownSeconds = Math.min(30 * (1 << Math.min(overflow, 4)), 300);
    rec.lockoutUntil = now + cooldownSeconds * 1000;
    writePinRecord(rec);
    return { status: 'locked', secondsRemaining: cooldownSeconds };
  }

  writePinRecord(rec);
  return { status: 'invalid', attemptsRemaining: MAX_FAILED_ATTEMPTS - failed };
}

export function disableParentPin() {
  localStorage.removeItem(PIN_STORAGE_KEY);
}
