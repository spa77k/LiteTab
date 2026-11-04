package dev.spa.litetab;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class TeamNamesTest {

    @Test
    void formatsPriorityAndPlayerName() {
        assertEquals("lt0010_Steve", TeamNames.forPlayer(10, "Steve"));
        assertEquals("lt1000_Alex", TeamNames.forPlayer(1000, "Alex"));
    }

    @Test
    void padsPriorityToFourDigits() {
        assertEquals("lt0000_Steve", TeamNames.forPlayer(0, "Steve"));
        assertEquals("lt0001_Steve", TeamNames.forPlayer(1, "Steve"));
        assertEquals("lt0100_Steve", TeamNames.forPlayer(100, "Steve"));
    }

    @Test
    void sortsLexicographicallyByPriority() {
        String low = TeamNames.forPlayer(10, "Zed");
        String high = TeamNames.forPlayer(1000, "Alex");
        assertTrueLess(low, high);
    }

    @Test
    void keepsPlayersWithEqualPriorityDistinct() {
        assertEquals("lt0100_Steve", TeamNames.forPlayer(100, "Steve"));
        assertEquals("lt0100_Alex", TeamNames.forPlayer(100, "Alex"));
    }

    private static void assertTrueLess(String first, String second) {
        if (first.compareTo(second) >= 0) {
            throw new AssertionError("Expected '" + first + "' to sort before '" + second + "'");
        }
    }
}
