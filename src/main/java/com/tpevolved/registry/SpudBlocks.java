package com.tpevolved.registry;

import com.tpevolved.TinyPotatoEvolved;
import com.tpevolved.block.CompressedTinyPotatoBlock;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.ArrayList;
import java.util.List;

public class SpudBlocks {
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, TinyPotatoEvolved.MODID);

    public static final List<RegistryObject<CompressedTinyPotatoBlock>> COMPRESSED_POTATOES = new ArrayList<>();

    static {
        for (int level = 1; level <= 8; level++) {
            final int lvl = level;
            COMPRESSED_POTATOES.add(
                    BLOCKS.register("compressed_tiny_potato_" + level,
                            () -> new CompressedTinyPotatoBlock(lvl))
            );
        }
    }
}
