package com.anpr.service;

import com.anpr.model.PlateRecord;
import java.util.*;
import java.util.regex.Pattern;

/**
 * RecognitionService
 * Core ANPR business logic:
 *  - Parse and validate Indian plate format
 *  - Determine state & district from code
 *  - Check against flagged/expired/stolen databases
 *  - Calculate confidence score
 *  - Return a complete PlateRecord
 */
public class RecognitionService {

    // ── Indian state registration codes ───────────────────────────────────
    private static final Map<String, String> STATE_CODES = new LinkedHashMap<>();
    static {
        STATE_CODES.put("AN","Andaman & Nicobar"); STATE_CODES.put("AP","Andhra Pradesh");
        STATE_CODES.put("AR","Arunachal Pradesh");  STATE_CODES.put("AS","Assam");
        STATE_CODES.put("BR","Bihar");               STATE_CODES.put("CG","Chhattisgarh");
        STATE_CODES.put("CH","Chandigarh");          STATE_CODES.put("DD","Daman & Diu");
        STATE_CODES.put("DL","Delhi");               STATE_CODES.put("DN","Dadra & Nagar Haveli");
        STATE_CODES.put("GA","Goa");                 STATE_CODES.put("GJ","Gujarat");
        STATE_CODES.put("HP","Himachal Pradesh");    STATE_CODES.put("HR","Haryana");
        STATE_CODES.put("JH","Jharkhand");           STATE_CODES.put("JK","Jammu & Kashmir");
        STATE_CODES.put("KA","Karnataka");            STATE_CODES.put("KL","Kerala");
        STATE_CODES.put("LA","Ladakh");              STATE_CODES.put("LD","Lakshadweep");
        STATE_CODES.put("MH","Maharashtra");          STATE_CODES.put("ML","Meghalaya");
        STATE_CODES.put("MN","Manipur");             STATE_CODES.put("MP","Madhya Pradesh");
        STATE_CODES.put("MZ","Mizoram");             STATE_CODES.put("NL","Nagaland");
        STATE_CODES.put("OR","Odisha");              STATE_CODES.put("PB","Punjab");
        STATE_CODES.put("PY","Puducherry");          STATE_CODES.put("RJ","Rajasthan");
        STATE_CODES.put("SK","Sikkim");              STATE_CODES.put("TN","Tamil Nadu");
        STATE_CODES.put("TS","Telangana");           STATE_CODES.put("TR","Tripura");
        STATE_CODES.put("UK","Uttarakhand");         STATE_CODES.put("UP","Uttar Pradesh");
        STATE_CODES.put("WB","West Bengal");
    }

    // ── Mock databases ────────────────────────────────────────────────────
    private static final Set<String> FLAGGED = new HashSet<>(Arrays.asList(
        "MH01AB1234","DL3CAF1111","KA05MG7890","TN09XX0001",
        "UP16BT4567","WB24CD8899","RJ14ZZ9999","GJ01MH3344"
    ));
    private static final Set<String> EXPIRED = new HashSet<>(Arrays.asList(
        "UP16BT9999","RJ14DC5555","HR26AB0001","MP09XY7654"
    ));
    private static final Set<String> STOLEN = new HashSet<>(Arrays.asList(
        "DL3CAF1111","TN09XX0001"
    ));

    // Indian plate regex: 2 letters + 2 digits + 1-3 alphanumeric + 4 digits
    private static final Pattern PLATE_PATTERN =
        Pattern.compile("^[A-Z]{2}\\d{2}[A-Z0-9]{1,3}\\d{4}$");

    private static final String[] VEHICLE_TYPES =
        {"Sedan","SUV","Hatchback","Motorcycle","Truck","Van","Bus","Auto-Rickshaw"};

    private static final String[] OWNERS = {
        "Rajesh Kumar","Priya Sharma","Amit Patel","Sneha Singh",
        "Vikram Nair","Anita Desai","Rohit Gupta","Meera Joshi",
        "Suresh Rao","Kavita Mehta","Deepak Verma","Nisha Reddy"
    };

    private final Random rng = new Random();

    // ── Public API ────────────────────────────────────────────────────────

    /**
     * Recognise a plate and return a PlateRecord.
     *
     * @param rawPlate  plate string (may contain spaces)
     * @param hasImage  whether image was uploaded (affects confidence)
     */
    public PlateRecord recognise(String rawPlate, boolean hasImage) {
        if (rawPlate == null || rawPlate.trim().isEmpty()) {
            throw new IllegalArgumentException("Plate number must not be empty.");
        }

        String normalised = normalisePlate(rawPlate);
        boolean valid     = isValidFormat(normalised);

        String stateCode  = normalised.length() >= 2 ? normalised.substring(0, 2) : "??";
        String distCode   = normalised.length() >= 4 ? normalised.substring(2, 4) : "??";
        String stateName  = STATE_CODES.getOrDefault(stateCode, "Unknown State");
        String district   = resolveDistrict(stateCode, distCode);
        String status     = resolveStatus(normalised);
        int    confidence = calcConfidence(valid, hasImage);
        String vtype      = VEHICLE_TYPES[rng.nextInt(VEHICLE_TYPES.length)];
        String owner      = OWNERS[rng.nextInt(OWNERS.length)];

        return new PlateRecord(
            formatPlate(normalised),
            stateCode, stateName, district,
            vtype, owner,
            confidence, status, valid
        );
    }

    /** Validate only format without creating a full record. */
    public boolean isValidFormat(String plate) {
        return PLATE_PATTERN.matcher(normalisePlate(plate)).matches();
    }

    // ── Private helpers ───────────────────────────────────────────────────

    private String normalisePlate(String plate) {
        return plate.replaceAll("\\s+", "").toUpperCase();
    }

    /** Format as: XX 00 XX 0000 */
    private String formatPlate(String raw) {
        if (raw.length() < 8) return raw;
        // e.g. MH12CD3456 → MH 12 CD 3456
        int len = raw.length();
        String part4 = raw.substring(len - 4);
        String mid   = raw.substring(4, len - 4);
        String pref  = raw.substring(0, 4);
        return pref.substring(0,2) + " " + pref.substring(2,4)
             + " " + mid + " " + part4;
    }

    private String resolveStatus(String normalised) {
        if (STOLEN.contains(normalised))  return "stolen";
        if (FLAGGED.contains(normalised)) return "flagged";
        if (EXPIRED.contains(normalised)) return "expired";
        return "clear";
    }

    private int calcConfidence(boolean validFormat, boolean hasImage) {
        int base  = validFormat ? 82 : 58;
        int bonus = hasImage    ? 8  : 0;
        int noise = rng.nextInt(12) - 4;
        return Math.min(99, Math.max(45, base + bonus + noise));
    }

    private String resolveDistrict(String state, String distCode) {
        Map<String, Map<String, String>> districtMap = new HashMap<>();

        Map<String,String> mh = new HashMap<>();
        mh.put("01","Mumbai Central"); mh.put("02","Mumbai West");
        mh.put("12","Pune"); mh.put("14","Nashik"); mh.put("43","Thane");
        districtMap.put("MH", mh);

        Map<String,String> dl = new HashMap<>();
        dl.put("01","North Delhi"); dl.put("02","South Delhi");
        dl.put("08","East Delhi"); dl.put("3C","Central Delhi");
        districtMap.put("DL", dl);

        Map<String,String> ka = new HashMap<>();
        ka.put("01","Bengaluru Central"); ka.put("03","Bengaluru West");
        ka.put("05","Mysuru"); ka.put("09","Mangaluru");
        districtMap.put("KA", ka);

        Map<String,String> gj = new HashMap<>();
        gj.put("01","Ahmedabad"); gj.put("05","Surat"); gj.put("07","Vadodara");
        districtMap.put("GJ", gj);

        Map<String,String> tn = new HashMap<>();
        tn.put("01","Chennai North"); tn.put("09","Coimbatore"); tn.put("11","Madurai");
        districtMap.put("TN", tn);

        Map<String,String> up = new HashMap<>();
        up.put("14","Lucknow"); up.put("16","Kanpur"); up.put("32","Agra");
        districtMap.put("UP", up);

        Map<String, String> stateDistricts = districtMap.get(state);
        if (stateDistricts != null && stateDistricts.containsKey(distCode)) {
            return stateDistricts.get(distCode);
        }
        return "District " + distCode;
    }
}
