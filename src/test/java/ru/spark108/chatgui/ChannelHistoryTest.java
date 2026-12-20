package ru.spark108.chatgui;

import net.minecraft.client.gui.ChatLine;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.IChatComponent;
import org.junit.Test;
import ru.spark108.corechat.CatalogFixture;
import ru.spark108.corechat.Channel;
import ru.spark108.corechat.ChannelCatalog;
import ru.spark108.corechat.ChannelMessage;

import java.util.Collections;

import static org.junit.Assert.*;

public class ChannelHistoryTest {
    private final ChannelCatalog catalog = CatalogFixture.from(Collections.singletonMap("trade", "Торговля"));
    private final ChannelHistory history = new ChannelHistory(catalog);

    private ChatLine receive(Channel channel, int id) {
        IChatComponent message = new ChatComponentText("[Мир] Одно и то же сообщение");
        if (channel != null) ChannelMessage.mark(channel, message);
        ChatLine line = new ChatLine(25, message, id);
        history.add(ChannelMessage.channelOf(message).id, line);
        return line;
    }

    @Test public void metadataWinsOverTextAndKeepsOriginalComponentAndAge() {
        ChatLine local = receive(Channel.LOCAL, 0);
        ChatLine system = receive(null, 0);
        assertArrayEquals(new Object[] {system, local}, history.visible().toArray());
        history.select("system");
        assertSame(system, history.visible().iterator().next());
        history.select("local");
        ChatLine saved = history.visible().iterator().next();
        assertSame(local.func_151461_a(), saved.func_151461_a());
        assertEquals(25, saved.getUpdatedCounter());
        history.select("world");
        assertTrue(history.visible().isEmpty());
    }

    @Test public void onlyMessagesOutsideSelectionSetIndicators() {
        receive(Channel.LOCAL, 0);
        assertFalse(history.unread("local"));
        history.select("world");
        receive(Channel.WORLD, 0);
        receive(Channel.LOCAL, 0);
        receive(catalog.find("trade"), 0);
        assertFalse(history.unread("world"));
        assertTrue(history.unread("local"));
        assertEquals(1, history.visible().size());
        history.select("local");
        assertFalse(history.unread("local"));
        assertTrue(history.unread("trade"));
        history.select("all");
        assertEquals(4, history.visible().size());
        assertFalse(history.unread("trade"));
    }

    @Test public void renamedAndRemovedChannelsHandleActiveSelection() {
        ChatLine sale = receive(catalog.find("trade"), 0);
        history.select("trade");
        assertFalse(history.update(CatalogFixture.from(Collections.singletonMap("trade", "Рынок"))));
        assertEquals("Рынок", history.catalog().find(history.selected()).label);
        assertSame(sale, history.visible().iterator().next());
        assertTrue(history.update(ChannelCatalog.client()));
        assertEquals("all", history.selected());
        assertFalse(history.select("trade"));
        assertSame(sale, history.visible().iterator().next());
        history.update(catalog);
        history.select("trade");
        assertTrue(history.visible().isEmpty());
    }

    @Test public void replacementAndDeletionWorkAcrossChannels() {
        receive(Channel.LOCAL, 41);
        ChatLine replacement = receive(Channel.WORLD, 41);
        assertArrayEquals(new Object[] {replacement}, history.visible().toArray());
        history.select("local");
        assertTrue(history.visible().isEmpty());
        history.delete(41);
        history.select("world");
        assertTrue(history.visible().isEmpty());
        history.select("all");
        assertTrue(history.visible().isEmpty());
    }

    @Test public void noisyChannelsCannotEvictQuietHistoryAndClearResetsEverything() {
        ChatLine quiet = receive(Channel.LOCAL, 0);
        for (int i = 0; i < 145; i++) receive(Channel.WORLD, 0);
        assertEquals(100, history.visible().size());
        history.select("world");
        assertEquals(100, history.visible().size());
        history.select("local");
        assertSame(quiet, history.visible().iterator().next());
        receive(Channel.WORLD, 0);
        history.clear();
        assertEquals("all", history.selected());
        assertTrue(history.visible().isEmpty());
        assertFalse(history.unread("world"));
        for (Channel channel : catalog.values()) {
            history.select(channel.id);
            assertTrue(history.visible().isEmpty());
        }
    }
}
