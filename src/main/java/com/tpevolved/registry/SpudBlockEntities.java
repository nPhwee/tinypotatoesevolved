package com.tpevolved.registry;

import com.tpevolved.TinyPotatoEvolved;
import com.tpevolved.block.CompressedTinyPotatoBlock;
import com.tpevolved.blockentity.CompressedTinyPotatoBlockEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class SpudBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, TinyPotatoEvolved.MODID);

    public static final RegistryObject<BlockEntityType<CompressedTinyPotatoBlockEntity>> COMPRESSED_TINY_POTATO =
            BLOCK_ENTITIES.register("compressed_tiny_potato", () -> {
                Block[] blocks = SpudBlocks.COMPRESSED_POTATOES.stream()
                        .map(ro -> ro.get())
                        .toArray(Block[]::new);

                
                
                return BlockEntityType.Builder.of(
                        (pos, state) -> {
                            int level = (state.getBlock() instanceof CompressedTinyPotatoBlock b)
                                    ? b.compressionLevel : 1;
                            return new CompressedTinyPotatoBlockEntity(pos, state, level);
                        },
                        blocks
                ).build(null);
            });
}
