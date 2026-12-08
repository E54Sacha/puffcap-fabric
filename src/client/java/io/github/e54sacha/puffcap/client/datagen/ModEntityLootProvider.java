package io.github.e54sacha.puffcap.client.datagen;

import java.util.concurrent.CompletableFuture;

import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricEntityLootSubProvider;

import io.github.e54sacha.puffcap.entity.PuffcapEntity;
import io.github.e54sacha.puffcap.registry.ModEntities;
import io.github.e54sacha.puffcap.registry.ModItems;

/** What a Puffcap drops: 1 to 2 spore caps of its own colour (one table per colour, picked in PuffcapEntity). */
public class ModEntityLootProvider extends FabricEntityLootSubProvider {
	public ModEntityLootProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
		super(output, registries);
	}

	@Override
	public void generate() {
		// The type's own table stays empty: PuffcapEntity always uses the table of its colour instead.
		add(ModEntities.PUFFCAP, LootTable.lootTable());
		for (DyeColor colour : DyeColor.values()) {
			add(ModEntities.PUFFCAP, PuffcapEntity.LOOT_TABLES.get(colour), LootTable.lootTable().withPool(LootPool.lootPool()
					.setRolls(ContextIntProviders.exactly(1))
					.add(LootItem.lootTableItem(ModItems.SPORE_CAPS.get(colour))
							.apply(SetItemCountFunction.setCount(ContextIntProviders.between(1, 2))))));
		}
	}
}
