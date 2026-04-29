package org.chumer.CullingGameBossForge.bridge;

public class BridgeEvent {
    public String id;
    public String type;
    public String bossId;
    public String bossName;
    public long createdAt;

    public BridgeEvent(String id, String type, String bossId, String bossName, long createdAt) {
        this.id = id;
        this.type = type;
        this.bossId = bossId;
        this.bossName = bossName;
        this.createdAt = createdAt;
    }
}