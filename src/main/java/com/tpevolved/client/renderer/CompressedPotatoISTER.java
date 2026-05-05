package com.tpevolved.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.tpevolved.block.CompressedTinyPotatoBlock;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

import java.util.Calendar;


public class CompressedPotatoISTER extends BlockEntityWithoutLevelRenderer {

    private static final ResourceLocation TEX =
            new ResourceLocation("tinypotatoevolved", "textures/block/brighter_grayscale_tiny_potato.png");

    
    private ModelPart potatoPart;

    public CompressedPotatoISTER() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(),
              Minecraft.getInstance().getEntityModels());
    }

    
    private ModelPart getPotatoPart() {
        if (potatoPart == null) {
            ModelPart root = Minecraft.getInstance().getEntityModels()
                    .bakeLayer(CompressedPotatoRenderer.LAYER);
            potatoPart = root.getChild("potato");
        }
        return potatoPart;
    }

    private static float modelScale(int level) {
        return (float)(CompressedTinyPotatoBlock.compressionLevelToRadius(level) * 8.0);
    }

    private static float translateY(float s) {
        return s * 24f / 16f;
    }

    private static boolean isHalloween() {
        Calendar c = Calendar.getInstance();
        int month = c.get(Calendar.MONTH);
        int day   = c.get(Calendar.DAY_OF_MONTH);
        return month == Calendar.OCTOBER && day >= 28
                || month == Calendar.NOVEMBER && day == 1;
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext ctx,
                             PoseStack ps, MultiBufferSource buffers,
                             int packedLight, int packedOverlay) {

        if (!(stack.getItem() instanceof BlockItem bi)) return;
        if (!(bi.getBlock() instanceof CompressedTinyPotatoBlock block)) return;

        int level = block.compressionLevel;
        float ms = modelScale(level);

        boolean isGalactic = (level == 8);
        boolean halloween  = isHalloween();

        
        float red = 1f, green = 1f, blue = 1f;
        if (isGalactic && !halloween) {
            float hue = (System.currentTimeMillis() % 4000L) / 4000f;
            int rgb = net.minecraft.util.Mth.hsvToRgb(hue, 0.9f, 1f);
            red   = ((rgb >> 16) & 0xFF) / 255f;
            green = ((rgb >>  8) & 0xFF) / 255f;
            blue  = ( rgb        & 0xFF) / 255f;
        }

        ps.pushPose();

        
        
        
        
        
        float displayMs = ms * (2f / 3f);
        float topHeight  = displayMs * 6f / 16f;          
        float yCenter    = (1f - topHeight) / 2f;         

        ps.translate(0.5, translateY(displayMs) + yCenter, 0.5);
        ps.scale(displayMs, -displayMs, -displayMs);

        VertexConsumer vc = buffers.getBuffer(RenderType.entitySolid(TEX));
        getPotatoPart().render(ps, vc, packedLight, OverlayTexture.NO_OVERLAY, red, green, blue, 1f);

        ps.popPose();
    }
}
