package dev.spa.litetab;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Set;
import net.kyori.adventure.text.format.NamedTextColor;
import org.junit.jupiter.api.Test;

class GroupResolverTest {

    private static final TabGroup ADMIN = new TabGroup("admin", 10, "A", "", NamedTextColor.RED);
    private static final TabGroup MOD = new TabGroup("mod", 100, "M", "", NamedTextColor.BLUE);
    private static final TabGroup DEFAULT = new TabGroup("default", 1000, "", "", NamedTextColor.GRAY);
    private static final List<TabGroup> GROUPS = List.of(ADMIN, MOD, DEFAULT);

    @Test
    void lowestPriorityWins() {
        assertEquals(ADMIN, GroupResolver.resolve(GROUPS, DEFAULT, granted("admin", "mod", "default")));
        assertEquals(MOD, GroupResolver.resolve(GROUPS, DEFAULT, granted("mod", "default")));
    }

    @Test
    void fallsBackToDefaultWhenNothingIsGranted() {
        assertSame(DEFAULT, GroupResolver.resolve(GROUPS, DEFAULT, granted()));
    }

    @Test
    void usesDefaultWhenItIsTheOnlyGrantedGroup() {
        assertSame(DEFAULT, GroupResolver.resolve(GROUPS, DEFAULT, granted("default")));
    }

    @Test
    void ignoresGroupsThatAreNotGranted() {
        assertEquals(MOD, GroupResolver.resolve(GROUPS, DEFAULT, granted("mod")));
    }

    @Test
    void tieBreaksByGroupName() {
        TabGroup alpha = new TabGroup("alpha", 10, "", "", NamedTextColor.RED);
        TabGroup beta = new TabGroup("beta", 10, "", "", NamedTextColor.RED);
        assertEquals(alpha, GroupResolver.resolve(List.of(beta, alpha), DEFAULT, granted("alpha", "beta")));
    }

    @Test
    void returnsBuiltInFallbackWhenNoGroupsAreConfigured() {
        TabGroup fallback = TabGroup.builtInDefault();
        assertSame(fallback, GroupResolver.resolve(List.of(), fallback, granted("admin")));
        assertEquals("default", fallback.name());
        assertEquals(1000, fallback.priority());
        assertTrue(fallback.permissionNode().equals("litetab.group.default"));
    }

    private static java.util.function.Predicate<String> granted(String... groups) {
        Set<String> nodes = Set.of(groups).stream()
                .map(group -> "litetab.group." + group)
                .collect(java.util.stream.Collectors.toUnmodifiableSet());
        return nodes::contains;
    }
}
