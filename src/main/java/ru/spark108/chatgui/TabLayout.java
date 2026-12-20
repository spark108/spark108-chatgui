package ru.spark108.chatgui;

import java.util.ArrayList;
import java.util.List;

/** Pages always include the first tab. Reserve arrow space only if the tabs overflow. */
final class TabLayout {
    static final int ARROW = 15;
    static final int GAP = 1;
    final List<Integer> starts = new ArrayList<>();
    final int[] widths;

    TabLayout(int width, int[] preferred) {
        widths = preferred.clone();
        int total = -GAP;
        for (int w : widths) total += w + GAP;
        starts.add(1);
        if (total <= width) return;

        int room = width - widths[0] - GAP - 2 * (ARROW + GAP);
        int remaining = room;
        for (int i = 1; i < widths.length; i++) {
            widths[i] = Math.min(widths[i], room);
            if (widths[i] > remaining) {
                starts.add(i);
                remaining = room;
            }
            remaining -= widths[i] + GAP;
        }
    }

    int end(int page) {
        return page + 1 == starts.size() ? widths.length : starts.get(page + 1);
    }

    int pageOf(int index) {
        for (int page = 0; page < starts.size(); page++) {
            if (index < end(page)) return page;
        }
        return 0;
    }
}
