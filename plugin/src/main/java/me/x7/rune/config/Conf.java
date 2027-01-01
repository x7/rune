package me.x7.rune.config;

import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.constructor.SafeConstructor;
import org.yaml.snakeyaml.error.MarkedYAMLException;
import org.yaml.snakeyaml.error.YAMLException;
import org.yaml.snakeyaml.nodes.MappingNode;
import org.yaml.snakeyaml.nodes.Node;
import org.yaml.snakeyaml.nodes.NodeTuple;
import org.yaml.snakeyaml.nodes.ScalarNode;
import org.yaml.snakeyaml.nodes.SequenceNode;

import java.io.StringReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class Conf {

    private static final List<String> YES = Arrays.asList("true", "yes", "on");
    private static final List<String> NO = Arrays.asList("false", "no", "off");

    private final String file;
    private final Problems problems;
    private final Map<String, Node> nodes = new LinkedHashMap<>();
    private final int line;

    private Conf(String file, Problems problems, MappingNode root) {
        this.file = file;
        this.problems = problems;
        this.line = root == null ? 0 : root.getStartMark().getLine() + 1;
        if(root == null) {
            return;
        }

        for(NodeTuple tuple : root.getValue()) {
            nodes.put(text(tuple.getKeyNode()), tuple.getValueNode());
        }
    }

    public static Conf read(String file, String text, Problems problems) throws BadYaml {
        try {
            Node root = new Yaml(new SafeConstructor(new LoaderOptions())).compose(new StringReader(text));
            if(root != null && !(root instanceof MappingNode)) {
                throw new BadYaml(1, "expected 'name: value'");
            }

            return new Conf(file, problems, (MappingNode) root);
        } catch(MarkedYAMLException e) {
            throw new BadYaml(e.getProblemMark() == null ? 0 : e.getProblemMark().getLine() + 1, e.getProblem());
        } catch(YAMLException e) {
            throw new BadYaml(0, String.valueOf(e.getMessage()).split("\n")[0]);
        }
    }

    private static String text(Node node) {
        return node instanceof ScalarNode ? ((ScalarNode) node).getValue() : "";
    }

    private Node node(String path) {
        int dot = path.indexOf('.');
        if(dot < 0 || nodes.containsKey(path)) {
            return nodes.get(path);
        }

        Node inner = nodes.get(path.substring(0, dot));

        return inner instanceof MappingNode ? new Conf(file, problems, (MappingNode) inner).node(path.substring(dot + 1)) : null;
    }

    public Conf section(String path) {
        Node node = node(path);

        return new Conf(file, problems, node instanceof MappingNode ? (MappingNode) node : null);
    }

    public int line(String path) {
        Node node = node(path);

        return node == null ? line : node.getStartMark().getLine() + 1;
    }

    public void problem(String path, String text) {
        problems.add(file, line(path), text);
    }

    public String get(String path) {
        return get(path, "");
    }

    public String get(String path, String fallback) {
        Node node = node(path);
        if(node == null) {
            return fallback;
        }

        return node instanceof SequenceNode ? String.join("\n", list(path)) : text(node);
    }

    public List<String> list(String path) {
        Node node = node(path);
        if(node == null) {
            return Collections.emptyList();
        }

        if(!(node instanceof SequenceNode)) {
            return text(node).isEmpty() ? Collections.emptyList() : Collections.singletonList(text(node));
        }

        List<String> ret = new ArrayList<>();
        for(Node entry : ((SequenceNode) node).getValue()) {
            ret.add(entry instanceof MappingNode ? pair((MappingNode) entry) : text(entry));
        }

        return ret;
    }

    private static String pair(MappingNode node) {
        StringBuilder ret = new StringBuilder();
        for(NodeTuple tuple : node.getValue()) {
            ret.append(ret.length() == 0 ? "" : " ").append(text(tuple.getKeyNode())).append(": ").append(text(tuple.getValueNode()));
        }

        return ret.toString();
    }

    public boolean flag(String path, boolean fallback) {
        String text = get(path).toLowerCase(Locale.ROOT);
        if(YES.contains(text) || NO.contains(text)) {
            return YES.contains(text);
        }

        if(!text.isEmpty()) {
            problem(path, "'" + text + "' has to be true or false");
        }

        return fallback;
    }

    public int number(String path, int fallback) {
        String text = get(path).trim();
        if(text.matches("-?\\d{1,9}")) {
            return Integer.parseInt(text);
        }

        if(!text.isEmpty()) {
            problem(path, "'" + text + "' is not a whole number");
        }

        return fallback;
    }
}
