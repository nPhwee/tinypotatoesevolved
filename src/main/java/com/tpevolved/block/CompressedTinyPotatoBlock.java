package com.tpevolved.block;

import com.tpevolved.blockentity.CompressedTinyPotatoBlockEntity;
import com.tpevolved.registry.SpudBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import javax.annotation.Nullable;
import java.util.List;

public class CompressedTinyPotatoBlock extends Block implements EntityBlock {

    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;

    public final int compressionLevel;
    public final int potatoCount;
    private final VoxelShape shape;

    
    private static double rangeRemap(double value, double low1, double high1, double low2, double high2) {
        return low2 + (value - low1) * (high2 - low2) / (high1 - low1);
    }

    public static double compressionLevelToRadius(int level) {
        return rangeRemap(level, 0, 8, 2.0 / 16.0, 0.5);
    }

    public CompressedTinyPotatoBlock(int compressionLevel) {
        super(Properties.of()
                .mapColor(MapColor.WOOL)
                .strength(0.25f * (1 + compressionLevel))
                .noOcclusion());

        if (compressionLevel <= 0 || compressionLevel >= 9)
            throw new IllegalArgumentException("Only compression levels 1-8 are valid");

        this.compressionLevel = compressionLevel;
        this.potatoCount = (int) Math.pow(9, compressionLevel);

        double radius = compressionLevelToRadius(compressionLevel);
        double height = radius * 3;
        double minXZ = 0.5 - radius;
        double maxXZ = 0.5 + radius;

        this.shape = Shapes.create(new AABB(minXZ, 0, minXZ, maxXZ, height, maxXZ));

        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return this.defaultBlockState().setValue(FACING,
                ctx.getHorizontalDirection().getOpposite());
    }

    

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return shape;
    }

    

    @Override
    public RenderShape getRenderShape(BlockState state) {
        
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos,
                                 Player player, InteractionHand hand, BlockHitResult hit) {
        BlockEntity be = level.getBlockEntity(pos);
        if (be instanceof CompressedTinyPotatoBlockEntity potato) {
            potato.jump();
            if (level.isClientSide) {
                double radius = compressionLevelToRadius(compressionLevel);
                double minXZ = 0.5 - radius;
                double maxXZ = 0.5 + radius;
                double height = radius * 3;
                for (int i = 0; i < compressionLevel + 1; i++) {
                    double x = pos.getX() + minXZ + level.random.nextDouble() * (maxXZ - minXZ);
                    double y = pos.getY() + height + (3.0 / 16.0);
                    double z = pos.getZ() + minXZ + level.random.nextDouble() * (maxXZ - minXZ);
                    level.addParticle(ParticleTypes.HEART, x, y, z, 0, 0, 0);
                }
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state,
                            @Nullable LivingEntity placer, ItemStack stack) {
        if (stack.hasCustomHoverName()) {
            BlockEntity be = level.getBlockEntity(pos);
            if (be instanceof CompressedTinyPotatoBlockEntity potato) {
                potato.setCustomName(stack.getHoverName().getString());
            }
        }
    }

    

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CompressedTinyPotatoBlockEntity(pos, state, compressionLevel);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
                                                                  BlockEntityType<T> type) {
        return createTickerHelper(type, SpudBlockEntities.COMPRESSED_TINY_POTATO.get(),
                CompressedTinyPotatoBlockEntity::tick);
    }

    @Nullable
    protected static <E extends BlockEntity, A extends BlockEntity> BlockEntityTicker<A> createTickerHelper(
            BlockEntityType<A> actual, BlockEntityType<E> expected,
            BlockEntityTicker<? super E> ticker) {
        
        return expected == actual ? (BlockEntityTicker<A>) ticker : null;
    }

    

    @Override
    @OnlyIn(Dist.CLIENT)
    public void appendHoverText(ItemStack stack, @Nullable BlockGetter level,
                                List<Component> tooltip, TooltipFlag flag) {
        String formatted = String.format("%,d", potatoCount);
        tooltip.add(Component.translatable("block.tinypotatoevolved.compressed_tiny_potato.tooltip", formatted));
    }
}