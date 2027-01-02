package me.x7.rune.check.combat;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.manager.server.ServerVersion;
import com.github.retrooper.packetevents.protocol.component.ComponentTypes;
import com.github.retrooper.packetevents.util.Vector3d;
import io.github.retrooper.packetevents.util.SpigotConversionUtil;
import me.x7.rune.entity.Area;
import me.x7.rune.entity.TrackedEntity;
import me.x7.rune.player.Position;
import me.x7.rune.player.RunePlayer;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Stream;

class Hit {

    private static final double HALF_WIDTH = 0.3;
    private static final double HEIGHT = 1.8;
    private static final double OLD_BORDER = 0.1;
    private static final double SLACK = 0.07;
    private static final double TRANSLATED_SLACK = 0.07;
    private static final double[] OLD_EYES = {1.62, 1.54};
    private static final double[] EYES = {1.62, 1.54, 1.27, 0.4};
    private static final float TO_RADIANS = (float) Math.PI / 180;

    private final RunePlayer player;
    private final Position from;
    private final float yawBefore;
    private final Area box;
    private final double limit;
    private final Set<Integer> slots;
    private final boolean hasRearranged;

    private Hit(RunePlayer player, TrackedEntity target) {
        this.player = player;
        from = player.movement().getPosition();
        yawBefore = player.hasOldCombat() ? player.movement().getLastTickYaw() : from.yaw;
        double scale = Math.max(1, target.getScale());
        double border = getBorder(player);
        box = target.getArea().grow(HALF_WIDTH * scale + border, border, HEIGHT * scale + border);
        limit = player.body().getReach();
        slots = player.actions().getSlotsThisTick();
        hasRearranged = player.actions().hasRearranged();
    }

    static Hit read(RunePlayer player, TrackedEntity target) {
        if(target == null || !target.isPlayer() || !player.movement().isExact() || !player.body().hasNormalReach()) {
            return null;
        }

        boolean isRiding = player.ride().isRiding() || player.entities().isRiding(player.getEntityId()) || player.entities().isRiding(target.getId());

        return isRiding ? null : new Hit(player, target);
    }

    private static double getBorder(RunePlayer player) {
        boolean isOldServer = version().isOlderThan(ServerVersion.V_1_9);
        double slack = player.hasOldCombat() == isOldServer ? SLACK : SLACK + TRANSLATED_SLACK;

        return player.hasOldCombat() ? OLD_BORDER + slack : slack;
    }

    private static ServerVersion version() {
        return PacketEvents.getAPI().getServerManager().getVersion();
    }

    private double[] getEyes() {
        return player.hasOldCombat() ? OLD_EYES : EYES;
    }

    double getLimit() {
        return limit;
    }

    double getDistance() {
        double[] eyes = getEyes();
        double high = eyes[0] * Math.max(1, player.body().getScale().getHighest());

        return box.getDistance(from.x, from.y + eyes[eyes.length - 1], from.y + high, from.z);
    }

    double getAim(Position after) {
        double ret = Double.POSITIVE_INFINITY;
        for(float yaw : new float[] {yawBefore, from.yaw, after.yaw}) {
            ret = Math.min(ret, Math.min(getAim(yaw, from.pitch), getAim(yaw, after.pitch)));
        }

        return ret;
    }

    private double getAim(float yaw, float pitch) {
        Vector3d look = getLook(yaw, pitch);
        double ret = getAim(look, 1);
        for(double scale : player.body().getScale().getAll()) {
            ret = Math.min(ret, getAim(look, scale));
        }

        return ret;
    }

    private double getAim(Vector3d look, double scale) {
        double ret = Double.POSITIVE_INFINITY;
        for(double eye : getEyes()) {
            ret = Math.min(ret, box.getEntry(new Vector3d(from.x, from.y + eye * scale, from.z), look));
        }

        return ret;
    }

    private static Vector3d getLook(float yaw, float pitch) {
        double turn = yaw * TO_RADIANS;
        double tilt = pitch * TO_RADIANS;

        return new Vector3d(-Math.sin(turn) * Math.cos(tilt), -Math.sin(tilt), Math.cos(turn) * Math.cos(tilt));
    }

    boolean hasOwnRange() {
        Player bukkit = player.getPlayer();
        if(bukkit == null || version().isOlderThan(ServerVersion.V_1_21_11)) {
            return false;
        }

        Stream<ItemStack> items = hasRearranged
                ? Arrays.stream(bukkit.getInventory().getContents())
                : slots.stream().map(bukkit.getInventory()::getItem);

        return items.anyMatch(Hit::hasOwnRange);
    }

    private static boolean hasOwnRange(ItemStack item) {
        return item != null && SpigotConversionUtil.fromBukkitItemStack(item).getComponent(ComponentTypes.ATTACK_RANGE).isPresent();
    }
}
