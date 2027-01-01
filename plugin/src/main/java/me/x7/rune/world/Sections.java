package me.x7.rune.world;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.manager.server.ServerVersion;
import com.github.retrooper.packetevents.protocol.world.chunk.BaseChunk;
import com.github.retrooper.packetevents.protocol.world.chunk.impl.v1_16.Chunk_v1_9;
import com.github.retrooper.packetevents.protocol.world.chunk.impl.v1_8.Chunk_v1_8;
import com.github.retrooper.packetevents.protocol.world.chunk.palette.DataPalette;
import com.github.retrooper.packetevents.protocol.world.chunk.palette.ListPalette;
import com.github.retrooper.packetevents.protocol.world.chunk.palette.PaletteType;
import com.github.retrooper.packetevents.protocol.world.chunk.storage.LegacyFlexibleStorage;

public final class Sections {

    private static final int START_BITS = 4;
    private static final int SIZE = 4096;
    private static final int AIR = 0;

    private Sections() {
    }

    public static BaseChunk[] shrink(BaseChunk[] sections) {
        BaseChunk[] ret = new BaseChunk[sections.length];
        for(int i = 0; i < sections.length; i++) {
            ret[i] = shrink(sections[i]);
        }

        return ret;
    }

    private static BaseChunk shrink(BaseChunk section) {
        if(section instanceof Chunk_v1_8) {
            return pack((Chunk_v1_8) section);
        }

        if(section instanceof Chunk_v1_9) {
            ((Chunk_v1_9) section).setSkyLight(null);
            ((Chunk_v1_9) section).setBlockLight(null);
        }

        return section;
    }

    static BaseChunk empty() {
        boolean isLegacy = PacketEvents.getAPI().getServerManager().getVersion().isOlderThan(ServerVersion.V_1_9);
        BaseChunk ret = isLegacy ? new Chunk_v1_9(0, legacyPalette()) : BaseChunk.create();
        ret.set(0, 0, 0, AIR);

        return ret;
    }

    private static DataPalette legacyPalette() {
        DataPalette ret = new DataPalette(new ListPalette(START_BITS), new LegacyFlexibleStorage(START_BITS, SIZE), PaletteType.CHUNK);
        ret.set(0, 0, 0, AIR);

        return ret;
    }

    private static BaseChunk pack(Chunk_v1_8 section) {
        DataPalette palette = legacyPalette();
        int count = 0;
        short[] blocks = section.getBlocks().getData();
        for(int i = 0; i < SIZE; i++) {
            int block = blocks[i] & 0xFFFF;
            if(block != AIR) {
                palette.set(i & 15, i >> 8, i >> 4 & 15, block);
                count++;
            }
        }

        return new Chunk_v1_9(count, palette);
    }
}
