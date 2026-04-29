package org.chumer.CullingGameBossForge.bridge;

import java.util.ArrayList;
import java.util.List;

public class BridgeFightSnapshot {
    public boolean active;
    public String bossId;
    public String bossName;
    public String bossUuid;
    public float health;
    public float maxHealth;
    public long updatedAt;
    public List<BridgePlayerDamage> players = new ArrayList<>();
}