package me.x7.rune.packet;

import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.protocol.packettype.PacketTypeCommon;
import com.github.retrooper.packetevents.wrapper.configuration.client.WrapperConfigClientPluginMessage;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientAttack;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientEntityAction;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientHeldItemChange;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientInteractEntity;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientPlayerAbilities;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientPlayerDigging;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientPlayerFlying;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientPlayerInput;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientPluginMessage;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientPong;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientTeleportConfirm;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientVehicleMove;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientWindowConfirmation;
import me.x7.rune.check.Check;
import me.x7.rune.entity.TrackedEntity;
import me.x7.rune.player.Move;
import me.x7.rune.player.RunePlayer;

import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.function.BiConsumer;

final class ClientPackets {

    private static final int MAX_BRAND = 64;

    private ClientPackets() {
    }

    static void register(Map<PacketTypeCommon, BiConsumer<RunePlayer, PacketReceiveEvent>> handlers) {
        handlers.put(PacketType.Play.Client.PLAYER_FLYING, ClientPackets::onFlying);
        handlers.put(PacketType.Play.Client.PLAYER_POSITION, ClientPackets::onFlying);
        handlers.put(PacketType.Play.Client.PLAYER_ROTATION, ClientPackets::onFlying);
        handlers.put(PacketType.Play.Client.PLAYER_POSITION_AND_ROTATION, ClientPackets::onFlying);
        handlers.put(PacketType.Play.Client.CLIENT_TICK_END, (player, event) -> onTickEnd(player));
        handlers.put(PacketType.Play.Client.TELEPORT_CONFIRM, ClientPackets::onConfirm);
        handlers.put(PacketType.Play.Client.VEHICLE_MOVE, (player, event) -> {
            WrapperPlayClientVehicleMove packet = new WrapperPlayClientVehicleMove(event);
            player.ride().onSteer(packet.getPosition(), packet.getYaw());
        });

        handlers.put(PacketType.Play.Client.PONG, (player, event) -> onAnswer(player, event, new WrapperPlayClientPong(event).getId()));
        handlers.put(PacketType.Play.Client.WINDOW_CONFIRMATION, (player, event) ->
                onAnswer(player, event, new WrapperPlayClientWindowConfirmation(event).getActionId()));

        handlers.put(PacketType.Play.Client.ENTITY_ACTION, ClientPackets::onAction);
        handlers.put(PacketType.Play.Client.PLAYER_INPUT, (player, event) -> player.actions().setInput(new WrapperPlayClientPlayerInput(event)));
        handlers.put(PacketType.Play.Client.PLAYER_DIGGING, ClientPackets::onDig);
        handlers.put(PacketType.Play.Client.HELD_ITEM_CHANGE, (player, event) -> player.actions().setSlot(new WrapperPlayClientHeldItemChange(event).getSlot()));
        handlers.put(PacketType.Play.Client.CLICK_WINDOW, (player, event) -> player.actions().onRearrange());
        handlers.put(PacketType.Play.Client.PLAYER_ABILITIES, (player, event) ->
                player.body().setFlying(new WrapperPlayClientPlayerAbilities(event).isFlying()));

        handlers.put(PacketType.Play.Client.ANIMATION, (player, event) -> player.actions().onSwing());
        handlers.put(PacketType.Play.Client.PUNCH, (player, event) -> player.actions().onSwing());
        handlers.put(PacketType.Play.Client.ATTACK, (player, event) -> onAttack(player, event, new WrapperPlayClientAttack(event).getEntityId()));
        handlers.put(PacketType.Play.Client.INTERACT_ENTITY, ClientPackets::onInteract);

        handlers.put(PacketType.Play.Client.PLUGIN_MESSAGE, (player, event) -> {
            WrapperPlayClientPluginMessage packet = new WrapperPlayClientPluginMessage(event);
            onMessage(player, packet.getChannelName(), packet.getData());
        });
        handlers.put(PacketType.Configuration.Client.PLUGIN_MESSAGE, (player, event) -> {
            WrapperConfigClientPluginMessage packet = new WrapperConfigClientPluginMessage(event);
            onMessage(player, packet.getChannelName(), packet.getData());
        });
    }

    private static void onFlying(RunePlayer player, PacketReceiveEvent event) {
        Move move = player.movement().onFlying(new WrapperPlayClientPlayerFlying(event));
        onMove(player, move);
        if(player.setbacks().isRunning()) {
            event.setCancelled(true);
        }

        if(player.movement().endsTick(move)) {
            endTick(player);
        }
    }

    private static void onConfirm(RunePlayer player, PacketReceiveEvent event) {
        Move move = player.movement().onConfirm(new WrapperPlayClientTeleportConfirm(event));
        if(move != null) {
            onMove(player, move);
        }
    }

    private static void onMove(RunePlayer player, Move move) {
        player.setbacks().onMove(move);
        player.eachCheck(check -> check.onMove(move));
    }

    private static void onTickEnd(RunePlayer player) {
        if(player.movement().sendsTickEnd()) {
            endTick(player);
        }
    }

    private static void endTick(RunePlayer player) {
        player.movement().endTick();
        player.entities().onTick();
        player.body().onTick();
        player.eachCheck(Check::onTick);
    }

    private static void onAnswer(RunePlayer player, PacketReceiveEvent event, int id) {
        if(player.transactions().onAnswer(id)) {
            event.setCancelled(true);
        }
    }

    private static void onAction(RunePlayer player, PacketReceiveEvent event) {
        switch(new WrapperPlayClientEntityAction(event).getAction()) {
            case START_SPRINTING:
                player.actions().setSprinting(true);
                break;
            case STOP_SPRINTING:
                player.actions().setSprinting(false);
                break;
            case START_SNEAKING:
                player.actions().setSneaking(true);
                break;
            case STOP_SNEAKING:
                player.actions().setSneaking(false);
                break;
            case START_FLYING_WITH_ELYTRA:
                player.actions().startGliding();
                break;
            default:
                break;
        }
    }

    private static void onDig(RunePlayer player, PacketReceiveEvent event) {
        WrapperPlayClientPlayerDigging packet = new WrapperPlayClientPlayerDigging(event);
        player.actions().onDig(packet.getAction(), packet.getBlockPosition());
    }

    private static void onInteract(RunePlayer player, PacketReceiveEvent event) {
        WrapperPlayClientInteractEntity packet = new WrapperPlayClientInteractEntity(event);
        if(packet.getAction() == WrapperPlayClientInteractEntity.InteractAction.ATTACK) {
            onAttack(player, event, packet.getEntityId());
        }
    }

    private static void onAttack(RunePlayer player, PacketReceiveEvent event, int entityId) {
        TrackedEntity target = player.entities().get(entityId);
        player.actions().onAttack();
        player.eachCheck(check -> check.onAttack(event, entityId, target));
    }

    private static void onMessage(RunePlayer player, String channel, byte[] data) {
        if(!channel.equals("MC|Brand") && !channel.equals("minecraft:brand")) {
            return;
        }

        String text = new String(data, StandardCharsets.UTF_8).replaceAll("[^ -~]", "").trim();
        player.setBrand(text.substring(0, Math.min(text.length(), MAX_BRAND)));
    }
}
