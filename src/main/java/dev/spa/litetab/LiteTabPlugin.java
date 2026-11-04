package dev.spa.litetab;

import java.util.Objects;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

/** LiteTab main plugin class. */
public final class LiteTabPlugin extends JavaPlugin {

    private volatile TabListService service;
    private LiteTabSettings settings;
    private BukkitTask refreshTask;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        settings = LiteTabSettings.load(getConfig(), getLogger());

        var command = Objects.requireNonNull(getCommand("litetab"), "litetab command is missing from plugin.yml");
        LiteTabCommand executor = new LiteTabCommand(this);
        command.setExecutor(executor);
        command.setTabCompleter(executor);

        getServer().getPluginManager().registerEvents(new PlayerTabListener(this), this);

        service = new TabListService(this, settings,
                getServer().getScoreboardManager().getMainScoreboard(), placeholderApiEnabled());
        startRefreshTask();
        service.applyAll();
    }

    /**
     * Reloads config.yml, cleans up the previous state, and applies it to every online player.
     */
    public void reloadAll() {
        cancelRefreshTask();
        TabListService previous = service;
        service = null;
        if (previous != null) {
            previous.shutdown();
        }

        reloadConfig();
        settings = LiteTabSettings.load(getConfig(), getLogger());
        service = new TabListService(this, settings,
                getServer().getScoreboardManager().getMainScoreboard(), placeholderApiEnabled());
        startRefreshTask();
        service.applyAll();
    }

    @Override
    public void onDisable() {
        cancelRefreshTask();
        TabListService current = service;
        service = null;
        if (current != null) {
            current.shutdown();
        }
    }

    void applyTo(Player player) {
        TabListService current = service;
        if (current != null) {
            current.apply(player);
        }
    }

    void removeFrom(Player player) {
        TabListService current = service;
        if (current != null) {
            current.remove(player);
        }
    }

    private void startRefreshTask() {
        long interval = settings.updateIntervalTicks();
        refreshTask = getServer().getScheduler().runTaskTimer(this, this::refresh, interval, interval);
    }

    private void cancelRefreshTask() {
        if (refreshTask != null) {
            refreshTask.cancel();
            refreshTask = null;
        }
    }

    private void refresh() {
        TabListService current = service;
        if (current != null) {
            current.tick();
        }
    }

    private boolean placeholderApiEnabled() {
        return getServer().getPluginManager().isPluginEnabled("PlaceholderAPI");
    }
}
