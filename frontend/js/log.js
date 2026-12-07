// =============================================
// ANPR SYSTEM — LOG MANAGER
// =============================================

const LogManager = (() => {
  let entries = [];

  // ── Add entry ────────────────────────────
  function addEntry(result) {
    const entry = {
      id:     Date.now(),
      plate:  result.plate,
      state:  result.state,
      type:   result.vehicleType,
      status: result.status,
      conf:   result.confidence,
      time:   result.timestamp,
      date:   result.date,
      owner:  result.owner
    };
    entries.unshift(entry);
    renderLog();
    updateStats();
    return entry;
  }

  // ── Render log list ──────────────────────
  function renderLog() {
    const container = document.getElementById('logList');

    if (!entries.length) {
      container.innerHTML = `
        <div class="log-empty">
          <svg viewBox="0 0 48 48" fill="none" stroke="currentColor" stroke-width="1.2">
            <rect x="8" y="8" width="32" height="32" rx="2" stroke-dasharray="3 2"/>
            <path d="M16 24h16M16 30h10"/>
          </svg>
          <p>No entries logged yet</p>
        </div>`;
      return;
    }

    const dotClass = { clear:'dot-clear', flagged:'dot-flagged', expired:'dot-expired', stolen:'dot-flagged' };

    container.innerHTML = entries.map(e => `
      <div class="log-entry" title="${e.owner} | ${e.type} | ${e.state}">
        <span class="log-status-dot ${dotClass[e.status] || 'dot-clear'}"></span>
        <span class="log-plate-text">${e.plate}</span>
        <span class="log-meta">${e.conf}%<br>${e.time}</span>
      </div>
    `).join('');
  }

  // ── Update stats chips ───────────────────
  function updateStats() {
    document.getElementById('st-total').textContent = entries.length;
    document.getElementById('st-clear').textContent = entries.filter(e => e.status === 'clear').length;
    document.getElementById('st-flag').textContent  = entries.filter(e => e.status === 'flagged' || e.status === 'stolen').length;
    document.getElementById('st-exp').textContent   = entries.filter(e => e.status === 'expired').length;
  }

  // ── Clear log ────────────────────────────
  function clear() {
    entries = [];
    renderLog();
    updateStats();
  }

  // ── Export CSV ───────────────────────────
  function exportCSV() {
    if (!entries.length) return false;
    const headers = ['Plate','State','Vehicle Type','Owner','Status','Confidence','Time','Date'];
    const rows = entries.map(e =>
      [e.plate, e.state, e.type, e.owner, e.status, e.conf + '%', e.time, e.date]
        .map(v => `"${v}"`)
        .join(',')
    );
    const csv = [headers.join(','), ...rows].join('\r\n');
    downloadFile(csv, 'anpr-log.csv', 'text/csv');
    return true;
  }

  // ── Export JSON ──────────────────────────
  function exportJSON() {
    if (!entries.length) return false;
    const json = JSON.stringify({ exported: new Date().toISOString(), entries }, null, 2);
    downloadFile(json, 'anpr-log.json', 'application/json');
    return true;
  }

  // ── File download helper ─────────────────
  function downloadFile(content, filename, mime) {
    const blob = new Blob([content], { type: mime });
    const url  = URL.createObjectURL(blob);
    const a    = document.createElement('a');
    a.href = url; a.download = filename;
    document.body.appendChild(a);
    a.click();
    document.body.removeChild(a);
    URL.revokeObjectURL(url);
  }

  return { addEntry, clear, exportCSV, exportJSON };
})();
