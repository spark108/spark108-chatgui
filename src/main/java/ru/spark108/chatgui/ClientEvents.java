package ru.spark108.chatgui;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.common.network.FMLNetworkEvent;
import cpw.mods.fml.relauncher.ReflectionHelper;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.gui.GuiIngame;
import net.minecraft.client.gui.GuiNewChat;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.common.MinecraftForge;
import org.apache.logging.log4j.LogManager;

@SideOnly(Side.CLIENT)
public final class ClientEvents {
    private GuiIngame installedOn;
    private volatile boolean disconnected;

    static void register() {
        ClientEvents events = new ClientEvents();
        MinecraftForge.EVENT_BUS.register(events);
        FMLCommonHandler.instance().bus().register(events);
    }

    @SubscribeEvent
    public void disconnect(FMLNetworkEvent.ClientDisconnectionFromServerEvent event) {
        // The FML callback may run on Netty's thread.
        disconnected = true;
    }

    @SubscribeEvent
    public void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.START) return;
        Minecraft mc = Minecraft.getMinecraft();
        GuiIngame hud = mc.ingameGUI;
        if (hud == null) return;
        if (hud != installedOn) {
            installedOn = hud;
            GuiNewChat previous = hud.getChatGUI();
            if (previous.getClass() == GuiNewChat.class) {
                try {
                    ReflectionHelper.setPrivateValue(GuiIngame.class, hud, new TabbedChat(mc, previous),
                            "persistantChatGUI", "field_73840_e");
                } catch (RuntimeException error) {
                    LogManager.getLogger("Spark108-ChatGUI").error("Could not install chat tabs", error);
                }
            } else if (!(previous instanceof TabbedChat)) {
                LogManager.getLogger("Spark108-ChatGUI").warn("Keeping existing chat renderer {}", previous.getClass());
            }
        }
        if (hud.getChatGUI() instanceof TabbedChat) {
            TabbedChat chat = (TabbedChat) hud.getChatGUI();
            if (disconnected) {
                disconnected = false;
                chat.clearChatMessages();
            }
            chat.syncCatalog();
        }
    }

    @SuppressWarnings("unchecked")
    @SubscribeEvent
    public void open(GuiScreenEvent.InitGuiEvent.Post event) {
        if (!(event.gui instanceof GuiChat)) return;
        GuiNewChat chat = Minecraft.getMinecraft().ingameGUI.getChatGUI();
        if (chat instanceof TabbedChat) {
            event.buttonList.add(new ChannelBar((TabbedChat) chat, event.gui.width, event.gui.height));
        }
    }
}
