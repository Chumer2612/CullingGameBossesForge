package org.chumer.CullingGameBossForge.bridge;

import java.util.ArrayList;
import java.util.List;

public class BridgeFightResult {
    public boolean finished;
    public String resultId;
    public String bossId;
    public String bossName;
    public String bossUuid;
    public long endedAt;
    public boolean rewardsClaimed;
    public List<BridgePlayerDamage> top = new ArrayList<>();
}