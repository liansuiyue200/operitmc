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
 * 客户端缓存「已武装」的区块加载器位置。
 * 通过 Fabric API 的 BlockEntity 加载/卸载事件维护集合：
 * 只要有加载器 BE 出现在客户端世界且 lit=true 就纳入渲染集合。
 */
public final class ArmedLoaderCache {
	private static final Set<BlockPos> ARMED = Collections.synchronizedSet(new HashSet<>());

	static {
		ClientBlockEntityEvents.BLOCK_ENTITY_LOAD.register((be, world) -> {
			if (be instanceof ChunkLoaderBlockEntity cl && cl.isArmed()) {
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