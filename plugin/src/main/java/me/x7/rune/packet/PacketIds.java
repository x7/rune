package me.x7.rune.packet;

import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.protocol.player.ClientVersion;
import com.github.retrooper.packetevents.util.VersionMapper;

import java.lang.reflect.Field;

public final class PacketIds {

    private PacketIds() {
    }

    public static void fixOldVersions() {
        Object mapper = read(PacketType.class, null, "CLIENTBOUND_PLAY_VERSION_MAPPER");
        int[] tables = (int[]) read(VersionMapper.class, mapper, "indexByVersionOrdinal");
        tables[ClientVersion.V_1_9_3.ordinal()] = tables[ClientVersion.V_1_10.ordinal()];
    }

    private static Object read(Class<?> type, Object target, String name) {
        try {
            Field field = type.getDeclaredField(name);
            field.setAccessible(true);

            return field.get(target);
        } catch(ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }
}
