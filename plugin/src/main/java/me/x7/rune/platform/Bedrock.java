package me.x7.rune.platform;

import io.github.retrooper.packetevents.util.GeyserUtil;
import me.x7.rune.util.Reflect;

import java.util.UUID;

public final class Bedrock {

    private static final Class<?> FLOODGATE = Reflect.type("org.geysermc.floodgate.api.FloodgateApi");

    private Bedrock() {
    }

    public static boolean isBedrock(UUID id) {
        if(id.getMostSignificantBits() == 0) {
            return true;
        }

        if(FLOODGATE != null && (boolean) Reflect.call(Reflect.callStatic(FLOODGATE, "getInstance"), "isFloodgatePlayer", id)) {
            return true;
        }

        return GeyserUtil.isGeyserPlayer(id);
    }
}
