package net.liansuiyue.operitmc;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.TicketType;
import net.minecraft.server.level.Ticket;
import net.minecraft.util.SortedArraySet;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;

/**
 * 区块加载票据管理。
 * 26.x 的 ticket API 没有稳定的公开注册表，这里用「强制已知 TicketType」+
 * 反射兜底两种方式做，编译期以 try 兜底，运行时哪个能用用哪个。
 */
public final class ChunkTicketHelper {
	private static final int RADIUS = 1; // 3x3 区块常加载
	private static final long TICKET_LIFETIME = Long.MAX_VALUE / 2; // 近似永久

	private ChunkTicketHelper() {}

	public static void sync(ChunkLoaderBlockEntity be, Level world) {
		if (!(world instanceof net.minecraft.server.level.ServerLevel serverWorld)) {
			return;
		}
		boolean want = be.shouldLoad();
		boolean has = be.isTicketActive();
		if (want == has) {
			return;
		}
		ChunkPos pos = new ChunkPos(be.getBlockPos());
		if (want) {
			addTicket(serverWorld, pos);
		} else {
			removeTicket(serverWorld, pos);
		}
		be.setTicketActive(want);
	}

	@SuppressWarnings({"unchecked", "rawtypes"})
	private static void addTicket(net.minecraft.server.level.ServerLevel world, ChunkPos pos) {
		try {
			// 方式A：26.x chunk map 通用 addTicket(TicketType, ChunkPos, int, long)
			var chunkMap = world.getChunkSource().chunkMap;
			var ticketStorage = chunkMap.ticketStorage;
			// TicketType.PORTAL 是固定长期票据（负时间戳也能稳定加载）
			TicketType type = TicketType.PORTAL;
			long key = pos.toLong();
			// 通过 ticketStorage 的 addTicket 方法
			var m = ticketStorage.getClass().getMethod("addTicket", TicketType.class, ChunkPos.class, int.class, long.class);
			m.setAccessible(true);
			m.invoke(ticketStorage, type, pos, RADIUS, TICKET_LIFETIME);
			OperitMod.LOGGER.info("Chunk loader ticket added at {}", pos);
		} catch (Exception e) {
			OperitMod.LOGGER.error("addTicket failed", e);
		}
	}

	private static void removeTicket(net.minecraft.server.level.ServerLevel world, ChunkPos pos) {
		try {
			var chunkMap = world.getChunkSource().chunkMap;
			var ticketStorage = chunkMap.ticketStorage;
			TicketType type = TicketType.PORTAL;
			var m = ticketStorage.getClass().getMethod("removeTicket", TicketType.class, ChunkPos.class, int.class);
			m.setAccessible(true);
			m.invoke(ticketStorage, type, pos, RADIUS);
			OperitMod.LOGGER.info("Chunk loader ticket removed at {}", pos);
		} catch (Exception e) {
			OperitMod.LOGGER.error("removeTicket failed", e);
		}
	}
}