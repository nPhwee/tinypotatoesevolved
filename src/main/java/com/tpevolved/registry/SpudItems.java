package com.tpevolved.registry;

import com.tpevolved.TinyPotatoEvolved;
import com.tpevolved.block.CompressedTinyPotatoBlock;
import com.tpevolved.item.CompressedPotatoBlockItem;
import com.tpevolved.item.RainbowBarfBlockItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.ArrayList;
import java.util.List;

public class SpudItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, TinyPotatoEvolved.MODID);

    public static final List<RegistryObject<BlockItem>> COMPRESSED_POTATO_ITEMS = new ArrayList<>();

    static {
        for (int level = 1; level <= 8; level++) {
            RegistryObject<CompressedTinyPotatoBlock> blockRef = SpudBlocks.COMPRESSED_POTATOES.get(level - 1);

            if (level == 8) {
                
                COMPRESSED_POTATO_ITEMS.add(
                        ITEMS.register("compressed_tiny_potato_" + level,
                                () -> new RainbowBarfBlockItem(blockRef.get(), new Item.Properties()))
                );
            } else {
                
                COMPRESSED_POTATO_ITEMS.add(
                        ITEMS.register("compressed_tiny_potato_" + level,
                                () -> new CompressedPotatoBlockItem(blockRef.get(), new Item.Properties()))
                );
            }
        }
    }
}
