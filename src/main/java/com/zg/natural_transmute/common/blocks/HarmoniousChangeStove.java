package com.zg.natural_transmute.common.blocks;

import com.mojang.serialization.MapCodec;
import com.zg.natural_transmute.common.blocks.entity.HarmoniousChangeStoveBlockEntity;
import com.zg.natural_transmute.common.blocks.state.properties.HCStovePart;
import com.zg.natural_transmute.common.items.capability.WrappedSingleSlotItemHandler;
import com.zg.natural_transmute.registry.NTBlockEntityTypes;
import com.zg.natural_transmute.registry.NTBlocks;
import com.zg.natural_transmute.utils.HarmoniousChangeFuelUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.items.IItemHandler;
import org.jetbrains.annotations.Nullable;

public class HarmoniousChangeStove extends BaseEntityBlockWithState {

    public static final EnumProperty<HCStovePart> PART = EnumProperty.create("part", HCStovePart.class);
    public static final BooleanProperty LIT = BlockStateProperties.LIT;

    public HarmoniousChangeStove() {
        super(Properties.ofFullCopy(Blocks.IRON_BLOCK)
            .noOcclusion()
            .pushReaction(PushReaction.IGNORE)
            .lightLevel(state -> state.getValue(LIT) ? 13 : 0));
        this.registerDefaultState(this.stateDefinition.any()
            .setValue(PART, HCStovePart.MAIN_BLOCK)
            .setValue(LIT, Boolean.FALSE));
    }

    @Override
    protected MapCodec<? extends HarmoniousChangeStove> codec() {
        return simpleCodec(p -> new HarmoniousChangeStove());
    }

    @Override
    protected float getShadeBrightness(BlockState state, BlockGetter level, BlockPos pos) {
        return 1.0F;
    }

    @Override
    public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide()) {
            return InteractionResult.sidedSuccess(true);
        }

        if (player instanceof ServerPlayer serverPlayer) {
            var mainPos = getMainPos(pos, state);
            serverPlayer.openMenu(state.getMenuProvider(level, mainPos), extraData -> extraData.writeBlockPos(mainPos));
            return InteractionResult.sidedSuccess(false);
        }

        return InteractionResult.PASS;
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide) {
            var facing = state.getValue(FACING);
            var mainPos = getMainPos(pos, state);

            for (var p : HCStovePart.values()) {
                if (p.isMainBlock()) {
                    continue;
                }

                var partPos = mainPos.offset(p.getRelativePos(facing));
                if (isValidBlock(level.getBlockState(partPos))) {
                    level.destroyBlock(partPos, false, null);
                }
            }

            var mainState = level.getBlockState(mainPos);
            if (isValidBlock(mainState) && mainState.getValue(PART).isMainBlock()) {
                level.destroyBlock(mainPos, !player.isCreative(), null);
            }
        }

        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (level.isClientSide) {
            return;
        }

        if (state.getValue(PART).isMainBlock() && !(newState.getBlock() instanceof HarmoniousChangeStove)) {
            var be = level.getBlockEntity(pos);
            if (be instanceof HarmoniousChangeStoveBlockEntity stove) {
                Containers.dropContents(level, pos, stove);
            }
        }
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        var level = context.getLevel();
        var pos = context.getClickedPos();
        var facing = context.getHorizontalDirection().getOpposite();
        if (!canPlace(level, pos, facing)) {
            return null;
        }
        return defaultBlockState()
            .setValue(FACING, facing)
            .setValue(PART, HCStovePart.MAIN_BLOCK);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        if (level.isClientSide) {
            return;
        }

        var facing = state.getValue(FACING);
        for (var p : HCStovePart.values()) {
            if (p.isMainBlock()) {
                continue;
            }

            var partPos = pos.offset(p.getRelativePos(facing));
            level.setBlock(partPos, defaultBlockState()
                .setValue(FACING, facing)
                .setValue(PART, p), Block.UPDATE_ALL);
        }
    }

    private boolean canPlace(Level level, BlockPos pos, Direction facing) {
        if (!level.isAreaLoaded(pos, 2)) {
            return false;
        }

        for (var p : HCStovePart.values()) {
            var partPos = pos.offset(p.getRelativePos(facing));
            if (!level.getBlockState(partPos).canBeReplaced()) {
                return false;
            }
        }

        return true;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, PART, LIT);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return state.getValue(PART).isMainBlock() ? RenderShape.MODEL : RenderShape.INVISIBLE;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return state.getValue(PART).isMainBlock() ? new HarmoniousChangeStoveBlockEntity(pos, state) : null;
    }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> blockEntityType) {
        if (level.isClientSide || !state.getValue(PART).isMainBlock()) {
            return null;
        }

        return createTickerHelper(blockEntityType, NTBlockEntityTypes.HARMONIOUS_CHANGE_STOVE.get(), HarmoniousChangeStoveBlockEntity::serverTick);
    }

    public static BlockPos getMainPos(BlockPos pos, BlockState state) {
        var part = state.getValue(PART);
        var facing = state.getValue(FACING);
        return pos.offset(part.getRelativeMainPos(facing));
    }

    public static void setLit(Level level, BlockPos mainPos, BlockState mainState, boolean lit) {
        var facing = mainState.getValue(FACING);
        for (var part : HCStovePart.values()) {
            var partPos = mainPos.offset(part.getRelativePos(facing));
            var partState = level.getBlockState(partPos);
            if (!isValidBlock(partState) || partState.getValue(LIT) == lit) {
                continue;
            }

            level.setBlock(partPos, partState.setValue(LIT, lit), Block.UPDATE_ALL);
        }
    }

    public static @Nullable IItemHandler getItemHandler(Level level, BlockPos pos, BlockState state, @Nullable Direction side) {
        if (side == null) {
            return null;
        }

        var part = state.getValue(PART);
        var facing = state.getValue(FACING);
        var mainPos = getMainPos(pos, state);
        var be = level.getBlockEntity(mainPos);
        if (!(be instanceof HarmoniousChangeStoveBlockEntity stove)) {
            return null;
        }
        var handler = stove.getItemHandler();

        if (part.getY() == 0) {
            int column = part.getX() + 1;
            if (side == facing.getOpposite()) {
                return new WrappedSingleSlotItemHandler(
                    handler,
                    HarmoniousChangeStoveBlockEntity.INPUT_A_SLOT + column,
                    true,
                    null
                );
            }
            if (side == Direction.DOWN) {
                return new WrappedSingleSlotItemHandler(
                    handler,
                    HarmoniousChangeStoveBlockEntity.OUTPUT_A_SLOT + column,
                    false,
                    null
                );
            }
        } else if (part == HCStovePart.TOP_CENTER && side == Direction.UP) {
            return new WrappedSingleSlotItemHandler(
                handler,
                HarmoniousChangeStoveBlockEntity.FUEL_SLOT,
                true,
                HarmoniousChangeFuelUtils::isFuel
            );
        }

        return null;
    }

    private static boolean isValidBlock(BlockState state) {
        return state.is(NTBlocks.HARMONIOUS_CHANGE_STOVE.get());
    }
}
