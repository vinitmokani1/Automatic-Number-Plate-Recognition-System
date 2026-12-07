package com.anpr.repository;

import com.anpr.model.PlateRecord;
import java.util.*;
import java.util.stream.Collectors;

/**
 * PlateRepository — in-memory store for PlateRecord entries.
 * In a production system this would connect to a database
 * (MySQL / PostgreSQL) via JDBC or JPA.
 */
public class PlateRepository {

    private final List<PlateRecord> store = new ArrayList<>();

    // ── CRUD ──────────────────────────────────────────────────────────────

    /** Save a new record. Returns the saved record. */
    public PlateRecord save(PlateRecord record) {
        store.add(0, record);   // newest first
        return record;
    }

    /** Find all records. */
    public List<PlateRecord> findAll() {
        return Collections.unmodifiableList(store);
    }

    /** Find by plate number (partial or full match, case-insensitive). */
    public List<PlateRecord> findByPlate(String query) {
        String q = query.replaceAll("\\s+","").toUpperCase();
        return store.stream()
            .filter(r -> r.getPlateNumber().replace(" ","").contains(q))
            .collect(Collectors.toList());
    }

    /** Find by status. */
    public List<PlateRecord> findByStatus(String status) {
        return store.stream()
            .filter(r -> r.getStatus().equalsIgnoreCase(status))
            .collect(Collectors.toList());
    }

    /** Count all records. */
    public int count() { return store.size(); }

    /** Count by status. */
    public long countByStatus(String status) {
        return store.stream()
            .filter(r -> r.getStatus().equalsIgnoreCase(status))
            .count();
    }

    /** Remove all records. */
    public void clear() { store.clear(); }

    /** Remove by id. Returns true if found and removed. */
    public boolean deleteById(long id) {
        return store.removeIf(r -> r.getId() == id);
    }

    // ── Export ────────────────────────────────────────────────────────────

    /** Export all records as JSON array string. */
    public String toJson() {
        String records = store.stream()
            .map(PlateRecord::toJson)
            .collect(Collectors.joining(",\n  "));
        return "[\n  " + records + "\n]";
    }

    /** Export all records as CSV string. */
    public String toCsv() {
        StringBuilder sb = new StringBuilder();
        sb.append("ID,Plate Number,State Code,State Name,District,Vehicle Type,Owner,Confidence,Status,Valid Format,Scanned At\r\n");
        for (PlateRecord r : store) {
            sb.append(String.join(",",
                String.valueOf(r.getId()),
                quote(r.getPlateNumber()),
                quote(r.getStateCode()),
                quote(r.getStateName()),
                quote(r.getDistrict()),
                quote(r.getVehicleType()),
                quote(r.getOwnerName()),
                r.getConfidence() + "%",
                quote(r.getStatus()),
                String.valueOf(r.isValidFormat()),
                quote(r.getScannedAtFormatted())
            )).append("\r\n");
        }
        return sb.toString();
    }

    private String quote(String s) {
        if (s == null) return "\"\"";
        return "\"" + s.replace("\"","\"\"") + "\"";
    }
}
