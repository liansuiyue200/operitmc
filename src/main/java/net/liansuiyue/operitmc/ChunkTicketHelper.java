package net.liansuiyue.operitmc;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;

/**
 * 区块加载票据管理（26.2 公开 API 路线）。
 * 直接使用原版 /forceload 同款 setChunkForced（FORCED 票据，实体刻齐全），
 * 无反射、无自定义 TicketType。
 */
public final class ChunkTicketHelper {
	private ChunkTicketHelper() {
	}

	/** 加载半径（R=1 即以方块为中心 3x3 区块） */
	public static final int RADIUS = 1;

	/** 以方块为中心，加载周围 (2R+1)x(2R+1) 区块 */
	public static void addTickets(ServerLevel world, BlockPos pos) {
		ChunkPos center = new ChunkPos(pos.getX() >> 4, pos.getZ() >> 4);
		for (int dx = -RADIUS; dx <= RADIUS; dx++) {
			for (int dz = -RADIUS; dz <= RADIUS; dz++) {
				world.setChunkForced(center.x() + dx, center.z() + dz, true);
			}
		}
	}

	/** 对称释放全部票据 */
	public static void removeTickets(ServerLevel world, BlockPos pos) {
		ChunkPos center = new ChunkPos(pos.getX() >> 4, pos.getZ() >> 4);
		for (int dx = -RADIUS; dx <= RADIUS; dx++) {
			for (int dz = -RADIUS; dz <= RADIUS; dz++) {
				world.setChunkForced(center.x() + dx, center.z() + dz, false);
			}
		}
	}

	/** 每 tick 校准：让票据状态与 armed&&powered 期望一致 */
	public static void sync(ChunkLoaderBlockEntity be, ServerLevel world) {
		boolean want = be.shouldLoad();
		boolean has = be.isTicketActive();
		if (want && !has) {
			addTickets(world, be.getBlockPos());
			be.setTicketActive(true);
			OperitMod.LOGGER.info("Chunk loader ON at {}", be.getBlockPos());
		} else if (!want && has) {
			removeTickets(world, be.getBlockPos());
			be.setTicketActive(false);
			OperitMod.LOGGER.info("Chunk loader OFF at {}", be.getBlockPos());
		}
	}

	/** 兜底：方块被破坏/替换时若票据还挂着则释放 */
	public static void shutdown(ChunkLoaderBlockEntity be) {
		if (be.isTicketActive() && be.getLevel() instanceof ServerLevel world) {
			removeTickets(world, be.getBlockPos());
			be.setTicketActive(false);
			OperitMod.LOGGER.info("Chunk loader cleaned up at {}", be.getBlockPos());
		}
	}
}