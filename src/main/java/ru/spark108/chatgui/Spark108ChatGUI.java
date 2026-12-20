package ru.spark108.chatgui;

import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.event.FMLInitializationEvent;

@Mod(modid = "spark108chatgui", name = "Spark108-ChatGUI", version = "@VERSION@",
        acceptedMinecraftVersions = "[1.7.10]", acceptableRemoteVersions = "*",
        dependencies = "required-after:spark108corechat@[1.0.0,)")
public final class Spark108ChatGUI {
    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        if (event.getSide().isClient()) ClientEvents.register();
    }
}
