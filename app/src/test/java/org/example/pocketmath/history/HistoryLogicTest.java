package org.example.pocketmath.history;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import org.junit.Test;

public class HistoryLogicTest {

    @Test
    public void searchIgnoresSpacingGroupingAndSymbolSpelling() {
        String row = HistorySearch.indexText("1000 × 3 − 1", "2,999");
        for (String query : new String[] {"1000*3", "1,000 × 3", "= 2999", "-1"}) {
            assertTrue(query, row.contains(HistorySearch.normalize(query)));
        }
        assertEquals("%5\\%%", HistorySearch.likePattern("5%"));
    }

    @Test
    public void upgradingFromVersionOneOnlyAddsTheColumn() {
        assertEquals(2, Schema.statements(0, Schema.VERSION).size());
        assertEquals(1, Schema.statements(1, 2).size());
        assertTrue(Schema.statements(1, 2).get(0).startsWith("ALTER TABLE history ADD COLUMN search_text"));
        assertTrue(Schema.statements(2, 2).isEmpty());
    }

    @Test
    public void csvQuotesFieldsAndDefusesFormulas() {
        String csv = HistoryExport.csv(Arrays.asList(new HistoryEntry(1, "-2+3", "1", 0)));
        assertEquals("expression,result,created_at\r\n\"'-2+3\",\"1\",1970-01-01T00:00:00Z\r\n", csv);
        assertEquals("1+1 = 2\n", HistoryExport.text(Arrays.asList(new HistoryEntry(1, "1+1", "2", 0))));
    }
}
