package me.x7.rune.entity;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.stream.IntStream;

public class Entities {

    private final Map<Integer, TrackedEntity> entities = new HashMap<>();
    private final Map<Integer, Integer> vehicles = new HashMap<>();

    public void add(TrackedEntity entity) {
        TrackedEntity replaced = entities.put(entity.getId(), entity);
        if(replaced != null) {
            entity.lose();
        }
    }

    public void remove(int id, TrackedEntity entity) {
        entities.remove(id, entity);
        unseat(id, new int[0]);
        vehicles.remove(id);
    }

    public void clear() {
        entities.clear();
        vehicles.clear();
    }

    public void seat(int vehicle, int[] passengers) {
        for(int passenger : passengers) {
            vehicles.put(passenger, vehicle);
        }
    }

    public void unseat(int vehicle, int[] staying) {
        List<Integer> leaving = new ArrayList<>();
        vehicles.forEach((passenger, ridden) -> {
            if(ridden == vehicle && IntStream.of(staying).noneMatch(id -> id == passenger)) {
                leaving.add(passenger);
            }
        });
        leaving.forEach(this::unseat);
    }

    public void unseat(int passenger) {
        vehicles.remove(passenger);
        with(passenger, TrackedEntity::lose);
    }

    public boolean isRiding(int id) {
        return vehicles.containsKey(id);
    }

    public void onTick() {
        for(TrackedEntity entity : entities.values()) {
            entity.onTick();
        }
    }

    public TrackedEntity get(int id) {
        return entities.get(id);
    }

    public void with(int id, Consumer<TrackedEntity> task) {
        TrackedEntity entity = entities.get(id);
        if(entity != null) {
            task.accept(entity);
        }
    }

    public int getCount() {
        return entities.size();
    }
}
