package com.tpevolved.item;

import com.tpevolved.client.renderer.CompressedPotatoISTER;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.function.Consumer;


public class CompressedPotatoBlockItem extends BlockItem {

    public CompressedPotatoBlockItem(Block block, Properties props) {
        super(block, props);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            
            
            private CompressedPotatoISTER ister;

            @Override
            public CompressedPotatoISTER getCustomRenderer() {
                if (ister == null) ister = new CompressedPotatoISTER();
                return ister;
            }
        });
    }
}
