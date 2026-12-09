package com.example.travelplanner.entity;
import java.time.Instant;
import java.util.UUID;
/** JSON 저장소에서 사용하는 여행 일정입니다. */
public class SavedPlan {
    private final UUID id;
    private String destination;
    private String payload;
    private Instant updatedAt;
    public SavedPlan(UUID id) { this.id = id; }
    public SavedPlan(UUID id, String destination, String payload, Instant updatedAt) {
        this.id = id; this.destination = destination; this.payload = payload; this.updatedAt = updatedAt;
    }
    public void update(String destination, String payload) {
        this.destination = destination; this.payload = payload; this.updatedAt = Instant.now();
    }
    public UUID id() { return id; }
    public String destination() { return destination; }
    public String payload() { return payload; }
    public Instant updatedAt() { return updatedAt; }
}
