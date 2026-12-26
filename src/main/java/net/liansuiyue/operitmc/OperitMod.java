package net.liansuiyue.operitmc;

import net.fabricmc.api.ModInitializer;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class OperitMod implements ModInitializer {
	public static final String MOD_ID = "operitmc";

	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static Block CHUNK_LOADER;
	public static BlockEntityType<ChunkLoaderBlockEntity> CHUNK_LOADER_BE;

	@Override
	public void onInitialize() {
		LOGGER.info("OperitMC initializing...");

		CHUNK_LOADER = Registry.register(BuiltInRegistries.BLOCK,
				id("chunk_loader"),
				new ChunkLoaderBlock(BlockBehaviour.Properties.of()
						.strength(3.0f, 6.0f)
						.requiresCorrectToolForDrops()));

		Registry.register(BuiltInRegistries.ITEM,
				id("chunk_loader"),
				new BlockItem(CHUNK_LOADER, new Item.Properties()));

		CHUNK_LOADER_BE = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE,
				id("chunk_loader"),
				BlockEntityType.Builder.create(ChunkLoaderBlockEntity::new, CHUNK_LOADER).build(null));

		LOGGER.info("OperitMC initialized. Chunk loader registered.");
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}