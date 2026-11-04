package dev.spa.litetab;

import java.util.Locale;

/**
 * Builds the scoreboard team names used for tablist sorting.
 */
public final class TeamNames {

    public static final String PREFIX = "lt";

    private TeamNames() {
    }

    /**
     * Builds a team name of the form {@code lt} + zero-padded priority + {@code _} + player name,
     * for example {@code lt0010_Steve}. This makes the client sort by priority, then by name.
     *
     * @param priority group priority
     * @param playerName player name
     * @return the team name
     */
    public static String forPlayer(int priority, String playerName) {
        return String.format(Locale.ROOT, "%s%04d_%s", PREFIX, priority, playerName);
    }
}
