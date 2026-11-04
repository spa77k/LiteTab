package dev.spa.litetab;

import net.kyori.adventure.text.format.NamedTextColor;

/**
 * One configured tablist group.
 *
 * @param name      group name, also used as the {@code litetab.group.<name>} permission suffix
 * @param priority  sort priority; lower values appear higher in the tab list
 * @param prefix    MiniMessage template, legacy codes already converted
 * @param suffix    MiniMessage template, legacy codes already converted
 * @param color     colour applied to the player name in the tab list
 */
public record TabGroup(String name, int priority, String prefix, String suffix, NamedTextColor color) {

    public static final String PERMISSION_PREFIX = "litetab.group.";

    /**
     * Builds the default group used when {@code default} is not configured.
     */
    public static TabGroup builtInDefault() {
        return new TabGroup("default", 1000, "", "", NamedTextColor.WHITE);
    }

    /**
     * @return the permission node that explicitly selects this group
     */
    public String permissionNode() {
        return PERMISSION_PREFIX + name;
    }
}
