package me.x7.rune.player;

import com.github.retrooper.packetevents.protocol.player.DiggingAction;
import com.github.retrooper.packetevents.util.Vector3i;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientPlayerInput;
import me.x7.rune.entity.Flags;

import java.util.EnumSet;
import java.util.HashSet;
import java.util.Set;

public class Actions {

    private static final int SLOTS = 9;
    private static final int SETTLE_TICKS = 100;

    private static final Set<DiggingAction> MOVES_ITEMS = EnumSet.of(DiggingAction.SWAP_ITEM_WITH_OFFHAND, DiggingAction.DROP_ITEM, DiggingAction.DROP_ITEM_STACK);

    private final Movement movement;
    private final Set<Integer> heldSlots = new HashSet<>();
    private boolean sprinting;
    private boolean sneaking;
    private boolean gliding;
    private boolean swimming;
    private boolean usingItem;
    private Vector3i digging;
    private WrapperPlayClientPlayerInput input;
    private int slot;
    private int slotTick;
    private int lastRearrange = -SETTLE_TICKS;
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
            return;
        }

        if(MOVES_ITEMS.contains(action)) {
            onRearrange();
        }
    }

    public static boolean isSlot(int slot) {
        return slot >= 0 && slot < SLOTS;
    }

    public void setSlot(int slot) {
        if(!isSlot(slot)) {
            return;
        }

        if(slotTick != movement.getTick()) {
            heldSlots.clear();
        }

        heldSlots.add(this.slot);
        usingItem = usingItem && slot == this.slot;
        slotTick = movement.getTick();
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

    public Set<Integer> getSlotsThisTick() {
        Set<Integer> ret = new HashSet<>();
        if(slotTick == movement.getTick()) {
            ret.addAll(heldSlots);
        }

        ret.add(slot);

        return ret;
    }

    public void onRearrange() {
        lastRearrange = movement.getPace();
    }

    public boolean hasRearranged() {
        return movement.getPace() - lastRearrange < SETTLE_TICKS;
    }

    public int getTicksSinceSwing() {
        return movement.getTick() - lastSwing;
    }

    public int getTicksSinceAttack() {
        return movement.getTick() - lastAttack;
    }
}
