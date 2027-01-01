package me.x7.rune.player;

import com.github.retrooper.packetevents.util.Vector3d;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;

class Seat {

    final int vehicle;
    private final Location base;
    private final double x;
    private final double y;
    private final double z;

    Seat(Player rider, Entity vehicle) {
        Location place = rider.getLocation();
        this.vehicle = vehicle.getEntityId();
        base = vehicle.getLocation();
        x = place.getX() - base.getX();
        y = place.getY() - base.getY();
        z = place.getZ() - base.getZ();
    }

    boolean isInsideVehicle() {
        return x == 0 && y == 0 && z == 0;
    }

    boolean isSameRide(Seat other) {
        return other != null && vehicle == other.vehicle;
    }

    boolean hasSameBase(Seat other) {
        return isSameRide(other) && base.equals(other.base);
    }

    float getYaw() {
        return base.getYaw();
    }

    Vector3d at(Vector3d place, float yaw) {
        double turn = Math.toRadians(yaw - base.getYaw());
        double cos = Math.cos(turn);
        double sin = Math.sin(turn);

        return new Vector3d(place.x + x * cos - z * sin, place.y + y, place.z + z * cos + x * sin);
    }
}
