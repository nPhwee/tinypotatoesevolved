package com.tpevolved;

import com.mojang.logging.LogUtils;
import com.tpevolved.client.renderer.CompressedPotatoRenderer;
import com.tpevolved.event.PotatoEvents;
import com.tpevolved.registry.SpudBlocks;
import com.tpevolved.registry.SpudBlockEntities;
import com.tpevolved.registry.SpudItems;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import org.slf4j.Logger;

@Mod(TinyPotatoEvolved.MODID)
public class TinyPotatoEvolved {
    public static final String MODID = "tinypotatoevolved";
    public static final Logger LOGGER = LogUtils.getLogger();

    public TinyPotatoEvolved() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();

        SpudBlocks.BLOCKS.register(modBus);
        SpudItems.ITEMS.register(modBus);
        SpudBlockEntities.BLOCK_ENTITIES.register(modBus);

        if (FMLEnvironment.dist == Dist.CLIENT) {
            modBus.addListener(this::registerRenderers);
        }

        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(PotatoEvents.class);
    }

    private void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(SpudBlockEntities.COMPRESSED_TINY_POTATO.get(),
                ctx -> new CompressedPotatoRenderer(ctx));
    }
}
