// =============================================
// ANPR SYSTEM — UI RENDERING
// =============================================

const UI = (() => {

  let currentResult = null;

  // ── Toast ────────────────────────────────
  let toastTimer;

  function showToast(msg, type = 'info') {
    const t = document.getElementById('toast');
    t.textContent = msg;
    t.className = `toast ${type} show`;
    clearTimeout(toastTimer);
    toastTimer = setTimeout(() => { t.className = 'toast'; }, 3200);
  }

  // ── Processing overlay ───────────────────
  function showProcessing(steps) {
    const overlay = document.getElementById('processingOverlay');
    const textEl  = document.getElementById('procText');
    const resultContent = document.getElementById('resultContent');
    const resultIdle    = document.getElementById('resultIdle');

    resultContent.style.display = 'none';
    resultIdle.style.display    = 'none';
    overlay.style.display       = 'flex';

    let i = 0;
    textEl.textContent = steps[0];

    const interval = setInterval(() => {
      i++;
      if (i < steps.length) {
        textEl.textContent = steps[i];
      } else {
        clearInterval(interval);
      }
    }, 220);

    return interval;
  }

  function hideProcessing() {
    document.getElementById('processingOverlay').style.display = 'none';
  }

  // ── Confidence ring ──────────────────────
  function animateConfRing(conf) {
    const fill = document.getElementById('confRingFill');
    const valEl = document.getElementById('confVal');
    const circ  = 2 * Math.PI * 32; // r=32

    // Set colour based on confidence
    const color = conf >= 85 ? '#00ff88' : conf >= 65 ? '#ffaa00' : '#ff4444';
    fill.setAttribute('stroke', color);

    const offset = circ * (1 - conf / 100);
    let current = circ;
    const step  = (circ - offset) / 40;

    let count = 0;
    const iv = setInterval(() => {
      current -= step;
      if (current <= offset || count >= 40) {
        fill.setAttribute('stroke-dashoffset', offset);
        clearInterval(iv);
      } else {
        fill.setAttribute('stroke-dashoffset', current);
      }
      count++;
    }, 20);

    // Animate number
    let num = 0;
    const numStep = conf / 30;
    const numIv = setInterval(() => {
      num += numStep;
      if (num >= conf) { valEl.textContent = conf; clearInterval(numIv); }
      else valEl.textContent = Math.floor(num);
    }, 25);
  }

  // ── Status banner ────────────────────────
  const STATUS_CONFIG = {
    clear:   { icon: '✓', msg: 'VEHICLE CLEAR — NO ALERTS',       cls: 'clear'   },
    flagged: { icon: '⚠', msg: 'VEHICLE FLAGGED — STOP & INSPECT', cls: 'flagged' },
    expired: { icon: '⏰', msg: 'REGISTRATION EXPIRED',             cls: 'expired' },
    stolen:  { icon: '🚨', msg: 'STOLEN VEHICLE — ALERT UNITS',    cls: 'flagged' }
  };

  function renderStatus(status) {
    const cfg = STATUS_CONFIG[status] || STATUS_CONFIG.clear;
    const banner = document.getElementById('statusBanner');
    document.getElementById('statusIcon').textContent = cfg.icon;
    document.getElementById('statusMsg').textContent  = cfg.msg;
    banner.className = `status-banner ${cfg.cls}`;
  }

  // ── Info grid ────────────────────────────
  function renderInfoGrid(result) {
    const grid = document.getElementById('infoGrid');
    const cells = [
      { label: 'STATE',            value: result.state },
      { label: 'DISTRICT',         value: result.district },
      { label: 'VEHICLE TYPE',     value: result.vehicleType },
      { label: 'REG. YEAR',        value: result.registrationYear },
      { label: 'OWNER',            value: result.owner },
      { label: 'CONFIDENCE',       value: result.confidence + '%' },
      { label: 'SCAN TIME',        value: result.timestamp },
      { label: 'DATE',             value: result.date }
    ];

    grid.innerHTML = cells.map(c => `
      <div class="info-cell">
        <div class="info-cell-label">${c.label}</div>
        <div class="info-cell-value">${c.value}</div>
      </div>
    `).join('');
  }

  // ── Detection box on image ───────────────
  function showDetectionBox() {
    const box = document.getElementById('detectionBox');
    // Random-ish position in lower half of image
    const left = 10 + Math.random() * 20;
    const width = 50 + Math.random() * 15;
    box.style.left  = left + '%';
    box.style.top   = '52%';
    box.style.width = width + '%';
    box.style.height = '22%';
    box.style.display = 'block';
  }

  // ── Main render result ───────────────────
  function renderResult(result) {
    currentResult = result;

    document.getElementById('resultIdle').style.display    = 'none';
    document.getElementById('processingOverlay').style.display = 'none';
    const content = document.getElementById('resultContent');
    content.style.display = 'flex';

    // Plate number
    document.getElementById('plateNumber').textContent = result.plate;

    // Confidence ring
    animateConfRing(result.confidence);

    // Status
    renderStatus(result.status);

    // Info grid
    renderInfoGrid(result);

    if (result.imageUsed) showDetectionBox();
  }

  // ── Plate format hint ────────────────────
  function plateInputFormatting(input) {
    let v = input.value.replace(/[^A-Za-z0-9]/g,'').toUpperCase().slice(0, 13);

    // Auto-format as user types: XX 00 XX 0000
    if (v.length > 2)  v = v.slice(0,2)  + ' ' + v.slice(2);
    if (v.length > 5)  v = v.slice(0,5)  + ' ' + v.slice(5);
    if (v.length > 8)  v = v.slice(0,8)  + ' ' + v.slice(8);
    if (v.length > 12) v = v.slice(0,12) + ' ' + v.slice(12);

    input.value = v;
  }

  // ── Sys clock ────────────────────────────
  function startClock() {
    const el = document.getElementById('sysTime');
    function tick() {
      el.textContent = new Date().toLocaleTimeString('en-IN', { hour12: false });
    }
    tick(); setInterval(tick, 1000);
  }

  return {
    showToast,
    showProcessing,
    hideProcessing,
    renderResult,
    plateInputFormatting,
    startClock,
    getCurrentResult: () => currentResult
  };
})();
