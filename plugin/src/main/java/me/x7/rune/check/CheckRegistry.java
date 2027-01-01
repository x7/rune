package me.x7.rune.check;

import me.x7.rune.config.Conf;
import me.x7.rune.config.Folder;
import me.x7.rune.config.Problems;
import me.x7.rune.player.RunePlayer;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;

public class CheckRegistry {

    private static final String FILE = "checks.yml";
    private static final String HEADER = "# Every check with its settings.\n"
            + "# setback is the level from which a player gets put back, 0 turns that off.\n";

    private final Folder folder;
    private final Map<CheckInfo, BiFunction<RunePlayer, CheckInfo, Check>> factories = new LinkedHashMap<>();
    private volatile Map<CheckInfo, CheckOptions> options = new HashMap<>();

    public CheckRegistry(Folder folder) {
        this.folder = folder;
    }

    public synchronized void register(CheckInfo info, BiFunction<RunePlayer, CheckInfo, Check> factory) {
        factories.put(info, factory);
    }

    public synchronized void load(Problems problems) {
        if(factories.isEmpty()) {
            return;
        }

        StringBuilder defaults = new StringBuilder(HEADER);
        factories.keySet().forEach(info -> defaults.append(CheckOptions.defaults(info)));
        Conf conf = folder.load(FILE, defaults.toString(), problems);
        Map<CheckInfo, CheckOptions> loaded = new HashMap<>();
        for(CheckInfo info : factories.keySet()) {
            loaded.put(info, new CheckOptions(info, conf.section(info.getName())));
        }

        options = loaded;
    }

    public synchronized List<Check> create(RunePlayer player) {
        List<Check> ret = new ArrayList<>();
        factories.forEach((info, factory) -> {
            if(isEnabled(info)) {
                ret.add(factory.apply(player, info));
            }
        });

        return ret;
    }

    private boolean isEnabled(CheckInfo info) {
        CheckOptions found = options.get(info);

        return found != null && found.enabled;
    }

    public CheckOptions options(CheckInfo info) {
        return options.get(info);
    }

    public synchronized int getCount() {
        return factories.size();
    }
}
