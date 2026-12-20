package io.github.itemrendererfix;

import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.config.ModConfigEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(ItemRendererFix.MODID)
public class ItemRendererFix {
    public static final String MODID = "itemrendererfix";

    public ItemRendererFix() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, ItemRendererFixConfig.SPEC);
        FMLJavaModLoadingContext.get().getModEventBus().addListener((ModConfigEvent event) -> {
            if (event.getConfig().getSpec() == ItemRendererFixConfig.SPEC) {
                ItemRendererFixConfig.invalidate();
            }
        });
    }
}
