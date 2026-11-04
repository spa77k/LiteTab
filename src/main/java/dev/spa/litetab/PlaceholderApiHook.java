package dev.spa.litetab;

import me.clip.placeholderapi.PlaceholderAPI;
import org.bukkit.entity.Player;

/**
 * Isolated PlaceholderAPI call so the class is only loaded when PlaceholderAPI is present.
 */
final class PlaceholderApiHook {

    private PlaceholderApiHook() {
    }

    static String apply(Player player, String text) {
        String replaced = PlaceholderAPI.setPlaceholders(player, text);
        return replaced == null ? text : replaced;
    }
}
