package ru.spark108.chatgui;

import org.junit.Test;
import java.util.Arrays;
import static org.junit.Assert.*;

public class TabLayoutTest {
    @Test public void exactFitNeedsNoArrows() {
        TabLayout layout = new TabLayout(203, new int[] {32, 60, 38, 70});
        assertEquals(1, layout.starts.size());
        assertEquals(4, layout.end(0));
    }

    @Test public void allServerTabsAreReachableEvenAtMinimumWidth() {
        int[] widths = new int[68];
        Arrays.fill(widths, 110);
        widths[0] = 32;
        for (int width = 220; width <= 320; width++) {
            TabLayout layout = new TabLayout(width, widths);
            int next = 1;
            for (int page = 0; page < layout.starts.size(); page++) {
                assertEquals(next, layout.starts.get(page).intValue());
                int occupied = widths[0] + 2 * (TabLayout.ARROW + TabLayout.GAP);
                while (next < layout.end(page)) {
                    assertEquals(page, layout.pageOf(next));
                    occupied += layout.widths[next++] + TabLayout.GAP;
                }
                assertTrue(occupied <= width);
            }
            assertEquals(68, next);
        }
    }
}
