package me.x7.rune.player;

import com.github.retrooper.packetevents.protocol.player.DiggingAction;
import com.github.retrooper.packetevents.util.Vector3i;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientPlayerInput;
import me.x7.rune.entity.Flags;

public class Actions {

    private static final int SLOTS = 9;

    private final Movement movement;
    private boolean sprinting;
    private boolean sneaking;
    private boolean gliding;
    private boolean swimming;
    private boolean usingItem;
    private Vector3i digging;
    private WrapperPlayClientPlayerInput input;
    private int slot;
    private int lastSwing;
    private int lastAttack;

    Actions(Movement movement) {
        this.movement = movement;
    }

    public void setSprinting(boolean sprinting) {
        this.sprinting = sprinting;
    }

    public void setSneaking(boolean sneaking) {
        this.sneaking = sneaking;
    }

    public void setInput(WrapperPlayClientPlayerInput input) {
        this.input = input;
        sneaking = input.isShift();
    }

    public void startGliding() {
        gliding = true;
    }

    public void onFlags(Flags flags) {
        gliding = flags.isGliding();
        swimming = flags.isSwimming();
    }

    public void setUsingItem(boolean usingItem) {
        this.usingItem = usingItem;
    }

    public void onDig(DiggingAction action, Vector3i place) {
        if(action == DiggingAction.START_DIGGING) {
            digging = place;
            return;
        }

        if(action == DiggingAction.CANCELLED_DIGGING || action == DiggingAction.FINISHED_DIGGING) {
            digging = null;
            return;
        }

        if(action == DiggingAction.RELEASE_USE_ITEM) {
            usingItem = false;
        }
    }

    public static boolean isSlot(int slot) {
        return slot >= 0 && slot < SLOTS;
    }

    public void setSlot(int slot) {
        if(!isSlot(slot)) {
            return;
        }

        usingItem = usingItem && slot == this.slot;
        this.slot = slot;
    }

    public void onSwing() {
        lastSwing = movement.getTick();
    }

    public void onAttack() {
        lastAttack = movement.getTick();
    }

    public void onRespawn() {
        sprinting = false;
        sneaking = false;
        gliding = false;
        swimming = false;
        usingItem = false;
        digging = null;
    }

    public boolean isSprinting() {
        return sprinting;
    }

    public boolean isSneaking() {
        return sneaking;
    }

    public boolean isGliding() {
        return gliding;
    }

    public boolean isSwimming() {
        return swimming;
    }

    public boolean isUsingItem() {
        return usingItem;
    }

    public Vector3i getDigging() {
        return digging;
    }

    public WrapperPlayClientPlayerInput getInput() {
        return input;
    }

    public int getSlot() {
        return slot;
    }

    public int getTicksSinceSwing() {
        return movement.getTick() - lastSwing;
    }

    public int getTicksSinceAttack() {
        return movement.getTick() - lastAttack;
    }
}
