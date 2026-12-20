package ru.spark108.chatgui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.resources.I18n;
import ru.spark108.corechat.Channel;
import ru.spark108.corechat.ChannelCatalog;

import java.util.ArrayList;
import java.util.List;

/** Leave one GUI pixel on both sides of the bar in vanilla's 14-pixel gap. */
final class ChannelBar extends GuiButton {
    private static final int BACK = -2, NEXT = -3, NONE = -1;
    private static final int ACCENT = 0xff63ebce, NEW = 0xffffb354;
    private final TabbedChat chat;
    private final List<String> ids = new ArrayList<>();
    private final List<String> labels = new ArrayList<>();
    private ChannelCatalog catalog;
    private TabLayout layout;
    private int page;

    ChannelBar(TabbedChat chat, int screenWidth, int screenHeight) {
        super(-10801, 2, screenHeight - 27, Math.min(screenWidth - 4, Math.max(220, chat.func_146228_f())), 12, "");
        this.chat = chat;
    }

    private void prepare(FontRenderer font) {
        chat.syncCatalog();
        if (catalog == chat.history.catalog()) return;
        catalog = chat.history.catalog();
        ids.clear();
        labels.clear();
        ids.add(ChannelHistory.ALL);
        labels.add(I18n.format("spark108chatgui.all"));
        for (Channel channel : catalog.values()) {
            ids.add(channel.id);
            boolean builtin = channel == Channel.SYSTEM || channel == Channel.WORLD || channel == Channel.LOCAL;
            labels.add(builtin ? I18n.format("spark108chatgui." + channel.id) : channel.label);
        }
        int[] widths = new int[ids.size()];
        for (int i = 0; i < widths.length; i++) {
            widths[i] = Math.min(110, Math.max(32, font.getStringWidth(labels.get(i)) + 18));
        }
        layout = new TabLayout(width, widths);
        page = layout.pageOf(ids.indexOf(chat.history.selected()));
    }

    private int hit(int x, int y) {
        if (y < yPosition || y >= yPosition + height || x < xPosition || x >= xPosition + width) return NONE;
        int left = xPosition;
        for (int i = 0; i < layout.end(page); i = i == 0 ? layout.starts.get(page) : i + 1) {
            if (x >= left && x < left + layout.widths[i]) return i;
            left += layout.widths[i] + TabLayout.GAP;
        }
        if (layout.starts.size() > 1) {
            int right = xPosition + width;
            if (x >= right - TabLayout.ARROW) return NEXT;
            if (x >= right - 2 * TabLayout.ARROW - TabLayout.GAP && x < right - TabLayout.ARROW - TabLayout.GAP)
                return BACK;
        }
        return NONE;
    }

    @Override public boolean mousePressed(Minecraft mc, int x, int y) {
        if (!enabled || !visible) return false;
        prepare(mc.fontRenderer);
        int target = hit(x, y);
        if (target == NONE) return false;
        if (target == BACK || target == NEXT) {
            page = Math.floorMod(page + (target == BACK ? -1 : 1), layout.starts.size());
        } else {
            chat.select(ids.get(target));
            if (target == 0) page = 0;
        }
        return true;
    }

    @Override public void drawButton(Minecraft mc, int mouseX, int mouseY) {
        if (!visible) return;
        FontRenderer font = mc.fontRenderer;
        prepare(font);
        int hovered = hit(mouseX, mouseY);
        int left = xPosition;
        int top = yPosition;
        String tip = null;
        for (int i = 0; i < layout.end(page); i = i == 0 ? layout.starts.get(page) : i + 1) {
            int w = layout.widths[i];
            String id = ids.get(i);
            boolean selected = id.equals(chat.history.selected());
            boolean unread = chat.history.unread(id);
            drawRect(left, top, left + w, top + height, selected ? 0xf018494a : hovered == i ? 0xec334555 : 0xda101822);
            if (selected) drawRect(left, top + height - 1, left + w, top + height, ACCENT);
            String label = labels.get(i);
            if (font.getStringWidth(label) > w - 14) {
                label = font.trimStringToWidth(label, w - 14 - font.getStringWidth("...")) + "...";
            }
            if (i == hovered && (i > 3 || !label.equals(labels.get(i)))) tip = labels.get(i) + "  [" + id + "]";
            int x = left + (w - font.getStringWidth(label)) / 2;
            font.drawStringWithShadow(label, x, top + 2, selected ? ACCENT : hovered == i ? 0xffffffff : 0xffd0dce5);
            if (unread) drawRect(left + w - 6, top + 5, left + w - 3, top + 8, NEW);
            left += w + TabLayout.GAP;
        }
        if (layout.starts.size() > 1) {
            int right = xPosition + width;
            arrow(font, right - 2 * TabLayout.ARROW - TabLayout.GAP, BACK, hovered, "<");
            arrow(font, right - TabLayout.ARROW, NEXT, hovered, ">");
        }
        if (tip != null) {
            String text = font.trimStringToWidth(tip, width - 8);
            int w = font.getStringWidth(text) + 8;
            int x = Math.min(mouseX, xPosition + width - w);
            drawRect(x, top - 15, x + w, top - 2, 0xf4101822);
            font.drawStringWithShadow(text, x + 4, top - 13, 0xffdae7f0);
        }
    }

    private void arrow(FontRenderer font, int x, int action, int hovered, String label) {
        drawRect(x, yPosition, x + TabLayout.ARROW, yPosition + height, action == hovered ? 0xec334555 : 0xda101822);
        drawCenteredString(font, label, x + TabLayout.ARROW / 2, yPosition + 2, ACCENT);
    }
}
