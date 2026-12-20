package ru.spark108.chatgui;

import cpw.mods.fml.relauncher.ReflectionHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ChatLine;
import net.minecraft.client.gui.GuiNewChat;
import net.minecraft.util.IChatComponent;
import org.apache.logging.log4j.LogManager;
import ru.spark108.corechat.ChannelCatalog;
import ru.spark108.corechat.ChannelMessage;

import java.util.List;

/** Reuse the vanilla renderer, scroll state, text wrapping and link hit testing. */
final class TabbedChat extends GuiNewChat {
    final ChannelHistory history = new ChannelHistory(ChannelCatalog.client());
    private final Minecraft client;
    private final List<ChatLine> lines;
    private boolean refreshing;

    TabbedChat(Minecraft client, GuiNewChat previous) {
        super(client);
        this.client = client;
        lines = originals(this);
        List<ChatLine> existing = originals(previous);
        for (int i = existing.size() - 1; i >= 0; i--) {
            ChatLine line = existing.get(i);
            history.add(ChannelMessage.channelOf(line.func_151461_a()).id, line);
        }
        for (Object sent : previous.getSentMessages()) addToSentMessages((String) sent);
        if (!existing.isEmpty()) restore();
    }

    private static List<ChatLine> originals(GuiNewChat chat) {
        return ReflectionHelper.getPrivateValue(GuiNewChat.class, chat, "chatLines", "field_146252_h");
    }

    void syncCatalog() {
        if (history.update(ChannelCatalog.client())) restore();
    }

    void select(String id) {
        if (history.select(id)) restore();
    }

    private void restore() {
        lines.clear();
        lines.addAll(history.visible());
        refreshChat();
    }

    @Override public void refreshChat() {
        // 1.7.10 replays each original through deleteChatLine(id) during reflow.
        refreshing = true;
        try {
            super.refreshChat();
        } finally {
            refreshing = false;
        }
    }

    @Override public void printChatMessageWithOptionalDeletion(IChatComponent message, int id) {
        syncCatalog();
        String channel = history.catalog().resolve(ChannelMessage.channelOf(message).id).id;
        if (history.accepts(channel)) {
            super.printChatMessageWithOptionalDeletion(message, id);
        } else {
            if (id != 0) super.deleteChatLine(id);
            // Hidden messages still belong in the normal client log, exactly once.
            LogManager.getLogger(GuiNewChat.class).info("[CHAT] " + message.getUnformattedText());
        }
        history.add(channel, new ChatLine(client.ingameGUI.getUpdateCounter(), message, id));
    }

    @Override public void deleteChatLine(int id) {
        if (refreshing) return;
        super.deleteChatLine(id);
        history.delete(id);
    }

    @Override public void clearChatMessages() {
        super.clearChatMessages();
        resetScroll();
        history.clear();
    }
}
