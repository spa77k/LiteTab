package dev.spa.litetab;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

/** Applies the tablist immediately on join and cleans up on quit. */
public final class PlayerTabListener implements Listener {

    private final LiteTabPlugin plugin;

    public PlayerTabListener(LiteTabPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onJoin(PlayerJoinEvent event) {
        plugin.applyTo(event.getPlayer());
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onQuit(PlayerQuitEvent event) {
        plugin.removeFrom(event.getPlayer());
    }
}
