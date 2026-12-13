package dev.spa.litetab;

import java.util.Locale;

/**
 * Replaces LiteTab's built-in placeholders without touching a live server.
 *
 * <p>Unknown placeholders are left untouched so that PlaceholderAPI can resolve them later.</p>
 */
public final class Placeholders {

    public static final String PLAYER = "player";
    public static final String DISPLAY_NAME = "displayname";
    public static final String ONLINE = "online";
    public static final String MAX = "max";
    public static final String PING = "ping";
    public static final String WORLD = "world";
    public static final String TPS = "tps";
    public static final String GROUP = "group";

    private Placeholders() {
    }

    /**
     * Replaces every known {@code %key%} token in one pass.
     *
     * <p>A {@code %} starts a token only when the text up to the next {@code %} is non-empty and has no
     * whitespace. Unknown tokens such as {@code %unknown%} are left for PlaceholderAPI. Any other
     * {@code %} is literal and does not consume the next one, so {@code 100% %player%} still replaces
     * {@code %player%}.</p>
     *
     * @param text template text, may be {@code null}
     * @param context current values
     * @return the replaced text, or an empty string when {@code text} is {@code null}
     */
    public static String apply(String text, PlaceholderContext context) {
        if (text == null || text.isEmpty()) {
            return text == null ? "" : text;
        }

        StringBuilder out = null;
        int copied = 0;
        int search = 0;
        while (true) {
            int start = text.indexOf('%', search);
            if (start < 0) {
                break;
            }
            int end = text.indexOf('%', start + 1);
            if (end < 0) {
                break;
            }

            String key = text.substring(start + 1, end);
            if (!isTokenBody(key)) {
                search = end;
                continue;
            }

            String value = valueFor(key, context);
            if (value != null) {
                if (out == null) {
                    out = new StringBuilder(text.length() + 32);
                }
                out.append(text, copied, start).append(value);
                copied = end + 1;
            }
            search = end + 1;
        }

        if (out == null) {
            return text;
        }
        return out.append(text, copied, text.length()).toString();
    }

    /**
     * Formats TPS with one decimal, capped at 20.0.
     *
     * @param tps raw TPS value
     * @return formatted value such as {@code 19.9} or {@code 20.0}
     */
    public static String formatTps(double tps) {
        double capped = Double.isNaN(tps) ? 20.0 : Math.min(20.0, tps);
        return String.format(Locale.ROOT, "%.1f", capped);
    }

    private static String valueFor(String key, PlaceholderContext context) {
        return switch (key) {
            case PLAYER -> context.player();
            case DISPLAY_NAME -> context.displayName();
            case ONLINE -> Integer.toString(context.online());
            case MAX -> Integer.toString(context.max());
            case PING -> Integer.toString(context.ping());
            case WORLD -> context.world();
            case TPS -> formatTps(context.tps());
            case GROUP -> context.group();
            default -> null;
        };
    }

    private static boolean isTokenBody(String key) {
        if (key.isEmpty()) {
            return false;
        }
        for (int i = 0; i < key.length(); i++) {
            if (Character.isWhitespace(key.charAt(i))) {
                return false;
            }
        }
        return true;
    }
}
