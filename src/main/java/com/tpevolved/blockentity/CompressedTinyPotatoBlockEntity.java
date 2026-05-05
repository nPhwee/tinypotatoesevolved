package com.tpevolved.blockentity;

import com.tpevolved.registry.SpudBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;


public class CompressedTinyPotatoBlockEntity extends BlockEntity {

    private static final String TAG_NAME    = "CustomName";
    private static final String TAG_JUMP    = "JumpTicks";
    private static final String TAG_ITEMS   = "Items";
    private static final String TAG_LEVEL   = "CompressionLevel";

    public final NonNullList<ItemStack> items = NonNullList.withSize(6, ItemStack.EMPTY);

    
    public String customName = "";

    
    public int jumpTicks = 0;

    
    private int nextDoIt = 0;

    
    public final int compressionLevel;

    public CompressedTinyPotatoBlockEntity(BlockPos pos, BlockState state, int compressionLevel) {
        super(SpudBlockEntities.COMPRESSED_TINY_POTATO.get(), pos, state);
        this.compressionLevel = compressionLevel;
    }

    

    public static void tick(Level level, BlockPos pos, BlockState state, CompressedTinyPotatoBlockEntity be) {
        
        if (level.random.nextInt(100) == 0) {
            be.jump();
        }
        if (be.jumpTicks > 0) be.jumpTicks--;
        if (be.nextDoIt  > 0) be.nextDoIt--;
    }

    public void jump() {
        if (jumpTicks == 0) jumpTicks = 20;
    }

    

    
    public void interact(Player player, InteractionHand hand, ItemStack held, Direction face) {
        int index = face.ordinal(); 
        ItemStack atSlot = items.get(index).copy();

        if (!atSlot.isEmpty() && held.isEmpty()) {
            
            player.setItemInHand(hand, atSlot);
            items.set(index, ItemStack.EMPTY);
        } else if (!held.isEmpty()) {
            ItemStack toPlace = held.split(1);
            if (held.isEmpty()) {
                player.setItemInHand(hand, atSlot);
            } else if (!atSlot.isEmpty()) {
                player.getInventory().placeItemBackInInventory(atSlot);
            }
            items.set(index, toPlace);
        }

        jump();
        setChanged();
        syncToClient();

        if (level != null && !level.isClientSide) {
            
            if (customName.toLowerCase().trim().endsWith("shia labeouf") && nextDoIt == 0) {
                nextDoIt = 40;
                level.playSound(null, worldPosition, SoundEvents.AMETHYST_BLOCK_CHIME,
                        SoundSource.BLOCKS, 1f, 1f);
            }
        }
    }

    public void dropContents(Level level, BlockPos pos) {
        for (ItemStack stack : items) {
            if (!stack.isEmpty()) {
                net.minecraft.world.Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), stack);
            }
        }
        items.clear();
    }

    public void setCustomName(String name) {
        this.customName = name;
        setChanged();
        syncToClient();
    }

    

    private void syncToClient() {
        if (level != null) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    @Override
    public void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putString(TAG_NAME, customName);
        tag.putInt(TAG_JUMP, jumpTicks);
        tag.putInt(TAG_LEVEL, compressionLevel);
        ContainerHelper.saveAllItems(tag, items);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        customName = tag.getString(TAG_NAME);
        jumpTicks  = tag.getInt(TAG_JUMP);
        ContainerHelper.loadAllItems(tag, items);
    }

    @Override
    public CompoundTag getUpdateTag() {
        CompoundTag tag = super.getUpdateTag();
        saveAdditional(tag);
        return tag;
    }

    @Override
    public void handleUpdateTag(CompoundTag tag) {
        load(tag);
    }

    @Nullable
    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void onDataPacket(Connection net, ClientboundBlockEntityDataPacket pkt) {
        CompoundTag tag = pkt.getTag();
        if (tag != null) load(tag);
    }
}
