package org.chumer.CullingGameBossForge.model;

import java.util.ArrayList;
import java.util.List;

public class RewardTierDefinition {

    private int minRank;
    private int maxRank;
    private List<RewardEntry> rewards = new ArrayList<>();

    public RewardTierDefinition() {
    }

    public RewardTierDefinition(int minRank, int maxRank) {
        this.minRank = minRank;
        this.maxRank = maxRank;
    }

    public int getMinRank() {
        return minRank;
    }

    public void setMinRank(int minRank) {
        this.minRank = minRank;
    }

    public int getMaxRank() {
        return maxRank;
    }

    public void setMaxRank(int maxRank) {
        this.maxRank = maxRank;
    }

    public List<RewardEntry> getRewards() {
        return rewards;
    }

    public void setRewards(List<RewardEntry> rewards) {
        this.rewards = rewards;
    }

    public boolean matchesRank(int rank) {
        return rank >= minRank && rank <= maxRank;
    }
}