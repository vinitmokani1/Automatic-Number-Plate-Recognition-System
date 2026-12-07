package com.anpr.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * PlateRecord — represents one recognition event.
 * Stored in memory (or persisted via PlateRepository).
 */
public class PlateRecord {

    private static long idCounter = 1;

    private long   id;
    private String plateNumber;
    private String stateCode;
    private String stateName;
    private String district;
    private String vehicleType;
    private String ownerName;
    private int    confidence;          // 0–100
    private String status;             // clear | flagged | expired | stolen
    private boolean validFormat;
    private LocalDateTime scannedAt;

    // ── Constructors ──────────────────────────

    public PlateRecord() {
        this.id       = idCounter++;
        this.scannedAt = LocalDateTime.now();
    }

    public PlateRecord(String plateNumber, String stateCode, String stateName,
                       String district, String vehicleType, String ownerName,
                       int confidence, String status, boolean validFormat) {
        this();
        this.plateNumber = plateNumber;
        this.stateCode   = stateCode;
        this.stateName   = stateName;
        this.district    = district;
        this.vehicleType = vehicleType;
        this.ownerName   = ownerName;
        this.confidence  = confidence;
        this.status      = status;
        this.validFormat = validFormat;
    }

    // ── Getters & Setters ─────────────────────

    public long   getId()           { return id; }
    public String getPlateNumber()  { return plateNumber; }
    public String getStateCode()    { return stateCode; }
    public String getStateName()    { return stateName; }
    public String getDistrict()     { return district; }
    public String getVehicleType()  { return vehicleType; }
    public String getOwnerName()    { return ownerName; }
    public int    getConfidence()   { return confidence; }
    public String getStatus()       { return status; }
    public boolean isValidFormat()  { return validFormat; }
    public LocalDateTime getScannedAt() { return scannedAt; }

    public void setPlateNumber(String v)  { this.plateNumber = v; }
    public void setStateCode(String v)    { this.stateCode   = v; }
    public void setStateName(String v)    { this.stateName   = v; }
    public void setDistrict(String v)     { this.district    = v; }
    public void setVehicleType(String v)  { this.vehicleType = v; }
    public void setOwnerName(String v)    { this.ownerName   = v; }
    public void setConfidence(int v)      { this.confidence  = v; }
    public void setStatus(String v)       { this.status      = v; }
    public void setValidFormat(boolean v) { this.validFormat  = v; }

    // ── Helpers ──────────────────────────────

    public String getScannedAtFormatted() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm:ss");
        return scannedAt.format(fmt);
    }

    /** Returns simple JSON representation (no external library required). */
    public String toJson() {
        return String.format(
            "{\"id\":%d,\"plateNumber\":\"%s\",\"stateCode\":\"%s\"," +
            "\"stateName\":\"%s\",\"district\":\"%s\",\"vehicleType\":\"%s\"," +
            "\"ownerName\":\"%s\",\"confidence\":%d,\"status\":\"%s\"," +
            "\"validFormat\":%b,\"scannedAt\":\"%s\"}",
            id, esc(plateNumber), esc(stateCode), esc(stateName), esc(district),
            esc(vehicleType), esc(ownerName), confidence, esc(status),
            validFormat, getScannedAtFormatted()
        );
    }

    private String esc(String s) { return s == null ? "" : s.replace("\"","\\\""); }

    @Override
    public String toString() {
        return String.format("PlateRecord[id=%d plate=%s status=%s conf=%d%%]",
            id, plateNumber, status, confidence);
    }
}
