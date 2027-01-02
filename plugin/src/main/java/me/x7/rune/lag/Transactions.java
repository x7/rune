package me.x7.rune.lag;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.event.PacketSendEvent;
import com.github.retrooper.packetevents.manager.server.ServerVersion;
import com.github.retrooper.packetevents.protocol.player.User;
import com.github.retrooper.packetevents.wrapper.PacketWrapper;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerPing;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerWindowConfirmation;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class Transactions {

    private static final int FIRST_ID = 0x4000;
    private static final int ID_COUNT = 0x4000;

    private static class Sent {

        private final int id;
        private final boolean isOurs;
        private final long time = System.nanoTime();
        private final List<Runnable> tasks;

        Sent(int id, boolean isOurs, List<Runnable> tasks) {
            this.id = id;
            this.isOurs = isOurs;
            this.tasks = tasks;
        }
    }

    private final User user;
    private final Deque<Sent> waiting = new ArrayDeque<>();
    private List<Runnable> nextTasks = new ArrayList<>();
    private int counter;
    private int skipped;
    private volatile int ping;
    private volatile int answered;

    public Transactions(User user) {
        this.user = user;
    }

    private static boolean usesPings() {
        return PacketEvents.getAPI().getServerManager().getVersion().isNewerThanOrEquals(ServerVersion.V_1_17);
    }

    private static PacketWrapper<?> packet(int id) {
        return usesPings() ? new WrapperPlayServerPing(id) : new WrapperPlayServerWindowConfirmation(0, (short) id, false);
    }

    public void send() {
        int id = FIRST_ID + counter;
        counter = (counter + 1) % ID_COUNT;
        waiting.add(new Sent(id, true, nextTasks));
        nextTasks = new ArrayList<>();
        user.sendPacketSilently(packet(id));
    }

    public void onForeign(int id) {
        waiting.add(new Sent(id, false, nextTasks));
        nextTasks = new ArrayList<>();
    }

    public void onArrival(Runnable task) {
        nextTasks.add(task);
    }

    public void onPossible(Runnable task) {
        Sent last = waiting.peekLast();
        if(last == null) {
            task.run();
            return;
        }

        last.tasks.add(task);
    }

    public void around(PacketSendEvent event, Runnable earliest, Runnable latest) {
        onArrival(earliest);
        send();
        onArrival(latest);
        event.getTasksAfterSend().add(this::send);
    }

    private boolean isWaitingFor(int id) {
        for(Sent sent : waiting) {
            if(sent.id == id) {
                return true;
            }
        }

        return false;
    }

    public boolean onAnswer(int id) {
        if(!isWaitingFor(id)) {
            return false;
        }

        Sent sent = waiting.poll();
        while(sent.id != id) {
            skipped += sent.isOurs ? 1 : 0;
            sent.tasks.forEach(Runnable::run);
            sent = waiting.poll();
        }

        sent.tasks.forEach(Runnable::run);
        if(sent.isOurs) {
            ping = (int) TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - sent.time);
            answered++;
        }

        return sent.isOurs;
    }

    public boolean isSilentFor(long nanos) {
        Sent oldest = waiting.peek();

        return oldest != null && System.nanoTime() - oldest.time > nanos;
    }

    public int getPing() {
        return ping;
    }

    public int getAnswered() {
        return answered;
    }

    public int getSkipped() {
        return skipped;
    }

    public int getWaiting() {
        return waiting.size();
    }
}
