package me.x7.rune.entity;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.manager.server.ServerVersion;
import com.github.retrooper.packetevents.protocol.entity.data.EntityData;

import java.util.List;

public class Flags {

    private static final int SNEAKING = 0x02;
    private static final int SPRINTING = 0x08;
    private static final int USING_OR_SWIMMING = 0x10;
    private static final int GLIDING = 0x80;
    private static final int HAND_ACTIVE = 0x01;

    private final int bits;

    private Flags(int bits) {
        this.bits = bits;
    }

    private static ServerVersion version() {
        return PacketEvents.getAPI().getServerManager().getVersion();
    }

    private static Integer bits(List<EntityData<?>> data, int index) {
        for(EntityData<?> entry : data) {
            if(entry.getIndex() == index && entry.getValue() instanceof Byte) {
                return (int) (Byte) entry.getValue();
            }
        }

        return null;
    }

    public static Flags read(List<EntityData<?>> data) {
        Integer bits = bits(data, 0);

        return bits == null ? null : new Flags(bits);
    }

    private static int handIndex() {
        if(version().isNewerThanOrEquals(ServerVersion.V_1_17)) {
            return 8;
        }

        if(version().isNewerThanOrEquals(ServerVersion.V_1_14)) {
            return 7;
        }

        return version().isNewerThanOrEquals(ServerVersion.V_1_10) ? 6 : 5;
    }

    public static Boolean readUsingItem(List<EntityData<?>> data) {
        boolean isOld = version().isOlderThan(ServerVersion.V_1_9);
        Integer bits = bits(data, isOld ? 0 : handIndex());

        return bits == null ? null : (bits & (isOld ? USING_OR_SWIMMING : HAND_ACTIVE)) != 0;
    }

    public boolean isSneaking() {
        return (bits & SNEAKING) != 0;
    }

    public boolean isSprinting() {
        return (bits & SPRINTING) != 0;
    }

    public boolean isSwimming() {
        return (bits & USING_OR_SWIMMING) != 0 && version().isNewerThanOrEquals(ServerVersion.V_1_13);
    }

    public boolean isGliding() {
        return (bits & GLIDING) != 0 && version().isNewerThanOrEquals(ServerVersion.V_1_9);
    }
}
