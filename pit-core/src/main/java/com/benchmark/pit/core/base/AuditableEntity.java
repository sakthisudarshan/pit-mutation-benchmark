package com.benchmark.pit.core.base;
import java.time.LocalDateTime;
public abstract class AuditableEntity implements Identifiable<Long> {
    private Long id;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String createdBy;
    private String updatedBy;

    protected AuditableEntity() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = this.createdAt;
    }

    @Override public Long getId() { return id; }
    @Override public void setId(Long id) { this.id = id; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) {
        if (createdAt != null) this.createdAt = createdAt;
    }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void touch(String user) {
        if (user == null || user.isBlank()) return;
        this.updatedAt = LocalDateTime.now();
        this.updatedBy = user;
    }
    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }
    public String getUpdatedBy() { return updatedBy; }

    public boolean isStale(int days) {
        if (updatedAt == null || days < 0) return true;
        return updatedAt.isBefore(LocalDateTime.now().minusDays(days));
    }
}
