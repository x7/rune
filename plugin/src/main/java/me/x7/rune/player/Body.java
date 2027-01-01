package me.x7.rune.player;

import com.github.retrooper.packetevents.protocol.attribute.Attribute;
import com.github.retrooper.packetevents.protocol.player.GameMode;
import com.github.retrooper.packetevents.protocol.potion.PotionType;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerPlayerAbilities;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerUpdateAttributes;

import java.util.HashMap;
import java.util.Map;

public class Body {

    private static final int NONE = -1;

    private final Map<PotionType, Integer> effects = new HashMap<>();
    private final Map<Attribute, Double> attributes = new HashMap<>();
    private GameMode gameMode = GameMode.SURVIVAL;
    private boolean canFly;
    private boolean flying;
    private boolean invulnerable;
    private float flySpeed = 0.05F;
    private float walkSpeed = 0.1F;
    private float health = 20;
    private int food = 20;

    public void setAbilities(WrapperPlayServerPlayerAbilities packet) {
        canFly = packet.isFlightAllowed();
        flying = packet.isFlying();
        invulnerable = packet.isInGodMode();
        flySpeed = packet.getFlySpeed();
        walkSpeed = packet.getFOVModifier();
    }

    public void setEffect(PotionType type, int amplifier) {
        effects.put(type, amplifier);
    }

    public void removeEffect(PotionType type) {
        effects.remove(type);
    }

    public void setAttribute(WrapperPlayServerUpdateAttributes.Property property) {
        attributes.put(property.getAttribute(), property.calcValue());
    }

    public void setVitals(float health, int food) {
        this.health = health;
        this.food = food;
    }

    public void setGameMode(GameMode gameMode) {
        this.gameMode = gameMode;
    }

    public void setFlying(boolean flying) {
        this.flying = flying && canFly;
    }

    public void onRespawn(GameMode gameMode, boolean keepsAttributes) {
        this.gameMode = gameMode;
        effects.clear();
        if(!keepsAttributes) {
            attributes.clear();
        }
    }

    public int getEffect(PotionType type) {
        return effects.getOrDefault(type, NONE);
    }

    public double getAttribute(Attribute attribute) {
        return attributes.getOrDefault(attribute, attribute.getDefaultValue());
    }

    public GameMode getGameMode() {
        return gameMode;
    }

    public boolean canFly() {
        return canFly;
    }

    public boolean isFlying() {
        return flying;
    }

    public boolean isInvulnerable() {
        return invulnerable;
    }

    public float getFlySpeed() {
        return flySpeed;
    }

    public float getWalkSpeed() {
        return walkSpeed;
    }

    public float getHealth() {
        return health;
    }

    public int getFood() {
        return food;
    }
}
