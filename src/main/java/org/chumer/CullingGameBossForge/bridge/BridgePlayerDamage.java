package org.chumer.CullingGameBossForge.bridge;

public class BridgePlayerDamage {
    public String uuid;
    public String name;
    public float damage;
    public int rank;

    public BridgePlayerDamage(String uuid, String name, float damage, int rank) {
        this.uuid = uuid;
        this.name = name;
        this.damage = damage;
        this.rank = rank;
    }
}