package net.liansuiyue.operitmc.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.liansuiyue.operitmc.ChunkLoaderBlock;
import net.liansuiyue.operitmc.ChunkTicketHelper;
import net.liansuiyue.operitmc.OperitMod;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

public class OperitModClient implements ClientModInitializer {

	@Override
	public void onInitializeClient() {
		// 26.x：原版 gizmos 系统（F3+G 边框同款），Fabric 的 BEFORE_GIZMOS 事件
		// 恰好包在每帧收集域内，提交的 gizmo 当帧渲染，相机偏移由原版自理。
		LevelRenderEvents.BEFORE_GIZMOS.register(ctx -> {
			ClientLevel world = Minecraft.getInstance().level;
			if (world == null) return;

			for (BlockPos pos : ArmedLoaderCache.armedPositions()) {
				BlockState state = world.getBlockState(pos);
				// 每帧实时读 LIT（右键切换走原版方块状态同步，天然实时）
				if (!state.hasProperty(ChunkLoaderBlock.LIT) || !state.getValue(ChunkLoaderBlock.LIT)) {
					continue;
				}
				drawChunkRange(world, pos);
			}
		});
		OperitMod.LOGGER.info("OperitMC client init: chunk loader outline renderer ready");
	}

	private static void drawChunkRange(ClientLevel world, BlockPos loaderPos) {
		// 3x3 区块范围（与 ChunkTicketHelper.RADIUS 一致）
		int cx = loaderPos.getX() >> 4;
		int cz = loaderPos.getZ() >> 4;
		int minX = (cx - ChunkTicketHelper.RADIUS) * 16;
		int minZ = (cz - ChunkTicketHelper.RADIUS) * 16;
		int maxX = (cx + ChunkTicketHelper.RADIUS + 1) * 16;
		int maxZ = (cz + ChunkTicketHelper.RADIUS + 1) * 16;
		int minY = world.getMinY();
		int maxY = world.getMinY() + world.getHeight();

		// 绿色描边+淡绿填充；persistForMillis 让画面在掉帧时也不闪烁
		Gizmos.cuboid(new AABB(minX, minY, minZ, maxX, maxY, maxZ),
				GizmoStyle.strokeAndFill(0xFF32CD32, 1.5f, 0x2832CD32))
				.persistForMillis(100);
	}
}