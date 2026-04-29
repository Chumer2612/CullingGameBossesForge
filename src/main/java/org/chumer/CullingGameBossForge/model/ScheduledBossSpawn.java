package org.chumer.CullingGameBossForge.model;

public class ScheduledBossSpawn {

    private String id;
    private String bossEntityId;
    private String worldId;
    private double x;
    private double y;
    private double z;
    private long spawnAt;
    private boolean enabled = true;
    private String createdBy;

    public ScheduledBossSpawn() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getBossEntityId() {
        return bossEntityId;
    }

    public void setBossEntityId(String bossEntityId) {
        this.bossEntityId = bossEntityId;
    }

    public String getWorldId() {
        return worldId;
    }

    public void setWorldId(String worldId) {
        this.worldId = worldId;
    }

    public double getX() {
        return x;
    }

    public void setX(double x) {
        this.x = x;
    }

    public double getY() {
        return y;
    }

    public void setY(double y) {
        this.y = y;
    }

    public double getZ() {
        return z;
    }

    public void setZ(double z) {
        this.z = z;
    }

    public long getSpawnAt() {
        return spawnAt;
    }

    public void setSpawnAt(long spawnAt) {
        this.spawnAt = spawnAt;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }
}