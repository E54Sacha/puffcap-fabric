package io.github.e54sacha.puffcap.client.datagen;

import java.util.concurrent.CompletableFuture;

import net.minecraft.advancements.Advancement;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.block.Block;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;

import io.github.e54sacha.puffcap.registry.ModBlocks;
import io.github.e54sacha.puffcap.registry.ModItems;

/** Crafting recipes. Each one unlocks in the recipe book once the player has the cap it needs. */
public class ModRecipeProvider extends FabricRecipeProvider {
	public ModRecipeProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
		super(output, registries);
	}

	@Override
	protected RecipeProvider createRecipeProvider(HolderLookup.Provider registries,
			BootstrapContext<Recipe<?>> recipeContext, BootstrapContext<Advancement> advancementContext) {
		return new RecipeProvider(recipeContext, advancementContext) {
			@Override
			public void buildRecipes() {
				// The same three recipes in every colour: a red cap makes a red block and a red lamp.
				for (DyeColor colour : DyeColor.values()) {
					Item cap = ModItems.SPORE_CAPS.get(colour);
					Block block = ModBlocks.PUFFCAP_BLOCKS.get(colour);
					String hasCap = getHasName(cap);

					// 2×2 caps → 1 Puffcap block, and back again.
					shaped(RecipeCategory.BUILDING_BLOCKS, block)
							.pattern("ss")
							.pattern("ss")
							.define('s', cap)
							.unlockedBy(hasCap, has(cap))
							.save(output);
					shapeless(RecipeCategory.MISC, cap, 4)
							.requires(block)
							.unlockedBy(getHasName(block), has(block))
							.save(output, colour.getName() + "_spore_cap_from_puffcap_block");

					// The orb in its frame: iron nuggets in the corners, glass on the sides, the cap in the middle.
					shaped(RecipeCategory.DECORATIONS, ModBlocks.SPORE_LAMPS.get(colour))
							.pattern("ngn")
							.pattern("gsg")
							.pattern("ngn")
							.define('n', Items.IRON_NUGGET)
							.define('g', Items.GLASS)
							.define('s', cap)
							.unlockedBy(hasCap, has(cap))
							.save(output);

					// Like wool and carpet: 2 blocks side by side → 3 carpets.
					shaped(RecipeCategory.DECORATIONS, ModBlocks.SPORE_CARPETS.get(colour), 3)
							.pattern("bb")
							.define('b', block)
							.unlockedBy(getHasName(block), has(block))
							.save(output);

					// Like vanilla's lantern but lighter: a nugget above and below the cap → 2 lanterns.
					shaped(RecipeCategory.DECORATIONS, ModBlocks.SPORE_LANTERNS.get(colour), 2)
							.pattern("n")
							.pattern("s")
							.pattern("n")
							.define('n', Items.IRON_NUGGET)
							.define('s', cap)
							.unlockedBy(hasCap, has(cap))
							.save(output);

					// Gunpowder packed with two caps of the colour → 2 bombs; the cloud takes that colour.
					shapeless(RecipeCategory.COMBAT, ModItems.SPORE_BOMBS.get(colour), 2)
							.requires(Items.GUNPOWDER)
							.requires(cap, 2)
							.unlockedBy(hasCap, has(cap))
							.save(output);
				}

				// A bowl and two spore caps of any colour (even two different ones).
				shapeless(RecipeCategory.FOOD, ModItems.PUFFCAP_STEW)
						.requires(Items.BOWL)
						.requires(tag(ModItems.SPORE_CAPS_TAG))
						.requires(tag(ModItems.SPORE_CAPS_TAG))
						.unlockedBy("has_spore_cap", has(ModItems.SPORE_CAPS_TAG))
						.save(output);
			}
		};
	}

	@Override
	public String getName() {
		return "Puffcap recipes";
	}
}
