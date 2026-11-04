package dev.spa.litetab;

import java.util.Locale;
import java.util.Map;

/**
 * Converts legacy Minecraft colour/format codes into MiniMessage tags.
 *
 * <p>Supported input: {@code &0}-{@code &9}, {@code &a}-{@code &f}, {@code &k}-{@code &o},
 * {@code &r}, {@code &#RRGGBB}, and the same codes written with {@code §}. Text without
 * legacy codes is returned unchanged.</p>
 */
public final class LegacyToMiniMessage {

    private static final Map<Character, String> SIMPLE_TAGS = Map.ofEntries(
            Map.entry('0', "<black>"),
            Map.entry('1', "<dark_blue>"),
            Map.entry('2', "<dark_green>"),
            Map.entry('3', "<dark_aqua>"),
            Map.entry('4', "<dark_red>"),
            Map.entry('5', "<dark_purple>"),
            Map.entry('6', "<gold>"),
            Map.entry('7', "<gray>"),
            Map.entry('8', "<dark_gray>"),
            Map.entry('9', "<blue>"),
            Map.entry('a', "<green>"),
            Map.entry('b', "<aqua>"),
            Map.entry('c', "<red>"),
            Map.entry('d', "<light_purple>"),
            Map.entry('e', "<yellow>"),
            Map.entry('f', "<white>"),
            Map.entry('k', "<obfuscated>"),
            Map.entry('l', "<bold>"),
            Map.entry('m', "<strikethrough>"),
            Map.entry('n', "<underlined>"),
            Map.entry('o', "<italic>"),
            Map.entry('r', "<reset>")
    );

    private static final char SECTION_SIGN = '\u00A7';

    private LegacyToMiniMessage() {
    }

    /**
     * Converts every legacy code in {@code input} to its MiniMessage equivalent.
     *
     * @param input text that may contain legacy codes, may be {@code null}
     * @return the converted text, or an empty string when {@code input} is {@code null}
     */
    public static String convert(String input) {
        if (input == null || input.isEmpty()) {
            return input == null ? "" : input;
        }

        StringBuilder out = null;
        int copied = 0;
        int i = 0;
        while (i < input.length() - 1) {
            char current = input.charAt(i);
            if (current != '&' && current != SECTION_SIGN) {
                i++;
                continue;
            }

            char code = input.charAt(i + 1);
            if (code == '#') {
                String hex = readHex(input, i + 2);
                if (hex != null) {
                    if (out == null) {
                        out = new StringBuilder(input.length() + 16);
                    }
                    out.append(input, copied, i).append("<#").append(hex).append('>');
                    i += 8;
                    copied = i;
                    continue;
                }
            }

            String tag = SIMPLE_TAGS.get(Character.toLowerCase(code));
            if (tag != null) {
                if (out == null) {
                    out = new StringBuilder(input.length() + 16);
                }
                out.append(input, copied, i).append(tag);
                i += 2;
                copied = i;
                continue;
            }

            i++;
        }

        if (out == null) {
            return input;
        }
        return out.append(input, copied, input.length()).toString();
    }

    private static String readHex(String input, int start) {
        if (start + 6 > input.length()) {
            return null;
        }
        for (int i = start; i < start + 6; i++) {
            if (Character.digit(input.charAt(i), 16) < 0) {
                return null;
            }
        }
        return input.substring(start, start + 6).toLowerCase(Locale.ROOT);
    }
}
