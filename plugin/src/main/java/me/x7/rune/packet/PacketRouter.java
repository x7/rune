package me.x7.rune.packet;

import com.github.retrooper.packetevents.event.PacketListenerAbstract;
import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import com.github.retrooper.packetevents.event.PacketSendEvent;
import com.github.retrooper.packetevents.event.UserDisconnectEvent;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.protocol.packettype.PacketTypeCommon;
import me.x7.rune.player.Players;
import me.x7.rune.player.RunePlayer;

import java.util.HashMap;
import java.util.Map;
import java.util.function.BiConsumer;

public class PacketRouter extends PacketListenerAbstract {

    private final Players players;
    private final Map<PacketTypeCommon, BiConsumer<RunePlayer, PacketReceiveEvent>> incoming = new HashMap<>();
    private final Map<PacketTypeCommon, BiConsumer<RunePlayer, PacketSendEvent>> outgoing = new HashMap<>();

    public PacketRouter(Players players) {
        this.players = players;
        ClientPackets.register(incoming);
        StatePackets.register(outgoing);
        WorldPackets.register(outgoing);
        EntityPackets.register(outgoing);
    }

    @Override
    public void onPacketReceive(PacketReceiveEvent event) {
        RunePlayer player = players.get(event.getUser());
        if(player == null || player.isBedrock()) {
            return;
        }

        BiConsumer<RunePlayer, PacketReceiveEvent> handler = incoming.get(event.getPacketType());
        if(handler != null) {
            handler.accept(player, event);
        }

        player.eachCheck(check -> check.onReceive(event));
    }

    @Override
    public void onPacketSend(PacketSendEvent event) {
        if(event.getPacketType() == PacketType.Login.Server.LOGIN_SUCCESS) {
            players.add(event.getUser());
            return;
        }

        RunePlayer player = players.get(event.getUser());
        if(player == null || player.isBedrock()) {
            return;
        }

        BiConsumer<RunePlayer, PacketSendEvent> handler = outgoing.get(event.getPacketType());
        if(handler != null) {
            handler.accept(player, event);
        }

        player.eachCheck(check -> check.onSend(event));
    }

    @Override
    public void onUserDisconnect(UserDisconnectEvent event) {
        players.remove(event.getUser());
    }
}
