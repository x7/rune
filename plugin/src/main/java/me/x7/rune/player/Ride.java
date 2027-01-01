package me.x7.rune.player;

import com.github.retrooper.packetevents.util.Vector3d;
import me.x7.rune.entity.TrackedEntity;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;

public class Ride {

    private static final int NONE = -1;

    private final RunePlayer player;
    private volatile int vehicle = NONE;
    private volatile boolean steered;
    private Vector3d steeredTo;
    private float steeredYaw;
    private volatile Seat seat;
    private Seat lastSeat;

    Ride(RunePlayer player) {
        this.player = player;
    }

    public void mount(int vehicle) {
        if(this.vehicle == vehicle) {
            return;
        }

        this.vehicle = vehicle;
        steered = false;
        onTick();
    }

    public void leave() {
        vehicle = NONE;
        steered = false;
    }

    public void leave(int vehicle) {
        if(this.vehicle == vehicle) {
            leave();
        }
    }

    public void onSteer(Vector3d place, float yaw) {
        if(isRiding() && Position.isInWorld(place)) {
            steered = true;
            steeredTo = place;
            steeredYaw = yaw;
            follow(place, yaw);
        }
    }

    public void readSeat(Player bukkit) {
        Entity entity = bukkit.getVehicle();
        if(entity == null) {
            return;
        }

        Seat current = new Seat(bukkit, entity);
        if(current.isInsideVehicle()) {
            return;
        }

        boolean isNew = !current.isSameRide(seat);
        boolean isSettled = current.isSameRide(lastSeat);
        boolean isReliable = isNew || !steered || current.hasSameBase(lastSeat);
        lastSeat = current;
        if(!isSettled || !isReliable) {
            return;
        }

        seat = current;
        if(isNew) {
            player.run(this::onTick);
        }
    }

    private void follow(Vector3d place, Float yaw) {
        Seat known = seat;
        if(known == null || known.vehicle != vehicle) {
            player.movement().follow(place);
            return;
        }

        player.movement().follow(known.at(place, yaw == null ? known.getYaw() : yaw));
    }

    void onTick() {
        if(!isRiding()) {
            return;
        }

        if(steered) {
            follow(steeredTo, steeredYaw);
            return;
        }

        TrackedEntity entity = player.entities().get(vehicle);
        if(entity != null) {
            follow(entity.getPosition(), null);
        }
    }

    public int getVehicle() {
        return vehicle;
    }

    public boolean isRiding() {
        return vehicle != NONE;
    }
}
