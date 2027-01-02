package me.x7.rune.packet;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.event.PacketSendEvent;
import com.github.retrooper.packetevents.manager.server.ServerVersion;
import com.github.retrooper.packetevents.protocol.attribute.Attributes;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.protocol.packettype.PacketTypeCommon;
import com.github.retrooper.packetevents.protocol.player.GameMode;
import com.github.retrooper.packetevents.util.Vector3d;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerAddEntityMotion;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerAttachEntity;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerChangeGameState;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerEntityEffect;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerEntityVelocity;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerHeldItemChange;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerJoinGame;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerPing;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerPlayerAbilities;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerPlayerPositionAndLook;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerRemoveEntityEffect;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerRespawn;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerSetPassengers;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerUpdateAttributes;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerUpdateHealth;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerWindowConfirmation;
import me.x7.rune.entity.TrackedEntity;
import me.x7.rune.player.Knockback;
import me.x7.rune.player.RunePlayer;

import java.util.Map;
import java.util.function.BiConsumer;
import java.util.stream.IntStream;

final class StatePackets {

    private static final int KEEP_ATTRIBUTES = 0x01;
    private static final int NOTHING = -1;

    private StatePackets() {
    }

    static void register(Map<PacketTypeCommon, BiConsumer<RunePlayer, PacketSendEvent>> handlers) {
        handlers.put(PacketType.Play.Server.JOIN_GAME, StatePackets::onJoinGame);
        handlers.put(PacketType.Play.Server.RESPAWN, StatePackets::onRespawn);
        handlers.put(PacketType.Play.Server.CONFIGURATION_START, (player, event) -> player.leavePlay());
        handlers.put(PacketType.Play.Server.PING, (player, event) ->
                player.transactions().onForeign(new WrapperPlayServerPing(event).getId()));
        handlers.put(PacketType.Play.Server.WINDOW_CONFIRMATION, StatePackets::onConfirmation);

        handlers.put(PacketType.Play.Server.PLAYER_POSITION_AND_LOOK, (player, event) ->
                player.movement().teleports().onSend(new WrapperPlayServerPlayerPositionAndLook(event)));
        handlers.put(PacketType.Play.Server.ENTITY_VELOCITY, (player, event) -> {
            WrapperPlayServerEntityVelocity packet = new WrapperPlayServerEntityVelocity(event);
            onKnockback(player, event, packet.getEntityId(), packet.getVelocity(), Knockback.Source.VELOCITY);
        });
        handlers.put(PacketType.Play.Server.ADD_ENTITY_MOTION, (player, event) -> {
            WrapperPlayServerAddEntityMotion packet = new WrapperPlayServerAddEntityMotion(event);
            onKnockback(player, event, packet.getEntityId(), packet.getImpulse(), Knockback.Source.IMPULSE);
        });

        handlers.put(PacketType.Play.Server.PLAYER_ABILITIES, (player, event) -> {
            WrapperPlayServerPlayerAbilities packet = new WrapperPlayServerPlayerAbilities(event);
            player.transactions().onArrival(() -> player.body().setAbilities(packet));
        });
        handlers.put(PacketType.Play.Server.ENTITY_EFFECT, StatePackets::onEffect);
        handlers.put(PacketType.Play.Server.REMOVE_ENTITY_EFFECT, StatePackets::onEffectEnd);
        handlers.put(PacketType.Play.Server.UPDATE_ATTRIBUTES, StatePackets::onAttributes);
        handlers.put(PacketType.Play.Server.UPDATE_HEALTH, (player, event) -> {
            WrapperPlayServerUpdateHealth packet = new WrapperPlayServerUpdateHealth(event);
            player.transactions().onArrival(() -> player.body().setVitals(packet.getHealth(), packet.getFood()));
        });
        handlers.put(PacketType.Play.Server.CHANGE_GAME_STATE, StatePackets::onGameState);
        handlers.put(PacketType.Play.Server.HELD_ITEM_CHANGE, (player, event) -> {
            int slot = new WrapperPlayServerHeldItemChange(event).getSlot();
            player.transactions().onArrival(() -> player.actions().setSlot(slot));
        });
        handlers.put(PacketType.Play.Server.SET_PASSENGERS, StatePackets::onPassengers);
        handlers.put(PacketType.Play.Server.ATTACH_ENTITY, StatePackets::onAttach);
    }

    private static void onJoinGame(RunePlayer player, PacketSendEvent event) {
        WrapperPlayServerJoinGame packet = new WrapperPlayServerJoinGame(event);
        player.onWorld(packet.getEntityId(), name(packet.getWorldName(), packet.getDimensionType().getName()));
        respawn(player, packet.getGameMode(), false);
    }

    private static void onRespawn(RunePlayer player, PacketSendEvent event) {
        WrapperPlayServerRespawn packet = new WrapperPlayServerRespawn(event);
        boolean keepsAttributes = (packet.getKeptData() & KEEP_ATTRIBUTES) != 0;
        player.onWorld(player.getEntityId(), name(packet.getWorldName().orElse(null), packet.getDimensionType().getName()));
        respawn(player, packet.getGameMode(), keepsAttributes);
    }

    private static String name(String world, Object dimension) {
        return world == null ? String.valueOf(dimension) : world;
    }

    private static void respawn(RunePlayer player, GameMode gameMode, boolean keepsAttributes) {
        player.transactions().onPossible(() -> player.body().expectGameMode(gameMode));
        player.transactions().onArrival(() -> {
            player.body().onRespawn(gameMode, keepsAttributes);
            player.actions().onRespawn();
            player.ride().leave();
        });
    }

    private static void onConfirmation(RunePlayer player, PacketSendEvent event) {
        WrapperPlayServerWindowConfirmation packet = new WrapperPlayServerWindowConfirmation(event);
        if(!packet.isAccepted()) {
            player.transactions().onForeign(packet.getActionId());
        }
    }

    private static void onKnockback(RunePlayer player, PacketSendEvent event, int entityId, Vector3d velocity, Knockback.Source source) {
        if(entityId == player.getEntityId()) {
            player.velocities().onSend(event, new Knockback(velocity, source));
        }
    }

    private static void onEffect(RunePlayer player, PacketSendEvent event) {
        WrapperPlayServerEntityEffect packet = new WrapperPlayServerEntityEffect(event);
        if(packet.getEntityId() == player.getEntityId()) {
            player.transactions().onArrival(() -> player.body().setEffect(packet.getPotionType(), packet.getEffectAmplifier()));
        }
    }

    private static void onEffectEnd(RunePlayer player, PacketSendEvent event) {
        WrapperPlayServerRemoveEntityEffect packet = new WrapperPlayServerRemoveEntityEffect(event);
        if(packet.getEntityId() == player.getEntityId()) {
            player.transactions().onArrival(() -> player.body().removeEffect(packet.getPotionType()));
        }
    }

    private static void onAttributes(RunePlayer player, PacketSendEvent event) {
        WrapperPlayServerUpdateAttributes packet = new WrapperPlayServerUpdateAttributes(event);
        if(packet.getEntityId() != player.getEntityId()) {
            packet.getProperties().stream()
                    .filter(property -> property.getAttribute() == Attributes.SCALE)
                    .forEach(property -> EntityPackets.change(player, packet.getEntityId(), entity -> entity.expectScale(property.calcValue()), TrackedEntity::arriveScale));

            return;
        }

        player.transactions().onPossible(() -> packet.getProperties().forEach(player.body()::expectAttribute));
        player.transactions().onArrival(() -> packet.getProperties().forEach(player.body()::setAttribute));
    }

    private static void onGameState(RunePlayer player, PacketSendEvent event) {
        WrapperPlayServerChangeGameState packet = new WrapperPlayServerChangeGameState(event);
        if(packet.getReason() == WrapperPlayServerChangeGameState.Reason.CHANGE_GAME_MODE) {
            GameMode gameMode = GameMode.getById((int) packet.getValue());
            player.transactions().onPossible(() -> player.body().expectGameMode(gameMode));
            player.transactions().onArrival(() -> player.body().setGameMode(gameMode));
        }
    }

    private static void onPassengers(RunePlayer player, PacketSendEvent event) {
        WrapperPlayServerSetPassengers packet = new WrapperPlayServerSetPassengers(event);
        int vehicle = packet.getEntityId();
        int[] passengers = packet.getPassengers();
        boolean isRiding = IntStream.of(passengers).anyMatch(id -> id == player.getEntityId());
        player.transactions().onPossible(() -> player.entities().seat(vehicle, passengers));
        player.transactions().onArrival(() -> {
            player.entities().unseat(vehicle, passengers);
            setRiding(player, vehicle, isRiding);
        });
    }

    private static void onAttach(RunePlayer player, PacketSendEvent event) {
        boolean isLeash = PacketEvents.getAPI().getServerManager().getVersion().isNewerThanOrEquals(ServerVersion.V_1_9);
        if(isLeash) {
            return;
        }

        WrapperPlayServerAttachEntity packet = new WrapperPlayServerAttachEntity(event);
        if(packet.isLeash()) {
            return;
        }

        int passenger = packet.getAttachedId();
        int vehicle = packet.getHoldingId();
        boolean isLeaving = vehicle == NOTHING;
        player.transactions().onPossible(() -> player.entities().seat(vehicle, isLeaving ? new int[0] : new int[] {passenger}));
        if(isLeaving) {
            player.transactions().onArrival(() -> player.entities().unseat(passenger));
        }

        if(passenger == player.getEntityId()) {
            player.transactions().onArrival(() -> player.ride().mount(vehicle));
        }
    }

    private static void setRiding(RunePlayer player, int vehicle, boolean isRiding) {
        if(isRiding) {
            player.ride().mount(vehicle);
            return;
        }

        player.ride().leave(vehicle);
    }
}
