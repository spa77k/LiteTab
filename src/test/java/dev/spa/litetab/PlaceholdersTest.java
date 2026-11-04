package dev.spa.litetab;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class PlaceholdersTest {

    private static final PlaceholderContext CONTEXT = new PlaceholderContext(
            "Steve", "Steve the Brave", 3, 20, 42, "world_nether", 19.94, "admin");

    @Test
    void replacesEveryBuiltInPlaceholder() {
        assertEquals("Steve|Steve the Brave|3|20|42|world_nether|19.9|admin",
                Placeholders.apply("%player%|%displayname%|%online%|%max%|%ping%|%world%|%tps%|%group%",
                        CONTEXT));
    }

    @Test
    void replacesAdjacentAndRepeatedPlaceholders() {
        assertEquals("SteveSteve", Placeholders.apply("%player%%player%", CONTEXT));
        assertEquals("3/20", Placeholders.apply("%online%/%max%", CONTEXT));
    }

    @Test
    void leavesUnknownPlaceholdersUntouched() {
        assertEquals("Hello %unknown% Steve", Placeholders.apply("Hello %unknown% %player%", CONTEXT));
    }

    @Test
    void capsTpsAtTwenty() {
        assertEquals("20.0", Placeholders.apply("%tps%", contextWithTps(25.0)));
        assertEquals("20.0", Placeholders.apply("%tps%", contextWithTps(20.0)));
        assertEquals("20.0", Placeholders.apply("%tps%", contextWithTps(Double.NaN)));
        assertEquals("0.0", Placeholders.apply("%tps%", contextWithTps(0.0)));
    }

    @Test
    void formatsTpsWithOneDecimal() {
        assertEquals("19.9", Placeholders.formatTps(19.94));
        assertEquals("19.9", Placeholders.formatTps(19.9));
        assertEquals("20.0", Placeholders.formatTps(19.96));
    }

    @Test
    void handlesNullAndTextWithoutPlaceholders() {
        assertEquals("", Placeholders.apply(null, CONTEXT));
        assertEquals("plain text", Placeholders.apply("plain text", CONTEXT));
    }

    private static PlaceholderContext contextWithTps(double tps) {
        return new PlaceholderContext(CONTEXT.player(), CONTEXT.displayName(), CONTEXT.online(), CONTEXT.max(),
                CONTEXT.ping(), CONTEXT.world(), tps, CONTEXT.group());
    }
}
