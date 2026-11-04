package dev.spa.litetab;

import java.util.Collection;
import java.util.function.Predicate;

/**
 * Chooses a player's group from the configured groups.
 */
public final class GroupResolver {

    private GroupResolver() {
    }

    /**
     * Returns the group with the lowest priority among the groups whose permission node is
     * explicitly granted. When no group is granted, {@code fallback} is returned.
     *
     * @param groups   configured groups
     * @param fallback group used when nothing is granted, normally {@code default}
     * @param granted  tests whether a permission node is explicitly granted
     * @return the resolved group, never {@code null}
     */
    public static TabGroup resolve(Collection<TabGroup> groups, TabGroup fallback, Predicate<String> granted) {
        TabGroup best = null;
        for (TabGroup group : groups) {
            if (!granted.test(group.permissionNode())) {
                continue;
            }
            if (best == null
                    || group.priority() < best.priority()
                    || (group.priority() == best.priority() && group.name().compareTo(best.name()) < 0)) {
                best = group;
            }
        }
        return best != null ? best : fallback;
    }
}
