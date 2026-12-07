package org.example.pocketmath.text;

import static org.junit.Assert.assertEquals;

import java.util.Locale;
import org.junit.Test;

public class TextToolsTest {

    @Test
    public void cleanUpTrimsCollapsesAndKeepsParagraphs() {
        assertEquals("one two\nthree\n\nfour",
                TextTools.cleanUp("  one \t two  \r\nthree\n\n\n\n   four   \n\n"));
        assertEquals("", TextTools.cleanUp(" \n\t\n"));
    }

    @Test
    public void caseConversionsRespectTheLocale() {
        assertEquals("TITLE", TextTools.upperCase("title", Locale.ENGLISH));
        assertEquals("TİTLE", TextTools.upperCase("title", Locale.forLanguageTag("tr")));
        assertEquals("Hello World, It's 2016", TextTools.titleCase("hELLO wORLD, it's 2016", Locale.ENGLISH));
        assertEquals("École Élémentaire", TextTools.titleCase("école élémentaire", Locale.FRENCH));
    }

    @Test
    public void removesDuplicateLinesKeepingFirstOccurrences() {
        assertEquals("b\na\n\nc", TextTools.removeDuplicateLines("b\na\nb\n\nc\na\n"));
        assertEquals("only", TextTools.removeDuplicateLines("only"));
    }

    @Test
    public void statsCountCodePointsWordsAndLines() {
        TextStats stats = TextStats.of("Don't panic 😀\nsecond line");
        assertEquals(4, stats.words);
        assertEquals(25, stats.characters);
        assertEquals(2, stats.lines);
        assertEquals(0, TextStats.of("").lines);
        assertEquals(0, TextStats.of("").words);
    }
}
