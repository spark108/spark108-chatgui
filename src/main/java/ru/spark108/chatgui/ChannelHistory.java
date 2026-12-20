package ru.spark108.chatgui;

import net.minecraft.client.gui.ChatLine;
import ru.spark108.corechat.Channel;
import ru.spark108.corechat.ChannelCatalog;

import java.util.ArrayDeque;
import java.util.Collection;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/** Histories hold the original components. Wrapping them would lose CoreChat's identity key. */
final class ChannelHistory {
    static final String ALL = "all";
    private static final int LIMIT = 100;
    private final Map<String, Deque<ChatLine>> messages = new HashMap<>();
    private final Set<String> unread = new HashSet<>();
    private ChannelCatalog catalog;
    private String selected = ALL;

    ChannelHistory(ChannelCatalog catalog) {
        update(catalog);
    }

    String selected() { return selected; }
    ChannelCatalog catalog() { return catalog; }
    Collection<ChatLine> visible() { return messages.get(selected); }
    boolean unread(String id) { return unread.contains(id); }

    /** A removed channel's older messages remain in All. IDs survive label changes. */
    boolean update(ChannelCatalog next) {
        if (catalog == next) return false;
        catalog = next;
        messages.keySet().removeIf(id -> !ALL.equals(id) && next.find(id) == null);
        messages.computeIfAbsent(ALL, id -> new ArrayDeque<>());
        for (Channel channel : next.values()) {
            messages.computeIfAbsent(channel.id, id -> new ArrayDeque<>());
        }
        unread.retainAll(messages.keySet());
        return !messages.containsKey(selected) && select(ALL);
    }

    boolean select(String id) {
        if (selected.equals(id) || !messages.containsKey(id)) return false;
        selected = id;
        if (ALL.equals(id)) unread.clear();
        else unread.remove(id);
        return true;
    }

    boolean accepts(String id) {
        return ALL.equals(selected) || selected.equals(id);
    }

    void add(String channel, ChatLine line) {
        if (line.getChatLineID() != 0) delete(line.getChatLineID());
        String id = catalog.resolve(channel).id;
        push(messages.get(ALL), line);
        push(messages.get(id), line);
        if (!accepts(id)) unread.add(id);
    }

    private static void push(Deque<ChatLine> lines, ChatLine line) {
        lines.addFirst(line);
        if (lines.size() > LIMIT) lines.removeLast();
    }

    void delete(int id) {
        messages.forEach((channel, lines) -> {
            lines.removeIf(line -> line.getChatLineID() == id);
            if (lines.isEmpty()) unread.remove(channel);
        });
    }

    void clear() {
        messages.values().forEach(Deque::clear);
        unread.clear();
        selected = ALL;
    }
}
