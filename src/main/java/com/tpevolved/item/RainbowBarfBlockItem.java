package com.tpevolved.item;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;


public class RainbowBarfBlockItem extends CompressedPotatoBlockItem {

    public RainbowBarfBlockItem(Block block, Properties props) {
        super(block, props);
    }

    @Override
    public Component getName(ItemStack stack) {
        
        float hue = (System.currentTimeMillis() / 2000f) % 1f;
        int rgb = Mth.hsvToRgb(hue, 0.9f, 1f);

        Component base = super.getName(stack);
        return Component.literal(base.getString())
                .withStyle(Style.EMPTY.withColor(TextColor.fromRgb(rgb)));
    }
}
