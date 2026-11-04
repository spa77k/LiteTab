package dev.spa.litetab;

/**
 * Values for the built-in placeholders of one player at one point in time.
 *
 * @param player      player name ({@code %player%})
 * @param displayName plain-text display name ({@code %displayname%})
 * @param online      number of online players ({@code %online%})
 * @param max         maximum number of players ({@code %max%})
 * @param ping        ping in milliseconds ({@code %ping%})
 * @param world       world name ({@code %world%})
 * @param tps         recent TPS, already capped by the caller when needed ({@code %tps%})
 * @param group       resolved group name ({@code %group%})
 */
public record PlaceholderContext(
        String player,
        String displayName,
        int online,
        int max,
        int ping,
        String world,
        double tps,
        String group
) {
}
