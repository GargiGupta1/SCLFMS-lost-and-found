package com.kiit.sclfms.model;

import java.io.Serializable;

/**
 * Represents a lost or found item reported by a user.
 */
public class Item implements Serializable {

    private static final long serialVersionUID = 1L;
    private static int nextId = 1001;

    public enum Type { LOST, FOUND }
    public enum Status { PENDING, CLAIM_RAISED, VERIFIED, RESOLVED }

    private final int id;
    private Type type;
    private String description;
    private String category;
    private String location;
    private String date;
    private String reportedBy;   // username of the reporter
    private Status status;
    private String claimedBy;    // username of the person who raised a claim (nullable)

    public Item(Type type, String description, String category,
                String location, String date, String reportedBy) {
        this.id = nextId++;
        this.type = type;
        this.description = description;
        this.category = category;
        this.location = location;
        this.date = date;
        this.reportedBy = reportedBy;
        this.status = Status.PENDING;
        this.claimedBy = null;
    }

    public int getId() { return id; }
    public Type getType() { return type; }
    public String getDescription() { return description; }
    public String getCategory() { return category; }
    public String getLocation() { return location; }
    public String getDate() { return date; }
    public String getReportedBy() { return reportedBy; }
    public Status getStatus() { return status; }
    public String getClaimedBy() { return claimedBy; }

    public void setStatus(Status status) { this.status = status; }
    public void setClaimedBy(String claimedBy) { this.claimedBy = claimedBy; }

    @Override
    public String toString() {
        return "#" + id + " [" + type + "] " + description;
    }
}
