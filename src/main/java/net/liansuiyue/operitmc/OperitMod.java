package net.liansuiyue.operitmc;

import net.fabricmc.api.ModInitializer;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;

import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class OperitMod implements ModInitializer {
	public static final String MOD_ID = "operitmc";

	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	// 26.x：方块/物品构造时就必须绑定 registry id（Properties.setId 门禁）
	public static final ResourceKey<Block> CHUNK_LOADER_KEY = ResourceKey.create(
			Registries.BLOCK, Identifier.fromNamespaceAndPath(MOD_ID, "chunk_loader"));
	public static final ResourceKey<Item> CHUNK_LOADER_ITEM_KEY = ResourceKey.create(
			Registries.ITEM, Identifier.fromNamespaceAndPath(MOD_ID, "chunk_loader"));

	public static Block CHUNK_LOADER;
	public static Item CHUNK_LOADER_ITEM;
	public static BlockEntityType<ChunkLoaderBlockEntity> CHUNK_LOADER_BE;

	@Override
	public void onInitialize() {
		LOGGER.info("OperitMC initializing...");

		CHUNK_LOADER = Registry.register(BuiltInRegistries.BLOCK,
				CHUNK_LOADER_KEY,
				new ChunkLoaderBlock(BlockBehaviour.Properties.of()
						.setId(CHUNK_LOADER_KEY)
						.strength(3.0f, 6.0f)
						.requiresCorrectToolForDrops()));

		CHUNK_LOADER_ITEM = Registry.register(BuiltInRegistries.ITEM,
				CHUNK_LOADER_ITEM_KEY,
				new BlockItem(CHUNK_LOADER, new Item.Properties()
						.setId(CHUNK_LOADER_ITEM_KEY)));

		CHUNK_LOADER_BE = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE,
				id("chunk_loader"),
				new BlockEntityType<>(ChunkLoaderBlockEntity::new, java.util.Set.of(CHUNK_LOADER)));

		// 26.x：第三方物品必须显式挂进创造模式标签页（原版 tab key 为 private，
		// 用同 id ResourceKey 的 intern 机制引用原版实例）
		ResourceKey<CreativeModeTab> FUNCTIONAL_TAB = ResourceKey.create(
				Registries.CREATIVE_MODE_TAB, Identifier.withDefaultNamespace("functional_blocks"));
		CreativeModeTabEvents.modifyOutputEvent(FUNCTIONAL_TAB).register(output ->
				output.accept(CHUNK_LOADER_ITEM));

		LOGGER.info("OperitMC initialized. Chunk loader registered.");
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}