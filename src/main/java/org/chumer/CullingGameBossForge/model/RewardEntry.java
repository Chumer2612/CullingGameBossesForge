package org.chumer.CullingGameBossForge.model;

public class RewardEntry {

    private String itemId;
    private int amount;

    public RewardEntry() {
    }

    public RewardEntry(String itemId, int amount) {
        this.itemId = itemId;
        this.amount = amount;
    }

    public String getItemId() {
        return itemId;
    }

    public void setItemId(String itemId) {
        this.itemId = itemId;
    }

    public int getAmount() {
        return amount;
    }

    public void setAmount(int amount) {
        this.amount = amount;
    }
}