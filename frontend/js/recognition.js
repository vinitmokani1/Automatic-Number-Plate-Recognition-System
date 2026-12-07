// =============================================
// ANPR SYSTEM — RECOGNITION ENGINE
// Simulates OCR + backend lookup
// =============================================

const Recognition = (() => {

  // Processing steps shown during scan animation
  const PROC_STEPS = [
    'INITIALISING ANPR ENGINE...',
    'LOADING IMAGE BUFFER...',
    'RUNNING EDGE DETECTION...',
    'LOCATING PLATE REGION...',
    'APPLYING OCR FILTER...',
    'DECODING CHARACTERS...',
    'QUERYING DATABASE...',
    'CROSS-REFERENCING RECORDS...',
    'GENERATING REPORT...'
  ];

  /**
   * Calculate simulated OCR confidence
   * Returns 0–100
   */
  function calcConfidence(plate, hasImage) {
    const raw = normalisePlate(plate);
    const isValid = isValidPlateFormat(raw);
    const base = isValid ? 82 : 61;
    const imageBonus = hasImage ? 8 : 0;
    const noise = Math.floor(Math.random() * 10) - 3;
    return Math.min(99, Math.max(45, base + imageBonus + noise));
  }

  /**
   * Simulate region/district info
   */
  function getDistrictInfo(distCode, stateCode) {
    const map = {
      'MH': { '01':'Mumbai','02':'Mumbai (West)','12':'Pune','14':'Nashik' },
      'DL': { '01':'North Delhi','02':'South Delhi','08':'East Delhi' },
      'KA': { '01':'Bengaluru (Central)','03':'Bengaluru (West)','05':'Mysuru' },
      'TN': { '01':'Chennai (North)','09':'Coimbatore','11':'Madurai' },
      'GJ': { '01':'Ahmedabad','05':'Surat','07':'Vadodara' },
      'UP': { '14':'Lucknow','16':'Kanpur','32':'Agra' },
    };
    return (map[stateCode] && map[stateCode][distCode]) || `District ${distCode}`;
  }

  /**
   * Get year range from series letter (mock)
   */
  function getYearRange() {
    const yr = 2015 + Math.floor(Math.random() * 8);
    return `${yr}`;
  }

  /**
   * Main recognition function
   * Returns a promise that resolves with result object
   */
  function recognise(plateText, hasImage = false) {
    return new Promise((resolve, reject) => {
      if (!plateText || plateText.trim().length < 6) {
        reject(new Error('Plate number too short — enter at least 6 characters.'));
        return;
      }

      const plate   = parsePlate(plateText);
      const conf    = calcConfidence(plateText, hasImage);
      const status  = getPlateStatus(plateText);
      const vtype   = randomVehicleType();
      const owner   = randomOwner();
      const district = getDistrictInfo(plate.distCode, plate.stateCode);
      const year    = getYearRange();
      const now     = new Date();

      // Simulate network delay (600–1800ms)
      const delay = 600 + Math.random() * 1200;

      setTimeout(() => {
        resolve({
          plate:     plate.formatted,
          plateRaw:  plate.raw,
          state:     plate.state,
          stateCode: plate.stateCode,
          district,
          vehicleType: vtype,
          owner,
          registrationYear: year,
          confidence: conf,
          status,        // 'clear' | 'flagged' | 'expired' | 'stolen'
          valid:     isValidPlateFormat(plateText),
          timestamp: now.toLocaleTimeString('en-IN', {hour:'2-digit',minute:'2-digit',second:'2-digit'}),
          date:      now.toLocaleDateString('en-IN', {day:'2-digit',month:'short',year:'numeric'}),
          imageUsed: hasImage
        });
      }, delay);
    });
  }

  /**
   * Get a list of processing step messages for animation
   */
  function getProcSteps() { return [...PROC_STEPS]; }

  /**
   * OCR simulation on image (returns a sample plate)
   */
  function mockImageOCR() {
    return ANPR_DATA.samplePlates[
      Math.floor(Math.random() * ANPR_DATA.samplePlates.length)
    ];
  }

  return { recognise, getProcSteps, mockImageOCR };
})();
