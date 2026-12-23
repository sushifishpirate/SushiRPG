package com.sushifishpirate.sushirpg.mana;

/**
 * Stores current mana, max mana, and regeneration rate for a player.
 */
public class PlayerManaData {

    private float currentMana;
    private float maxMana;
    private float regenPerSecond;

    public PlayerManaData(float currentMana, float maxMana, float regenPerSecond) {
        this.currentMana = currentMana;
        this.maxMana = maxMana;
        this.regenPerSecond = regenPerSecond;
    }

    /**
     * Ticks mana regeneration every server tick (1/20th second).
     * @return true if mana changed and needs immediate update
     */
    public boolean tick() {
        if (currentMana < maxMana) {
            float before = currentMana;
            currentMana = Math.min(maxMana, currentMana + (regenPerSecond / 20.0f));
            return (int) before != (int) currentMana;
        }
        return false;
    }

    public boolean consume(float amount) {
        if (currentMana >= amount) {
            currentMana -= amount;
            return true;
        }
        return false;
    }

    public void restore(float amount) {
        currentMana = Math.min(maxMana, currentMana + amount);
    }

    public float getCurrentMana() {
        return currentMana;
    }

    public void setCurrentMana(float currentMana) {
        this.currentMana = Math.max(0f, Math.min(maxMana, currentMana));
    }

    public float getMaxMana() {
        return maxMana;
    }

    public void setMaxMana(float maxMana) {
        this.maxMana = Math.max(1f, maxMana);
        this.currentMana = Math.min(this.currentMana, this.maxMana);
    }

    public float getRegenPerSecond() {
        return regenPerSecond;
    }

    public void setRegenPerSecond(float regenPerSecond) {
        this.regenPerSecond = regenPerSecond;
    }
}
