package net.liansuiyue.operitmc.client;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientBlockEntityEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.liansuiyue.operitmc.ChunkLoaderBlockEntity;
import net.liansuiyue.operitmc.OperitMod;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * 客户端缓存「客户端世界已出现的」区块加载器位置索引。
 * 注意：BE 的 armed 是服务端私有字段，不随 BE 同步包传输（客户端恒 false），
 * 所以这里只收录「加载器存在」，armed 与否交给渲染层每帧读方块状态 LIT 过滤
 * （LIT 是服务端权威状态，走原版方块同步，天然实时）。
 */
public final class ArmedLoaderCache {
	private static final Set<BlockPos> ARMED = Collections.synchronizedSet(new HashSet<>());

	static {
		ClientBlockEntityEvents.BLOCK_ENTITY_LOAD.register((be, world) -> {
			if (be instanceof ChunkLoaderBlockEntity) {
				ARMED.add(be.getBlockPos());
			}
		});
		ClientBlockEntityEvents.BLOCK_ENTITY_UNLOAD.register((be, world) -> {
			if (be instanceof ChunkLoaderBlockEntity) {
				ARMED.remove(be.getBlockPos());
			}
		});
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> ARMED.clear());
	}

	private ArmedLoaderCache() {}

	public static Set<BlockPos> armedPositions() {
		return Collections.unmodifiableSet(ARMED);
	}

	public static void setArmed(BlockPos pos, boolean armed) {
		if (armed) {
			ARMED.add(pos);
		} else {
			ARMED.remove(pos);
		}
	}
}