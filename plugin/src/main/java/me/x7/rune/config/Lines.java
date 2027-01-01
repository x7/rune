package me.x7.rune.config;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

public final class Lines {

    private static class Entry {

        private final String key;
        private final int indent;
        private final int top;
        private final int at;
        private int end;

        Entry(String key, int indent, int top, int at) {
            this.key = key;
            this.indent = indent;
            this.top = top;
            this.at = at;
            this.end = at + 1;
        }
    }

    private Lines() {
    }

    private static List<String> split(String text) {
        List<String> ret = new ArrayList<>(Arrays.asList(text.replace("\r", "").split("\n", -1)));
        while(!ret.isEmpty() && ret.get(ret.size() - 1).trim().isEmpty()) {
            ret.remove(ret.size() - 1);
        }

        return ret;
    }

    private static int indent(String line) {
        int ret = 0;
        while(ret < line.length() && line.charAt(ret) == ' ') {
            ret++;
        }

        return ret;
    }

    private static boolean isBlank(String line) {
        return line.trim().isEmpty() || line.trim().startsWith("#");
    }

    private static String key(String line) {
        String text = line.trim();
        if(text.startsWith("'") || text.startsWith("\"")) {
            int end = text.indexOf(text.charAt(0), 1);

            return end > 0 && text.startsWith(":", end + 1) ? text.substring(1, end) : null;
        }

        int colon = text.endsWith(":") && !text.contains(": ") ? text.length() - 1 : text.indexOf(": ");

        return colon <= 0 || text.startsWith("- ") ? null : text.substring(0, colon);
    }

    private static List<Entry> entries(List<String> lines, int from, int to) {
        List<Entry> ret = new ArrayList<>();
        int depth = -1;
        int comments = -1;

        for(int i = from; i < to; i++) {
            String line = lines.get(i);
            if(isBlank(line)) {
                comments = line.trim().isEmpty() ? -1 : comments < 0 ? i : comments;
                continue;
            }

            depth = depth < 0 ? indent(line) : depth;
            String key = indent(line) == depth ? key(line) : null;
            if(key != null) {
                ret.add(new Entry(key, depth, comments < 0 ? i : comments, i));
            }

            comments = -1;
            if(!ret.isEmpty()) {
                ret.get(ret.size() - 1).end = i + 1;
            }
        }

        return ret;
    }

    private static Entry find(List<Entry> entries, String key) {
        for(Entry entry : entries) {
            if(entry.key.equals(key)) {
                return entry;
            }
        }

        return null;
    }

    public static String merge(String text, String defaults, Collection<String> free) {
        List<String> lines = split(text);
        List<String> wanted = split(defaults);
        merge(lines, 0, lines.size(), wanted, 0, wanted.size(), "", free);

        return String.join("\n", lines) + "\n";
    }

    private static int merge(List<String> lines, int from, int to, List<String> wanted, int wantedFrom, int wantedTo, String path, Collection<String> free) {
        int added = 0;
        for(Entry entry : entries(wanted, wantedFrom, wantedTo)) {
            List<Entry> present = entries(lines, from, to + added);
            Entry mine = find(present, entry.key);
            if(mine == null) {
                int at = present.isEmpty() ? to + added : present.get(present.size() - 1).end;
                added += insert(lines, at, wanted.subList(entry.top, entry.end), present.isEmpty() ? entry.indent : present.get(0).indent, entry.indent);
                continue;
            }

            String full = path + entry.key;
            boolean both = mine.end > mine.at + 1 && entry.end > entry.at + 1;
            if(both && !free.contains(full)) {
                added += merge(lines, mine.at + 1, mine.end, wanted, entry.at + 1, entry.end, full + ".", free);
            }
        }

        return added;
    }

    private static int insert(List<String> lines, int at, List<String> block, int indent, int oldIndent) {
        List<String> ret = new ArrayList<>();
        if(oldIndent == 0) {
            ret.add("");
        }

        for(String line : block) {
            ret.add(line.trim().isEmpty() ? "" : spaces(indent + indent(line) - oldIndent) + line.trim());
        }

        lines.addAll(at, ret);

        return ret.size();
    }

    private static String spaces(int count) {
        return new String(new char[Math.max(0, count)]).replace('\0', ' ');
    }
}
