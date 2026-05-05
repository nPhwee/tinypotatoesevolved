package com.tpevolved.event;

import com.tpevolved.block.CompressedTinyPotatoBlock;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;


public class PotatoEvents {

    @SubscribeEvent
    public static void onRightClick(PlayerInteractEvent.RightClickBlock e) {
        if (e.getLevel().isClientSide()) return;

        Block clicked = e.getLevel().getBlockState(e.getPos()).getBlock();
        Block held    = Block.byItem(e.getItemStack().getItem());

        if (held instanceof CompressedTinyPotatoBlock compHeld) {
            
            try {
                if (clicked instanceof vazkii.botania.common.block.BotaniaBlock) {
                    
                    sendMeOrMySonChat(e.getEntity(), compHeld.compressionLevel, 0);
                }
            } catch (NoClassDefFoundError ignored) {
                
            }
        }
    }

    private static void sendMeOrMySonChat(net.minecraft.world.entity.player.Player player,
                                           int heldLevel, int clickedLevel) {
        int diff = heldLevel - clickedLevel;
        
        
        String key = diff > 0 ? "chat.tinypotatoevolved.that_is_my_son"
                              : "chat.tinypotatoevolved.that_is_my_father";
        player.sendSystemMessage(net.minecraft.network.chat.Component.translatable(key, diff));
    }
}
