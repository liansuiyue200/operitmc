package net.liansuiyue.operitmc.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.liansuiyue.operitmc.OperitMod;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;

public class OperitModClient implements ClientModInitializer {
	private static final float R = 0f, G = 1f, B = 0f, A = 0.6f;

	@Override
	public void onInitializeClient() {
		WorldRenderEvents.AFTER_ENTITIES.register(context -> {
			Level world = context.world();
			if (world == null) return;
			for (BlockPos pos : ArmedLoaderCache.armedPositions()) {
				drawChunkRange(context, pos);
			}
		});
		OperitMod.LOGGER.info("OperitMC client init: chunk loader outline renderer ready");
	}

	private static void drawChunkRange(WorldRenderEvents.Context context, BlockPos loaderPos) {
		var matrices = context.matrixStack();
		var consumers = context.consumers();
		if (matrices == null || consumers == null) return;

		ChunkPos center = new ChunkPos(loaderPos);
		// 3x3 区块范围线框
		int minX = (center.x - 1) * 16;
		int minZ = (center.z - 1) * 16;
		int maxX = (center.x + 2) * 16;
		int maxZ = (center.z + 2) * 16;
		int minY = world.getMinY();
		int maxY = world.getMaxY();

		double camX = context.camera().getPosition().x;
		double camY = context.camera().getPosition().y;
		double camZ = context.camera().getPosition().z;

		PoseStack ps = matrices;
		ps.pushPose();
		ps.translate(-camX, -camY, -camZ);

		VertexConsumer vc = consumers.getBuffer(RenderType.lines());
		LevelRenderer.renderLineBox(ps, vc, minX, minY, minZ, maxX, maxY, maxZ, R, G, B, A);

		ps.popPose();
	}
}