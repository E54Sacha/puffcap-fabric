package io.github.e54sacha.puffcap.client.datagen;

import java.util.concurrent.CompletableFuture;

import net.minecraft.core.HolderLookup;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootSubProvider;

import io.github.e54sacha.puffcap.registry.ModBlocks;

/** What a block drops when mined. Without a loot table, a block drops nothing. */
public class ModBlockLootProvider extends FabricBlockLootSubProvider {
	public ModBlockLootProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
		super(output, registries);
	}

	@Override
	public void generate() {
		ModBlocks.PUFFCAP_BLOCKS.values().forEach(this::dropSelf);
		ModBlocks.SPORE_LAMPS.values().forEach(this::dropSelf);
		ModBlocks.SPORE_CARPETS.values().forEach(this::dropSelf);
		ModBlocks.SPORE_LANTERNS.values().forEach(this::dropSelf);
	}
}
