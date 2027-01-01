package me.x7.rune.entity;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

public class Entities {

    private final Map<Integer, TrackedEntity> entities = new HashMap<>();

    public void add(TrackedEntity entity) {
        entities.put(entity.getId(), entity);
    }

    public void remove(int id) {
        entities.remove(id);
    }

    public void clear() {
        entities.clear();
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
