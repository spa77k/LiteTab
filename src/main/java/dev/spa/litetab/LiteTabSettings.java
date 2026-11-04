package dev.spa.litetab;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.logging.Logger;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.configuration.ConfigurationSection;

/**
 * Validated, immutable configuration shared until the next reload.
 *
 * <p>Legacy colour codes are converted while loading, so the templates stored here only need
 * placeholder replacement and MiniMessage parsing afterwards.</p>
 */
public final class LiteTabSettings {

    public static final int DEFAULT_UPDATE_INTERVAL_TICKS = 20;
    private static final int DEFAULT_PRIORITY = 1000;

    private final int updateIntervalTicks;
    private final boolean headerFooterEnabled;
    private final List<List<String>> headerFrames;
    private final List<List<String>> footerFrames;
    private final boolean prefixesEnabled;
    private final List<TabGroup> groups;
    private final TabGroup defaultGroup;

    private LiteTabSettings(int updateIntervalTicks, boolean headerFooterEnabled,
            List<List<String>> headerFrames, List<List<String>> footerFrames, boolean prefixesEnabled,
            List<TabGroup> groups, TabGroup defaultGroup) {
        this.updateIntervalTicks = updateIntervalTicks;
        this.headerFooterEnabled = headerFooterEnabled;
        this.headerFrames = List.copyOf(headerFrames);
        this.footerFrames = List.copyOf(footerFrames);
        this.prefixesEnabled = prefixesEnabled;
        this.groups = List.copyOf(groups);
        this.defaultGroup = defaultGroup;
    }

    public static LiteTabSettings load(ConfigurationSection config, Logger logger) {
        Objects.requireNonNull(config, "config");
        Objects.requireNonNull(logger, "logger");

        int interval = interval(config, logger);
        boolean headerFooter = bool(config, "header-footer.enabled", true, logger);
        List<List<String>> headers = frames(config, "header-footer.header", logger);
        List<List<String>> footers = frames(config, "header-footer.footer", logger);
        boolean prefixes = bool(config, "prefixes.enabled", true, logger);

        List<TabGroup> groups = new ArrayList<>();
        TabGroup defaultGroup = TabGroup.builtInDefault();
        ConfigurationSection groupSection = config.getConfigurationSection("prefixes.groups");
        if (groupSection != null) {
            for (String name : groupSection.getKeys(false)) {
                ConfigurationSection section = groupSection.getConfigurationSection(name);
                if (section == null) {
                    logger.warning("Invalid prefixes.groups." + name + "; expected a section. Ignoring it.");
                    continue;
                }
                TabGroup group = group(name, section, logger);
                groups.add(group);
                if (name.equalsIgnoreCase("default")) {
                    defaultGroup = group;
                }
            }
        }

        return new LiteTabSettings(interval, headerFooter, headers, footers, prefixes, groups, defaultGroup);
    }

    public int updateIntervalTicks() {
        return updateIntervalTicks;
    }

    public boolean headerFooterEnabled() {
        return headerFooterEnabled;
    }

    public List<List<String>> headerFrames() {
        return headerFrames;
    }

    public List<List<String>> footerFrames() {
        return footerFrames;
    }

    public boolean prefixesEnabled() {
        return prefixesEnabled;
    }

    public List<TabGroup> groups() {
        return groups;
    }

    public TabGroup defaultGroup() {
        return defaultGroup;
    }

    private static TabGroup group(String name, ConfigurationSection section, Logger logger) {
        int priority = section.getInt("priority", DEFAULT_PRIORITY);
        String prefix = LegacyToMiniMessage.convert(string(section, "prefix", "", name, logger));
        String suffix = LegacyToMiniMessage.convert(string(section, "suffix", "", name, logger));
        NamedTextColor color = color(section.getString("name-color"), name, logger);
        return new TabGroup(name, priority, prefix, suffix, color);
    }

    private static NamedTextColor color(String configured, String group, Logger logger) {
        if (configured == null || configured.isBlank()) {
            return NamedTextColor.WHITE;
        }
        NamedTextColor color = NamedTextColor.NAMES.value(configured.trim().toLowerCase(Locale.ROOT));
        if (color == null) {
            logger.warning("Invalid name-color '" + configured + "' for group '" + group
                    + "'; expected a named colour such as red or gray. Using white.");
            return NamedTextColor.WHITE;
        }
        return color;
    }

    private static String string(ConfigurationSection section, String path, String fallback, String group,
            Logger logger) {
        Object value = section.get(path);
        if (value == null) {
            return fallback;
        }
        if (value instanceof String text) {
            return text;
        }
        logger.warning("Invalid prefixes.groups." + group + "." + path + " '" + value
                + "'; expected a string. Using an empty string.");
        return fallback;
    }

    private static int interval(ConfigurationSection config, Logger logger) {
        Object value = config.get("update-interval-ticks");
        if (value == null) {
            return DEFAULT_UPDATE_INTERVAL_TICKS;
        }
        if (value instanceof Number number && number.doubleValue() == Math.rint(number.doubleValue())
                && number.doubleValue() >= 1 && number.doubleValue() <= Integer.MAX_VALUE) {
            return number.intValue();
        }
        logger.warning("Invalid update-interval-ticks '" + value
                + "'; expected an integer of at least 1. Using " + DEFAULT_UPDATE_INTERVAL_TICKS + ".");
        return DEFAULT_UPDATE_INTERVAL_TICKS;
    }

    private static boolean bool(ConfigurationSection config, String path, boolean fallback, Logger logger) {
        Object value = config.get(path);
        if (value == null) {
            return fallback;
        }
        if (value instanceof Boolean result) {
            return result;
        }
        logger.warning("Invalid " + path + " '" + value + "'; expected true or false. Using " + fallback + ".");
        return fallback;
    }

    private static List<List<String>> frames(ConfigurationSection config, String path, Logger logger) {
        Object value = config.get(path);
        if (value == null) {
            return List.of();
        }
        if (!(value instanceof List<?> rawFrames)) {
            logger.warning("Invalid " + path + "; expected a list of frames. Using an empty list.");
            return List.of();
        }

        List<List<String>> frames = new ArrayList<>();
        int index = 0;
        for (Object rawFrame : rawFrames) {
            index++;
            List<String> lines = new ArrayList<>();
            if (rawFrame instanceof List<?> rawLines) {
                for (Object rawLine : rawLines) {
                    if (rawLine instanceof String line) {
                        lines.add(LegacyToMiniMessage.convert(line));
                    } else if (rawLine != null) {
                        lines.add(LegacyToMiniMessage.convert(String.valueOf(rawLine)));
                    }
                }
            } else if (rawFrame instanceof String line) {
                // A plain string is accepted as a single-line frame.
                lines.add(LegacyToMiniMessage.convert(line));
            } else {
                logger.warning("Invalid frame " + index + " at " + path
                        + "; expected a list of lines. Ignoring it.");
                continue;
            }
            if (!lines.isEmpty()) {
                frames.add(List.copyOf(lines));
            }
        }
        return List.copyOf(frames);
    }
}
