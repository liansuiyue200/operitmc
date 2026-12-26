package net.liansuiyue.operitmc;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class ChunkLoaderBlockEntity extends BlockEntity {
	private boolean armed = false;   // 右键总开关
	private boolean powered = false; // 红石激活
	private boolean ticketActive = false; // 当前是否持有加载票据

	public ChunkLoaderBlockEntity(BlockPos pos, BlockState state) {
		super(OperitMod.CHUNK_LOADER_BE, pos, state);
	}

	public static void serverTick(Level world, BlockPos pos, BlockState state, ChunkLoaderBlockEntity be) {
		be.tickServer(world);
	}

	private void tickServer(Level world) {
		ChunkTicketHelper.sync(this, world);
	}

	public boolean isArmed() {
		return armed;
	}

	public boolean isPowered() {
		return powered;
	}

	public void setArmed(boolean armed) {
		this.armed = armed;
		setChanged();
	}

	public void updatePowered(boolean now, Level world) {
		if (now != powered) {
			powered = now;
			setChanged();
			// powered 状态同步到方块状态（贴图联动）
			BlockState st = world.getBlockState(worldPosition);
			if (st.getBlock() instanceof ChunkLoaderBlock && st.getValue(ChunkLoaderBlock.POWERED) != powered) {
				world.setBlock(worldPosition, st.setValue(ChunkLoaderBlock.POWERED, powered), 3);
			}
		}
	}

	public boolean shouldLoad() {
		return armed && powered;
	}

	public boolean isTicketActive() {
		return ticketActive;
	}

	public void setTicketActive(boolean active) {
		this.ticketActive = active;
	}

	@Override
	protected void saveAdditional(CompoundTag nbt, HolderLookup.Provider registries) {
		super.saveAdditional(nbt, registries);
		nbt.putBoolean("armed", armed);
	}

	@Override
	protected void loadAdditional(CompoundTag nbt, HolderLookup.Provider registries) {
		super.loadAdditional(nbt, registries);
		this.armed = nbt.getBoolean("armed");
		// 读档后视为无票据，由 ticker 下一帧补发
		this.ticketActive = false;
	}
}