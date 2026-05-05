package com.tpevolved.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.tpevolved.block.CompressedTinyPotatoBlock;
import com.tpevolved.blockentity.CompressedTinyPotatoBlockEntity;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Calendar;


public class CompressedPotatoRenderer implements BlockEntityRenderer<CompressedTinyPotatoBlockEntity> {

    
    public static final ModelLayerLocation LAYER =
            new ModelLayerLocation(new ResourceLocation("tinypotatoevolved", "compressed_tiny_potato"), "main");

    
    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("potato",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-2f, -6f, -2f, 4, 6, 4),
                PartPose.offset(0f, 24f, 0f));
        return LayerDefinition.create(mesh, 64, 32);
    }

    
    private static float modelScale(int level) {
        return (float)(CompressedTinyPotatoBlock.compressionLevelToRadius(level) * 8.0);
    }

    
    private static float translateY(float s) {
        
        
        return s * 24f / 16f;
    }

    
    
    private static final ResourceLocation TEX_NORMAL =
            new ResourceLocation("tinypotatoevolved", "textures/block/brighter_grayscale_tiny_potato.png");
    private static final ResourceLocation TEX_HALLOWEEN =
            new ResourceLocation("tinypotatoevolved", "textures/block/brighter_grayscale_tiny_potato.png");
    private static boolean isHalloween() {
        Calendar c = Calendar.getInstance();
        int month = c.get(Calendar.MONTH);
        int day   = c.get(Calendar.DAY_OF_MONTH);
        return month == Calendar.OCTOBER && day >= 28
                || month == Calendar.NOVEMBER && day == 1;
    }

    
    private final ModelPart potatoPart;

    public CompressedPotatoRenderer(BlockEntityRendererProvider.Context ctx) {
        ModelPart root = ctx.bakeLayer(LAYER);
        this.potatoPart = root.getChild("potato");
    }

    
    @Override
    public void render(CompressedTinyPotatoBlockEntity be, float partialTick,
                       PoseStack ps, MultiBufferSource buffers,
                       int packedLight, int packedOverlay) {

        if (be.getLevel() == null) return;
        BlockState state = be.getBlockState();
        if (!(state.getBlock() instanceof CompressedTinyPotatoBlock block)) return;

        int level = block.compressionLevel;
        float ms    = modelScale(level);

        
        float jump = be.jumpTicks;
        if (jump > 0) jump -= partialTick;
        float upOffset = (float) -Math.abs(Math.sin(jump / 10.0 * Math.PI)) * 0.2f;
        float rotZ     = (float)  Math.sin(jump / 10.0 * Math.PI) * 2f;

        Direction facing = state.getValue(CompressedTinyPotatoBlock.FACING);
        float rotY = facing.toYRot();

        boolean isGalactic = (level == 8);
        boolean halloween  = isHalloween();
        ResourceLocation tex = halloween ? TEX_HALLOWEEN : TEX_NORMAL;

        
        float red = 1f, green = 1f, blue = 1f;
        if (isGalactic && !halloween) {
            
            float hue = (System.currentTimeMillis() % 4000L) / 4000f;
            int rgb = net.minecraft.util.Mth.hsvToRgb(hue, 0.9f, 1f);
            red   = ((rgb >> 16) & 0xFF) / 255f;
            green = ((rgb >>  8) & 0xFF) / 255f;
            blue  = ( rgb        & 0xFF) / 255f;
        }

        
        ps.pushPose();
        
        ps.translate(0.5, translateY(ms), 0.5);
        
        ps.scale(ms, -ms, -ms);
        ps.mulPose(Axis.YP.rotationDegrees(rotY));
        ps.translate(0f, upOffset, 0f);
        ps.mulPose(Axis.ZP.rotationDegrees(rotZ));

        String name = be.customName.toLowerCase().trim();
        applyEasterEggTransform(name, ps);

        VertexConsumer vc = buffers.getBuffer(RenderType.entitySolid(tex));
        potatoPart.render(ps, vc, packedLight, OverlayTexture.NO_OVERLAY, red, green, blue, 1f);
        if (name.equals("kingdaddydmac")) {
            ps.translate(0.5f, 0f, 0f);
            potatoPart.render(ps, vc, packedLight, OverlayTexture.NO_OVERLAY, red, green, blue, 1f);
        }
        ps.popPose();

        if (!be.customName.isEmpty()) renderNameTag(be, ps, buffers, packedLight, level);
        renderHeldItems(be, ps, buffers, packedLight, level, facing);
    }

    private static void applyEasterEggTransform(String name, PoseStack ps) {
        switch (name) {
            case "pahimar"              -> { ps.scale(1f, 0.3f, 1f); ps.translate(0f, 3.5f, 0f); }
            case "dinnerbone", "grumm"  -> { ps.mulPose(Axis.ZP.rotationDegrees(180f)); ps.translate(0f, -2.625f, 0f); }
        }
    }

    private static void renderNameTag(CompressedTinyPotatoBlockEntity be, PoseStack ps,
                                       MultiBufferSource buffers, int light, int level) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;

        double radius = CompressedTinyPotatoBlock.compressionLevelToRadius(level);
        float tagY = (float)(radius * 3) + 0.25f;

        Camera camera = mc.gameRenderer.getMainCamera();

        ps.pushPose();
        ps.translate(0.5, tagY, 0.5);
        ps.mulPose(Axis.YP.rotationDegrees(-camera.getYRot()));
        ps.mulPose(Axis.XP.rotationDegrees(camera.getXRot()));

        float scale = 0.016666668f * 1.6f;
        ps.scale(-scale, -scale, scale);

        Font font = mc.font;
        int textWidth = font.width(be.customName);
        float half = textWidth / 2f + 1;

        VertexConsumer bg = buffers.getBuffer(RenderType.textBackground());
        com.mojang.blaze3d.vertex.PoseStack.Pose pose = ps.last();
        bg.vertex(pose.pose(), -half, -1f, 0).color(0f, 0f, 0f, 0.25f).uv(0,0).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(pose.normal(), 0,0,1).endVertex();
        bg.vertex(pose.pose(), -half,  8f, 0).color(0f, 0f, 0f, 0.25f).uv(0,1).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(pose.normal(), 0,0,1).endVertex();
        bg.vertex(pose.pose(),  half,  8f, 0).color(0f, 0f, 0f, 0.25f).uv(1,1).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(pose.normal(), 0,0,1).endVertex();
        bg.vertex(pose.pose(),  half, -1f, 0).color(0f, 0f, 0f, 0.25f).uv(1,0).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(pose.normal(), 0,0,1).endVertex();

        font.drawInBatch(be.customName, -textWidth / 2f, 0f, 0xFFFFFF, false,
                ps.last().pose(), buffers, Font.DisplayMode.NORMAL, 0, light);
        ps.popPose();
    }

    private void renderHeldItems(CompressedTinyPotatoBlockEntity be, PoseStack ps,
                                     MultiBufferSource buffers, int light,
                                     int level, Direction facing) {
        Minecraft mc = Minecraft.getInstance();
        for (int i = 0; i < be.items.size(); i++) {
            ItemStack stack = be.items.get(i);
            if (stack.isEmpty()) continue;
            Direction side = Direction.values()[i];
            ps.pushPose();

            
            
            
            
            
            if (side == Direction.UP
                    && stack.getItem() instanceof BlockItem bi
                    && bi.getBlock() instanceof CompressedTinyPotatoBlock heldBlock) {
                renderStackedPotatoOnTop(ps, buffers, light, level, heldBlock);
            } else {
                ps.translate(0.5, 0.3 + CompressedTinyPotatoBlock.compressionLevelToRadius(level) * 1.5, 0.5);
                applyItemTransform(ps, side, level);
                mc.getItemRenderer().renderStatic(stack, ItemDisplayContext.FIXED,
                        light, OverlayTexture.NO_OVERLAY, ps, buffers, be.getLevel(), 0);
            }

            ps.popPose();
        }
    }

    
    private void renderStackedPotatoOnTop(PoseStack ps, MultiBufferSource buffers, int light,
                                           int hostLevel, CompressedTinyPotatoBlock heldBlock) {
        int heldLevel = heldBlock.compressionLevel;
        float heldMs  = modelScale(heldLevel);
        float hostTop = (float)(CompressedTinyPotatoBlock.compressionLevelToRadius(hostLevel) * 3);

        
        
        
        ps.translate(0.5, hostTop + translateY(heldMs), 0.5);
        ps.scale(heldMs, -heldMs, -heldMs);

        float red = 1f, green = 1f, blue = 1f;
        if (heldLevel == 8 && !isHalloween()) {
            float hue = (System.currentTimeMillis() % 4000L) / 4000f;
            int rgb = net.minecraft.util.Mth.hsvToRgb(hue, 0.9f, 1f);
            red   = ((rgb >> 16) & 0xFF) / 255f;
            green = ((rgb >>  8) & 0xFF) / 255f;
            blue  = ( rgb        & 0xFF) / 255f;
        }

        VertexConsumer vc = buffers.getBuffer(RenderType.entitySolid(TEX_NORMAL));
        potatoPart.render(ps, vc, light, OverlayTexture.NO_OVERLAY, red, green, blue, 1f);
    }

    private static void applyItemTransform(PoseStack ps, Direction side, int level) {
        float baseScale = 0.22f + level * 0.025f;
        ps.scale(baseScale, baseScale, baseScale);
        float dist = 2.5f + level * 0.3f;
        switch (side) {
            case UP    -> ps.translate(0,  dist, 0);
            case DOWN  -> ps.translate(0, -dist, 0);
            case NORTH -> ps.translate(0, 0,  dist);
            case SOUTH -> ps.translate(0, 0, -dist);
            case EAST  -> ps.translate( dist, 0, 0);
            case WEST  -> ps.translate(-dist, 0, 0);
        }
    }
}
