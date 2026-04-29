package org.chumer.CullingGameBossForge.model;

import org.chumer.CullingGameBossForge.util.BossIdUtils;

import java.util.ArrayList;
import java.util.List;

public class BossDefinition {

    private String entityId;
    private String displayName;
    private String iconItemId;
    private boolean enabled = true;
    private String bossBarColor = "red";
    private List<RewardTierDefinition> rewardTiers = new ArrayList<>();

    public BossDefinition() {
    }

    public String getEntityId() {
        return entityId;
    }

    public void setEntityId(String entityId) {
        this.entityId = entityId;
    }

    public String getDisplayName() {
        return displayName == null || displayName.isBlank() ? BossIdUtils.humanizeEntityId(entityId) : displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public String getIconItemId() {
        return iconItemId;
    }

    public void setIconItemId(String iconItemId) {
        this.iconItemId = iconItemId;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public String getBossBarColor() {
        return bossBarColor;
    }

    public void setBossBarColor(String bossBarColor) {
        this.bossBarColor = bossBarColor;
    }

    public List<RewardTierDefinition> getRewardTiers() {
        return rewardTiers;
    }

    public void setRewardTiers(List<RewardTierDefinition> rewardTiers) {
        this.rewardTiers = rewardTiers;
    }
}
