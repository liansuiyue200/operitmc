package net.liansuiyue.operitmc;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.BlockHitResult;

public class ChunkLoaderBlock extends BaseEntityBlock {
	public static final MapCodec<ChunkLoaderBlock> CODEC = simpleCodec(ChunkLoaderBlock::new);
	// lit = armed（右键总开关，同时控制贴图）；POWERED = 红石激活（控制贴图+实际加载）
	public static final BooleanProperty LIT = BooleanProperty.create("lit");
	public static final BooleanProperty POWERED = BooleanProperty.create("powered");

	public ChunkLoaderBlock(Properties settings) {
		super(settings);
		this.registerDefaultState(this.stateDefinition.any()
				.setValue(LIT, Boolean.FALSE)
				.setValue(POWERED, Boolean.FALSE));
	}

	@Override
	protected MapCodec<? extends BaseEntityBlock> codec() {
		return CODEC;
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(LIT, POWERED);
	}

	@Override
	protected RenderShape getRenderShape(BlockState state) {
		return RenderShape.MODEL;
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new ChunkLoaderBlockEntity(pos, state);
	}

	@Override
	public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level world, BlockState state, BlockEntityType<T> type) {
		if (world instanceof ServerLevel && type == OperitMod.CHUNK_LOADER_BE) {
			return (BlockEntityTicker<T>) (BlockEntityTicker<ChunkLoaderBlockEntity>) ChunkLoaderBlockEntity::serverTick;
		}
		return null;
	}

	// 右键：翻转 armed 总开关（lit 贴图切换）
	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level world, BlockPos pos, Player player, BlockHitResult hit) {
		if (!(world instanceof ServerLevel)) {
			boolean armed = !state.getValue(LIT);
			world.setBlock(pos, state.setValue(LIT, armed), 3);
			if (world.getBlockEntity(pos) instanceof ChunkLoaderBlockEntity be) {
				be.setArmed(armed);
			}
			world.scheduleTick(pos, this, 1);
		}
		return InteractionResult.SUCCESS;
	}

	// 红石变化 → 下一 tick 检查
	@Override
	protected void neighborChanged(BlockState state, Level world, BlockPos pos, Block neighborBlock, Orientation orientation, boolean notify) {
		if (!(world instanceof ServerLevel)) {
			world.scheduleTick(pos, this, 1);
		}
	}

	@Override
	protected void tick(BlockState state, ServerLevel world, BlockPos pos, RandomSource random) {
		if (world.getBlockEntity(pos) instanceof ChunkLoaderBlockEntity be) {
			be.updatePowered(world.hasNeighborSignal(pos), world);
		}
	}
}