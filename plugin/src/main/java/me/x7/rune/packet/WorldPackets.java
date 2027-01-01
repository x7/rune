package me.x7.rune.packet;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.event.PacketSendEvent;
import com.github.retrooper.packetevents.manager.server.ServerVersion;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.protocol.packettype.PacketTypeCommon;
import com.github.retrooper.packetevents.protocol.world.chunk.BaseChunk;
import com.github.retrooper.packetevents.protocol.world.chunk.Column;
import com.github.retrooper.packetevents.util.Vector3d;
import com.github.retrooper.packetevents.util.Vector3i;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerBlockChange;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerChunkDataBulk;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerExplosion;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerMultiBlockChange;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerUnloadChunk;
import me.x7.rune.player.Knockback;
import me.x7.rune.player.RunePlayer;
import me.x7.rune.world.Sections;

import java.util.Map;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.stream.Stream;

final class WorldPackets {

    private WorldPackets() {
    }

    static void register(Map<PacketTypeCommon, BiConsumer<RunePlayer, PacketSendEvent>> handlers) {
        handlers.put(PacketType.Play.Server.CHUNK_DATA, WorldPackets::onChunk);
        handlers.put(PacketType.Play.Server.MAP_CHUNK_BULK, WorldPackets::onChunks);
        handlers.put(PacketType.Play.Server.UNLOAD_CHUNK, (player, event) -> {
            WrapperPlayServerUnloadChunk packet = new WrapperPlayServerUnloadChunk(event);
            player.transactions().onArrival(() -> player.world().unload(packet.getChunkX(), packet.getChunkZ()));
        });

        handlers.put(PacketType.Play.Server.BLOCK_CHANGE, (player, event) -> {
            WrapperPlayServerBlockChange packet = new WrapperPlayServerBlockChange(event);
            Vector3i place = packet.getBlockPosition();
            player.transactions().onArrival(() -> player.world().setBlock(place.x, place.y, place.z, packet.getBlockId()));
        });
        handlers.put(PacketType.Play.Server.MULTI_BLOCK_CHANGE, WorldPackets::onBlocks);
        handlers.put(PacketType.Play.Server.EXPLOSION, WorldPackets::onExplosion);
    }

    private static int minSection(RunePlayer player) {
        boolean hasDepth = PacketEvents.getAPI().getServerManager().getVersion().isNewerThanOrEquals(ServerVersion.V_1_17);

        return hasDepth ? player.getUser().getMinWorldHeight() >> 4 : 0;
    }

    private static boolean isUnload(Column column) {
        boolean isOld = PacketEvents.getAPI().getServerManager().getVersion().isOlderThan(ServerVersion.V_1_9);

        return isOld && column.isFullChunk() && Stream.of(column.getChunks()).allMatch(Objects::isNull);
    }

    private static void onChunk(RunePlayer player, PacketSendEvent event) {
        Column column = new ChunkPacket(event).getColumn();
        if(isUnload(column)) {
            player.transactions().onArrival(() -> player.world().unload(column.getX(), column.getZ()));
            return;
        }

        load(player, column.getX(), column.getZ(), column.getChunks(), column.isFullChunk());
    }

    private static void onChunks(RunePlayer player, PacketSendEvent event) {
        WrapperPlayServerChunkDataBulk packet = new WrapperPlayServerChunkDataBulk(event);
        for(int i = 0; i < packet.getChunks().length; i++) {
            load(player, packet.getX()[i], packet.getZ()[i], packet.getChunks()[i], true);
        }
    }

    private static void load(RunePlayer player, int x, int z, BaseChunk[] chunks, boolean isFull) {
        BaseChunk[] sections = Sections.shrink(chunks);
        int minSection = minSection(player);
        player.transactions().onArrival(() -> player.world().load(x, z, sections, minSection, isFull));
    }

    private static void onBlocks(RunePlayer player, PacketSendEvent event) {
        WrapperPlayServerMultiBlockChange.EncodedBlock[] blocks = new WrapperPlayServerMultiBlockChange(event).getBlocks();
        player.transactions().onArrival(() -> {
            for(WrapperPlayServerMultiBlockChange.EncodedBlock block : blocks) {
                player.world().setBlock(block.getX(), block.getY(), block.getZ(), block.getBlockId());
            }
        });
    }

    private static void onExplosion(RunePlayer player, PacketSendEvent event) {
        WrapperPlayServerExplosion packet = new WrapperPlayServerExplosion(event);
        if(packet.getRecords() != null) {
            player.transactions().onArrival(() -> packet.getRecords().forEach(block -> player.world().setBlock(block.x, block.y, block.z, 0)));
        }

        Vector3d push = packet.getKnockback();
        if(push != null && push.lengthSquared() > 0) {
            player.velocities().onSend(event, new Knockback(push, Knockback.Source.EXPLOSION));
        }
    }
}
