package dev.spa.litetab;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class LegacyToMiniMessageTest {

    @Test
    void convertsColourCodes() {
        assertEquals("<black>0<dark_blue>1<dark_green>2<dark_aqua>3", LegacyToMiniMessage.convert("&00&11&22&33"));
        assertEquals("<dark_red>4<dark_purple>5<gold>6<gray>7", LegacyToMiniMessage.convert("&44&55&66&77"));
        assertEquals("<dark_gray>8<blue>9<green>a<aqua>b", LegacyToMiniMessage.convert("&88&99&aa&bb"));
        assertEquals("<red>c<light_purple>d<yellow>e<white>f", LegacyToMiniMessage.convert("&cc&dd&ee&ff"));
    }

    @Test
    void convertsFormattingCodes() {
        assertEquals("<obfuscated>x<bold>x<strikethrough>x<underlined>x<italic>x",
                LegacyToMiniMessage.convert("&kx&lx&mx&nx&ox"));
    }

    @Test
    void convertsReset() {
        assertEquals("<reset>plain", LegacyToMiniMessage.convert("&rplain"));
    }

    @Test
    void convertsHexColoursInLowerCase() {
        assertEquals("<#ff0000>red", LegacyToMiniMessage.convert("&#FF0000red"));
        assertEquals("<#5ee7df>cyan", LegacyToMiniMessage.convert("&#5EE7DFcyan"));
    }

    @Test
    void convertsSectionSignCodes() {
        assertEquals("<red>red <bold>bold <#00ff00>hex",
                LegacyToMiniMessage.convert("\u00A7cred \u00A7lbold \u00A7#00ff00hex"));
    }

    @Test
    void acceptsUpperCaseCodes() {
        assertEquals("<green>Green<bold>Bold", LegacyToMiniMessage.convert("&AGreen&LBold"));
    }

    @Test
    void leavesTextWithoutCodesUnchanged() {
        String text = "Hello <gradient:#5ee7df:#b490ca>world</gradient> & more";
        assertEquals(text, LegacyToMiniMessage.convert(text));
    }

    @Test
    void leavesUnknownAndMalformedCodesUnchanged() {
        assertEquals("&z & &", LegacyToMiniMessage.convert("&z & &"));
        assertEquals("&#GG0000", LegacyToMiniMessage.convert("&#GG0000"));
        assertEquals("&#12345", LegacyToMiniMessage.convert("&#12345"));
    }

    @Test
    void handlesNullAndEmptyInput() {
        assertEquals("", LegacyToMiniMessage.convert(null));
        assertEquals("", LegacyToMiniMessage.convert(""));
    }
}
