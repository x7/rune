package me.x7.rune.text;

import io.github.retrooper.packetevents.adventure.serializer.legacy.LegacyComponentSerializer;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.format.Style;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;

import java.util.Collections;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class Texts {

    private static final MiniMessage MINI = MiniMessage.miniMessage();
    private static final Pattern LEGACY = Pattern.compile("[&§](?:#([0-9a-fA-F]{6})|([0-9a-fA-Fk-orK-OR]))");
    private static final Pattern SAFE = Pattern.compile("[\\w .,%-]*");
    private static final String CODES = "0123456789abcdefklmnor";
    private static final String CLEAN = "<!b><!i><!u><!st><!obf>";
    private static final String[] TAGS = {
            "black", "dark_blue", "dark_green", "dark_aqua", "dark_red", "dark_purple", "gold", "gray", "dark_gray", "blue",
            "green", "aqua", "red", "light_purple", "yellow", "white", "obf", "b", "st", "u", "i", "white"
    };

    private Texts() {
    }

    private static String tag(String hex, String code) {
        if(hex != null) {
            return CLEAN + "<#" + hex + ">";
        }

        char letter = code.toLowerCase(Locale.ROOT).charAt(0);
        boolean isDecoration = letter >= 'k' && letter <= 'o';

        return (isDecoration ? "" : CLEAN) + "<" + TAGS[CODES.indexOf(letter)] + ">";
    }

    private static String modern(String text) {
        Matcher matcher = LEGACY.matcher(text);
        StringBuffer ret = new StringBuffer();
        while(matcher.find()) {
            matcher.appendReplacement(ret, tag(matcher.group(1), matcher.group(2)));
        }

        return matcher.appendTail(ret).toString();
    }

    public static Component parse(String text, Object... values) {
        String input = modern(text);
        TagResolver.Builder resolver = TagResolver.builder();
        for(int i = 0; i + 1 < values.length; i += 2) {
            String value = String.valueOf(values[i + 1]);
            boolean isSafe = SAFE.matcher(value).matches();
            input = input.replace("{" + values[i] + "}", isSafe ? value : "<value_" + values[i] + ">");
            resolver.resolver(Placeholder.unparsed("value_" + values[i], value));
        }

        return flat(MINI.deserialize(input, resolver.build()));
    }

    private static Component flat(Component text) {
        TextComponent.Builder ret = Component.text();
        collect(text, Style.empty(), ret);

        return ret.build();
    }

    private static void collect(Component part, Style outer, TextComponent.Builder ret) {
        Style style = part.style().merge(outer, Style.Merge.Strategy.IF_ABSENT_ON_TARGET);
        HoverEvent<?> hover = part.style().hoverEvent();
        if(hover != null && hover.value() instanceof Component) {
            style = style.hoverEvent(HoverEvent.showText(flat((Component) hover.value())));
        }

        ret.append(part.children(Collections.emptyList()).style(style));
        for(Component child : part.children()) {
            collect(child, style, ret);
        }
    }

    public static String legacy(Component text) {
        return LegacyComponentSerializer.legacySection().serialize(text);
    }
}
