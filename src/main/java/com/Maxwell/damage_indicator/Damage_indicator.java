package com.Maxwell.damage_indicator;

import com.Maxwell.damage_indicator.Config.ModConfig;
import com.Maxwell.damage_indicator.Misc.ModConfigScreen;
import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;

@Mod(Damage_indicator.MODID)
public class Damage_indicator {
    public static final String MODID = "damage_indicator";

    public Damage_indicator() {
        ModLoadingContext.get().registerConfig(net.minecraftforge.fml.config.ModConfig.Type.CLIENT, ModConfig.Client.SPEC, "damage_indicator-client.toml");
        ModLoadingContext.get().registerExtensionPoint(ConfigScreenHandler.ConfigScreenFactory.class, () ->
                new ConfigScreenHandler.ConfigScreenFactory((minecraft, screen) -> new ModConfigScreen(screen))
        );
    }
}