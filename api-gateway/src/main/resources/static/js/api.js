const API_BASE = '/api';

async function apiFetch(path, options = {}) {
  const res = await fetch(API_BASE + path, {
    headers: { 'Content-Type': 'application/json', ...(options.headers || {}) },
    ...options,
  });
  if (!res.ok) {
    let detail = '';
    try { detail = await res.text(); } catch (e) { /* ignore */ }
    throw new Error(`Request failed (HTTP ${res.status})${detail ? ': ' + detail : ''}`);
  }
  if (res.status === 204) return null;
  const text = await res.text();
  return text ? JSON.parse(text) : null;
}

const apiGet = (path) => apiFetch(path);
const apiPost = (path, body) => apiFetch(path, { method: 'POST', body: JSON.stringify(body) });
const apiPut = (path, body) => apiFetch(path, { method: 'PUT', body: JSON.stringify(body) });
const apiPatch = (path, body) => apiFetch(path, { method: 'PATCH', body: JSON.stringify(body) });
const apiDelete = (path) => apiFetch(path, { method: 'DELETE' });

function escapeHtml(value) {
  if (value === null || value === undefined) return '';
  return String(value)
    .replaceAll('&', '&amp;')
    .replaceAll('<', '&lt;')
    .replaceAll('>', '&gt;')
    .replaceAll('"', '&quot;');
}

function showAlert(container, message, kind = 'error') {
  container.innerHTML = `<div class="alert alert-${kind}">${escapeHtml(message)}</div>`;
}

function clearAlert(container) {
  container.innerHTML = '';
}

function formatMoney(value) {
  if (value === null || value === undefined || value === '') return '—';
  const n = Number(value);
  return Number.isNaN(n) ? String(value) : `$${n.toFixed(2)}`;
}

function statusBadgeClass(status) {
  const positive = ['ACTIVE', 'APPROVED', 'PAID', 'CLOSED'];
  const negative = ['LAPSED', 'CANCELLED', 'DENIED'];
  const pending = ['FILED', 'UNDER_REVIEW'];
  if (positive.includes(status)) return 'badge-success';
  if (negative.includes(status)) return 'badge-danger';
  if (pending.includes(status)) return 'badge-warning';
  return '';
}

function highlightNav() {
  const page = document.body.dataset.page;
  if (!page) return;
  document.querySelectorAll('.topbar nav a').forEach((a) => {
    if (a.dataset.page === page) a.classList.add('active');
  });
}

document.addEventListener('DOMContentLoaded', highlightNav);
