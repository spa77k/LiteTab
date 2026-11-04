package dev.spa.litetab;

import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;

/**
 * Applies the tablist header/footer and the prefix/suffix scoreboard teams.
 *
 * <p>All rendered strings are compared with the last values sent to each player, so the
 * corresponding API is only called when something actually changed.</p>
 */
public final class TabListService {

    private static final PlainTextComponentSerializer PLAIN = PlainTextComponentSerializer.plainText();

    private final Plugin plugin;
    private final Scoreboard scoreboard;
    private final boolean placeholderApi;
    private final MiniMessage miniMessage = MiniMessage.miniMessage();
    private final Map<UUID, PlayerState> states = new HashMap<>();
    private final Set<String> createdTeams = new HashSet<>();
    private final Set<String> warnedTexts = new HashSet<>();

    private final LiteTabSettings settings;
    private final FrameCycler headerCycler;
    private final FrameCycler footerCycler;

    public TabListService(Plugin plugin, LiteTabSettings settings, Scoreboard scoreboard, boolean placeholderApi) {
        this.plugin = Objects.requireNonNull(plugin, "plugin");
        this.settings = Objects.requireNonNull(settings, "settings");
        this.scoreboard = Objects.requireNonNull(scoreboard, "scoreboard");
        this.placeholderApi = placeholderApi;
        this.headerCycler = new FrameCycler(settings.headerFrames().size());
        this.footerCycler = new FrameCycler(settings.footerFrames().size());
    }

    /**
     * Refreshes every online player once and advances the animation.
     */
    public void tick() {
        var players = plugin.getServer().getOnlinePlayers();
        if (players.isEmpty()) {
            return;
        }
        applyAll(players);
        headerCycler.advance();
        footerCycler.advance();
    }

    /**
     * Refreshes every online player immediately, without advancing the animation.
     */
    public void applyAll() {
        applyAll(plugin.getServer().getOnlinePlayers());
    }

    private void applyAll(Collection<? extends Player> players) {
        if (players.isEmpty()) {
            return;
        }
        int online = players.size();
        int max = plugin.getServer().getMaxPlayers();
        double[] tps = plugin.getServer().getTPS();
        double currentTps = tps.length > 0 ? tps[0] : 20.0;
        for (Player player : players) {
            apply(player, online, max, currentTps);
        }
    }

    /**
     * Applies the current frame and group to one player immediately.
     */
    public void apply(Player player) {
        double[] tps = plugin.getServer().getTPS();
        apply(player, plugin.getServer().getOnlinePlayers().size(), plugin.getServer().getMaxPlayers(),
                tps.length > 0 ? tps[0] : 20.0);
    }

    /**
     * Forgets one player and removes the team entry created for them.
     */
    public void remove(Player player) {
        PlayerState state = states.remove(player.getUniqueId());
        if (state != null && state.teamName != null) {
            removeTeamEntry(player.getName(), state.teamName);
        }
    }

    /**
     * Clears headers/footers and unregisters every team created by this service.
     */
    public void shutdown() {
        for (Player player : plugin.getServer().getOnlinePlayers()) {
            player.sendPlayerListHeaderAndFooter(Component.empty(), Component.empty());
        }
        for (String name : List.copyOf(createdTeams)) {
            Team team = scoreboard.getTeam(name);
            if (team != null) {
                team.unregister();
            }
        }
        createdTeams.clear();
        states.clear();
        headerCycler.reset();
        footerCycler.reset();
    }

    private void apply(Player player, int online, int max, double tps) {
        TabGroup group = GroupResolver.resolve(settings.groups(), settings.defaultGroup(),
                node -> player.isPermissionSet(node) && player.hasPermission(node));
        PlayerState state = states.computeIfAbsent(player.getUniqueId(), id -> new PlayerState());
        PlaceholderContext context = new PlaceholderContext(player.getName(),
                escape(PLAIN.serialize(player.displayName())), online, max, player.getPing(),
                escape(player.getWorld().getName()), tps, escape(group.name()));

        if (settings.headerFooterEnabled()) {
            applyHeaderFooter(player, state, context);
        }
        if (settings.prefixesEnabled()) {
            applyTeam(player, state, group, context);
        }
    }

    private void applyHeaderFooter(Player player, PlayerState state, PlaceholderContext context) {
        String header = prepare(player, renderFrame(settings.headerFrames(), headerCycler, context));
        String footer = prepare(player, renderFrame(settings.footerFrames(), footerCycler, context));
        if (header.equals(state.header) && footer.equals(state.footer)) {
            return;
        }
        player.sendPlayerListHeaderAndFooter(parse(header), parse(footer));
        state.header = header;
        state.footer = footer;
    }

    private void applyTeam(Player player, PlayerState state, TabGroup group, PlaceholderContext context) {
        String prefix = prepare(player, Placeholders.apply(group.prefix(), context));
        String suffix = prepare(player, Placeholders.apply(group.suffix(), context));
        String teamName = TeamNames.forPlayer(group.priority(), player.getName());

        Team team = scoreboard.getTeam(teamName);
        boolean newTeam = team == null;
        if (newTeam) {
            team = scoreboard.registerNewTeam(teamName);
            createdTeams.add(teamName);
        }

        if (!teamName.equals(state.teamName)) {
            if (state.teamName != null) {
                removeTeamEntry(player.getName(), state.teamName);
            }
            team.addEntry(player.getName());
            state.teamName = teamName;
        } else if (!team.hasEntry(player.getName())) {
            team.addEntry(player.getName());
        }

        if (newTeam || !prefix.equals(state.prefix)) {
            team.prefix(parse(prefix));
            state.prefix = prefix;
        }
        if (newTeam || !suffix.equals(state.suffix)) {
            team.suffix(parse(suffix));
            state.suffix = suffix;
        }
        if (newTeam || !group.color().equals(state.color)) {
            team.color(group.color());
            state.color = group.color();
        }
    }

    private void removeTeamEntry(String entry, String teamName) {
        Team team = scoreboard.getTeam(teamName);
        if (team == null) {
            return;
        }
        team.removeEntry(entry);
        if (team.getEntries().isEmpty() && createdTeams.contains(teamName)) {
            team.unregister();
            createdTeams.remove(teamName);
        }
    }

    private String renderFrame(List<List<String>> frames, FrameCycler cycler, PlaceholderContext context) {
        if (frames.isEmpty()) {
            return "";
        }
        List<String> lines = frames.get(cycler.index());
        if (lines.isEmpty()) {
            return "";
        }
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < lines.size(); i++) {
            if (i > 0) {
                out.append('\n');
            }
            out.append(Placeholders.apply(lines.get(i), context));
        }
        return out.toString();
    }

    /**
     * Resolves PlaceholderAPI placeholders and handles legacy codes returned by them.
     */
    private String prepare(Player player, String text) {
        if (text.isEmpty()) {
            return "";
        }
        String rendered = placeholderApi ? PlaceholderApiHook.apply(player, text) : text;
        return placeholderApi ? LegacyToMiniMessage.convert(rendered) : rendered;
    }

    private Component parse(String text) {
        try {
            return miniMessage.deserialize(text);
        } catch (RuntimeException exception) {
            if (warnedTexts.size() < 8 && warnedTexts.add(text)) {
                plugin.getLogger().warning("Invalid MiniMessage text '" + text + "': " + exception.getMessage());
            }
            return Component.text(text);
        }
    }

    private String escape(String text) {
        return text == null || text.isEmpty() ? "" : miniMessage.escapeTags(text);
    }

    private static final class PlayerState {
        private String header;
        private String footer;
        private String teamName;
        private String prefix;
        private String suffix;
        private NamedTextColor color;
    }
}
