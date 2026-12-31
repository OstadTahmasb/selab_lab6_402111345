import { test } from 'node:test';
import assert from 'node:assert/strict';
import { gradeLabel, formatDateTime } from '../frontend/src/format.js';
import { storedUserId, storeUserId } from '../frontend/src/api.js';

test('distinguish zero credit from an ungraded submission', () => {
  assert.equal(gradeLabel(null), 'نمره‌داده‌نشده');
  assert.equal(gradeLabel(0, 'F'), '0 (F)');
});

test('reject invalid dates and pad local time', () => {
  assert.equal(formatDateTime('invalid'), '—');
  assert.equal(formatDateTime('2026-03-05T07:09:00'), '2026-03-05 07:09');
});

test('remember and clear the selected demo user', t => {
  const values = new Map();
  globalThis.window = { localStorage: {
    setItem: (k, v) => values.set(k, v),
    getItem: k => values.get(k),
    removeItem: k => values.delete(k)
  } };
  t.after(() => delete globalThis.window);
  storeUserId(7);
  assert.equal(storedUserId(), 7);
  storeUserId(null);
  assert.equal(storedUserId(), null);
});
