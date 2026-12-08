package io.github.e54sacha.puffcap.client.datagen;

import java.util.concurrent.CompletableFuture;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;

import io.github.e54sacha.puffcap.registry.ModItems;

/** Item tags: named groups of items a recipe can accept as one ingredient. */
public class ModItemTagProvider extends FabricTagsProvider.ItemTagsProvider {
	public ModItemTagProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
		super(output, registries);
	}

	@Override
	protected void addTags(HolderLookup.Provider registries) {
		// puffcap:spore_caps = the 16 coloured caps, so the stew takes any colour.
		var sporeCaps = builder(ModItems.SPORE_CAPS_TAG);
		ModItems.SPORE_CAPS.values().forEach(cap -> sporeCaps.add(BuiltInRegistries.ITEM.getResourceKey(cap).orElseThrow()));
	}
}
