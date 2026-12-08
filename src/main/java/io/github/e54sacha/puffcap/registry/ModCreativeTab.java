package io.github.e54sacha.puffcap.registry;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;

import net.minecraft.world.item.CreativeModeTabs;

import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;

import io.github.e54sacha.puffcap.Puffcap;

/** A "Puffcap" tab in the creative inventory with everything the mod adds. */
public final class ModCreativeTab {
	public static final ResourceKey<CreativeModeTab> KEY =
			ResourceKey.create(BuiltInRegistries.CREATIVE_MODE_TAB.key(), Puffcap.id("puffcap"));

	public static final CreativeModeTab TAB = FabricCreativeModeTab.builder()
			.icon(() -> new ItemStack(ModItems.SPORE_CAPS.get(DyeColor.RED)))
			.title(Component.translatable("itemGroup.puffcap"))
			.displayItems((params, output) -> {
				// One group per kind, each in dye order: caps, blocks, carpets, lamps, lanterns, bombs.
				ModItems.SPORE_CAPS.values().forEach(output::accept);
				ModBlocks.PUFFCAP_BLOCKS.values().forEach(output::accept);
				ModBlocks.SPORE_CARPETS.values().forEach(output::accept);
				ModBlocks.SPORE_LAMPS.values().forEach(output::accept);
				ModBlocks.SPORE_LANTERNS.values().forEach(output::accept);
				ModItems.SPORE_BOMBS.values().forEach(output::accept);
				output.accept(ModItems.PUFFCAP_STEW);
				output.accept(ModItems.PUFFCAP_SPAWN_EGG);
			})
			.build();

	private ModCreativeTab() {
	}

	public static void initialize() {
		Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, KEY, TAB);
		// Also with the vanilla spawn eggs, where players look for them.
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.SPAWN_EGGS).register(tab -> tab.accept(ModItems.PUFFCAP_SPAWN_EGG));
	}
}
