// =============================================
// ANPR SYSTEM — DATABASE / DATA LAYER
// =============================================

const ANPR_DATA = {

  // Indian state/UT registration codes
  stateCodes: {
    'AN':'Andaman & Nicobar','AP':'Andhra Pradesh','AR':'Arunachal Pradesh',
    'AS':'Assam','BR':'Bihar','CG':'Chhattisgarh','CH':'Chandigarh',
    'DD':'Daman & Diu','DL':'Delhi','DN':'Dadra & Nagar Haveli',
    'GA':'Goa','GJ':'Gujarat','HP':'Himachal Pradesh','HR':'Haryana',
    'JH':'Jharkhand','JK':'Jammu & Kashmir','KA':'Karnataka','KL':'Kerala',
    'LA':'Ladakh','LD':'Lakshadweep','MH':'Maharashtra','ML':'Meghalaya',
    'MN':'Manipur','MP':'Madhya Pradesh','MZ':'Mizoram','NL':'Nagaland',
    'OR':'Odisha','PB':'Punjab','PY':'Puducherry','RJ':'Rajasthan',
    'SK':'Sikkim','TN':'Tamil Nadu','TS':'Telangana','TR':'Tripura',
    'UK':'Uttarakhand','UP':'Uttar Pradesh','WB':'West Bengal'
  },

  // Blacklisted / flagged plates
  flaggedPlates: [
    'MH01AB1234','DL3CAF1111','KA05MG7890','TN09XX0001',
    'UP16BT4567','WB24CD8899','RJ14ZZ9999','GJ01MH3344'
  ],

  // Expired registration (mock)
  expiredPlates: [
    'UP16BT9999','RJ14DC5555','HR26AB0001','MP09XY7654'
  ],

  // Stolen vehicles
  stolenPlates: [
    'DL3CAF1111','TN09XX0001'
  ],

  // Mock vehicle type distribution
  vehicleTypes: ['Sedan','SUV','Hatchback','Motorcycle','Truck','Van','Bus','Auto-Rickshaw'],

  // Mock owners (for demo)
  mockOwners: [
    'Rajesh Kumar','Priya Sharma','Amit Patel','Sneha Singh',
    'Vikram Nair','Anita Desai','Rohit Gupta','Meera Joshi',
    'Suresh Rao','Kavita Mehta'
  ],

  // Sample plates for demo
  samplePlates: [
    'MH 12 CD 3456','DL 8C AB 1234','KA 03 MG 7654',
    'TN 09 AX 2233','UP 16 BT 9999','GJ 01 ZZ 0001',
    'RJ 14 AB 1111','WB 24 CD 5678','PB 10 XY 9000',
    'KL 07 BA 4321'
  ]
};

/**
 * Normalise plate string — remove spaces, uppercase
 */
function normalisePlate(plate) {
  return plate.replace(/\s+/g, '').toUpperCase();
}

/**
 * Parse plate components
 */
function parsePlate(plate) {
  const raw = normalisePlate(plate);
  const stateCode = raw.slice(0, 2);
  const distCode  = raw.slice(2, 4);
  const series    = raw.slice(4, raw.length - 4);
  const number    = raw.slice(-4);

  return {
    raw,
    stateCode,
    distCode,
    series,
    number,
    state: ANPR_DATA.stateCodes[stateCode] || 'Unknown State',
    formatted: plate.trim().toUpperCase()
  };
}

/**
 * Validate Indian plate format loosely
 */
function isValidPlateFormat(plate) {
  const raw = normalisePlate(plate);
  // Format: 2 letters + 2 digits + 1-3 letters/digits + 4 digits
  return /^[A-Z]{2}\d{2}[A-Z0-9]{1,3}\d{4}$/.test(raw);
}

/**
 * Get plate status
 */
function getPlateStatus(plate) {
  const raw = normalisePlate(plate);
  if (ANPR_DATA.stolenPlates.includes(raw))  return 'stolen';
  if (ANPR_DATA.flaggedPlates.includes(raw)) return 'flagged';
  if (ANPR_DATA.expiredPlates.includes(raw)) return 'expired';
  return 'clear';
}

/**
 * Random vehicle type
 */
function randomVehicleType() {
  return ANPR_DATA.vehicleTypes[Math.floor(Math.random() * ANPR_DATA.vehicleTypes.length)];
}

/**
 * Random owner
 */
function randomOwner() {
  return ANPR_DATA.mockOwners[Math.floor(Math.random() * ANPR_DATA.mockOwners.length)];
}
