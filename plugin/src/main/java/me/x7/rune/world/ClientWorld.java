package me.x7.rune.world;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.protocol.player.ClientVersion;
import com.github.retrooper.packetevents.protocol.world.chunk.BaseChunk;
import com.github.retrooper.packetevents.protocol.world.states.WrappedBlockState;
import me.x7.rune.player.Position;

import java.util.HashMap;
import java.util.Map;

public class ClientWorld {

    private static final double HALF_WIDTH = 0.3;
    private static final double GROUND_DEPTH = 0.6;

    private static class Column {

        private final BaseChunk[] sections;
        private final int minSection;

        Column(BaseChunk[] sections, int minSection) {
            this.sections = sections;
            this.minSection = minSection;
        }

        private boolean contains(int y) {
            int at = (y >> 4) - minSection;

            return at >= 0 && at < sections.length;
        }

        private int get(int x, int y, int z) {
            BaseChunk section = contains(y) ? sections[(y >> 4) - minSection] : null;

            return section == null ? 0 : section.getBlockId(x & 15, y & 15, z & 15);
        }

        private void set(int x, int y, int z, int block) {
            if(!contains(y)) {
                return;
            }

            int at = (y >> 4) - minSection;
            if(sections[at] == null) {
                sections[at] = Sections.empty();
            }

            sections[at].set(x & 15, y & 15, z & 15, block);
        }
    }

    private final ClientVersion version = PacketEvents.getAPI().getServerManager().getVersion().toClientVersion();
    private final Map<Long, Column> columns = new HashMap<>();
    private volatile int loaded;

    private static long key(int chunkX, int chunkZ) {
        return (long) chunkX << 32 | chunkZ & 0xFFFFFFFFL;
    }

    public void load(int chunkX, int chunkZ, BaseChunk[] sections, int minSection, boolean isFull) {
        Column known = columns.get(key(chunkX, chunkZ));
        if(isFull || known == null) {
            columns.put(key(chunkX, chunkZ), new Column(sections, minSection));
            loaded = columns.size();

            return;
        }

        for(int i = 0; i < sections.length; i++) {
            if(sections[i] != null) {
                known.sections[i] = sections[i];
            }
        }
    }

    public void unload(int chunkX, int chunkZ) {
        columns.remove(key(chunkX, chunkZ));
        loaded = columns.size();
    }

    public void clear() {
        columns.clear();
        loaded = 0;
    }

    public void setBlock(int x, int y, int z, int block) {
        Column column = columns.get(key(x >> 4, z >> 4));
        if(column != null) {
            column.set(x, y, z, block);
        }
    }

    public boolean isLoaded(int x, int z) {
        return columns.containsKey(key(x >> 4, z >> 4));
    }

    public WrappedBlockState getBlock(int x, int y, int z) {
        Column column = columns.get(key(x >> 4, z >> 4));

        return WrappedBlockState.getByGlobalId(version, column == null ? 0 : column.get(x, y, z), false);
    }

    public boolean isStandingOn(Position position) {
        int bottom = floor(position.y - GROUND_DEPTH);
        int top = floor(position.y);
        for(int x = floor(position.x - HALF_WIDTH); x <= floor(position.x + HALF_WIDTH); x++) {
            for(int z = floor(position.z - HALF_WIDTH); z <= floor(position.z + HALF_WIDTH); z++) {
                if(hasSolid(x, z, bottom, top)) {
                    return true;
                }
            }
        }

        return false;
    }

    private boolean hasSolid(int x, int z, int bottom, int top) {
        for(int y = bottom; y <= top; y++) {
            if(getBlock(x, y, z).getType().isSolid()) {
                return true;
            }
        }

        return false;
    }

    private static int floor(double value) {
        return (int) Math.floor(value);
    }

    public int getLoaded() {
        return loaded;
    }
}
