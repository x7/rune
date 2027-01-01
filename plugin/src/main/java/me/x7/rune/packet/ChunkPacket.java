package me.x7.rune.packet;

import com.github.retrooper.packetevents.event.PacketSendEvent;
import com.github.retrooper.packetevents.netty.buffer.ByteBufHelper;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerChunkData;

class ChunkPacket extends WrapperPlayServerChunkData {

    ChunkPacket(PacketSendEvent event) {
        super(event);
    }

    @Override
    public int readVarInt() {
        return ByteBufHelper.isReadable(buffer) ? super.readVarInt() : 0;
    }
}
