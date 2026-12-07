// =============================================
// ANPR SYSTEM — MAIN CONTROLLER
// =============================================

// ── Init ──────────────────────────────────
document.addEventListener('DOMContentLoaded', () => {
  UI.startClock();
  setupFileInput();
  setupDragDrop();
  setupPlateInput();
});

// ── File input & preview ─────────────────
function setupFileInput() {
  const input = document.getElementById('fileInput');
  input.addEventListener('change', e => {
    const file = e.target.files[0];
    if (!file) return;
    loadImagePreview(file);
  });
}

function loadImagePreview(file) {
  const url = URL.createObjectURL(file);
  const img  = document.getElementById('previewImg');
  img.src = url;

  const container = document.getElementById('previewContainer');
  container.style.display = 'flex';

  // Hide detection box until scan
  document.getElementById('detectionBox').style.display = 'none';

  // Show file meta
  const kb = (file.size / 1024).toFixed(1);
  document.getElementById('previewMeta').textContent =
    `${file.name} · ${kb} KB · ${file.type.split('/')[1].toUpperCase()}`;

  // Auto-fill plate input with mock OCR result
  const guessed = Recognition.mockImageOCR();
  const plateInput = document.getElementById('plateInput');
  plateInput.value = guessed;
  plateInput.focus();

  window._hasImage = true;
}

// ── Drag & drop ───────────────────────────
function setupDragDrop() {
  const zone = document.getElementById('dropZone');

  zone.addEventListener('dragover',  e => { e.preventDefault(); zone.classList.add('dragover'); });
  zone.addEventListener('dragleave', () => zone.classList.remove('dragover'));
  zone.addEventListener('drop',      e => {
    e.preventDefault();
    zone.classList.remove('dragover');
    const file = e.dataTransfer.files[0];
    if (file && file.type.startsWith('image/')) {
      loadImagePreview(file);
    } else {
      UI.showToast('Please drop an image file.', 'error');
    }
  });
}

// ── Plate input — auto-format + enter ────
function setupPlateInput() {
  const input = document.getElementById('plateInput');
  input.addEventListener('input', () => UI.plateInputFormatting(input));
  input.addEventListener('keydown', e => {
    if (e.key === 'Enter') runRecognition();
  });
}

// ── Core: run recognition ─────────────────
async function runRecognition() {
  const plateText = document.getElementById('plateInput').value.trim();
  const hasImage  = !!window._hasImage;

  if (!plateText) {
    UI.showToast('Enter a plate number or upload an image.', 'warning');
    return;
  }

  const btn = document.getElementById('scanBtn');
  btn.disabled = true;

  // Show processing
  const steps    = Recognition.getProcSteps();
  const interval = UI.showProcessing(steps);

  try {
    const result = await Recognition.recognise(plateText, hasImage);
    clearInterval(interval);
    UI.hideProcessing();
    UI.renderResult(result);

    // Toast based on status
    const toastMap = {
      clear:   ['Vehicle is CLEAR — no alerts.', 'success'],
      flagged: ['⚠ FLAGGED plate detected!',     'error'  ],
      expired: ['Registration EXPIRED.',          'warning'],
      stolen:  ['🚨 STOLEN vehicle alert!',       'error'  ]
    };
    const [msg, type] = toastMap[result.status] || ['Recognition complete.', 'info'];
    UI.showToast(msg, type);

  } catch (err) {
    clearInterval(interval);
    UI.hideProcessing();
    UI.showToast(err.message, 'error');
    document.getElementById('resultIdle').style.display = 'flex';
  }

  btn.disabled = false;
}

// ── Log entry ─────────────────────────────
function logEntry() {
  const result = UI.getCurrentResult();
  if (!result) {
    UI.showToast('Nothing to log — run a scan first.', 'warning');
    return;
  }
  LogManager.addEntry(result);
  UI.showToast('Entry added to log.', 'success');
}

// ── Print result ──────────────────────────
function printResult() {
  const result = UI.getCurrentResult();
  if (!result) {
    UI.showToast('Nothing to print.', 'warning');
    return;
  }
  window.print();
}

// ── Clear log ─────────────────────────────
function clearLog() {
  if (confirm('Clear all log entries?')) {
    LogManager.clear();
    UI.showToast('Log cleared.', 'info');
  }
}

// ── Export CSV ────────────────────────────
function exportCSV() {
  const ok = LogManager.exportCSV();
  if (ok) UI.showToast('CSV exported.', 'success');
  else    UI.showToast('No entries to export — log some scans first.', 'warning');
}

// ── Export JSON ───────────────────────────
function exportJSON() {
  const ok = LogManager.exportJSON();
  if (ok) UI.showToast('JSON exported.', 'success');
  else    UI.showToast('No entries to export — log some scans first.', 'warning');
}
