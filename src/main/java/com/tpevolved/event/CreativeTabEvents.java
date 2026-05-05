package com.tpevolved.event;

import com.tpevolved.TinyPotatoEvolved;
import com.tpevolved.registry.SpudItems;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = TinyPotatoEvolved.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class CreativeTabEvents {

    
    private static final ResourceKey<CreativeModeTab> BOTANIA_TAB =
            ResourceKey.create(Registries.CREATIVE_MODE_TAB,
                    new ResourceLocation("botania", "botania"));

    @SubscribeEvent
    public static void buildTabContents(BuildCreativeModeTabContentsEvent event) {
        
        if (event.getTabKey().equals(BOTANIA_TAB)
                || event.getTabKey().equals(CreativeModeTabs.TOOLS_AND_UTILITIES)) {

            boolean isBotaniaTab = event.getTabKey().equals(BOTANIA_TAB);

            
            
            
            if (!isBotaniaTab) {
                try {
                    
                    Class.forName("vazkii.botania.common.item.BotaniaItems");
                    return; 
                } catch (ClassNotFoundException ignored) {
                    
                }
            }

            SpudItems.COMPRESSED_POTATO_ITEMS.forEach(ro ->
                    event.accept(ro.get())
            );
        }
    }
}
