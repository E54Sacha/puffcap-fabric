package io.github.e54sacha.puffcap.test;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import io.github.e54sacha.puffcap.block.SporeLanternBlockEntity;
import io.github.e54sacha.puffcap.registry.ModBlocks;
import io.github.e54sacha.puffcap.registry.ModItems;

/** The kit: every recipe, in every colour, gives the right item; lights give the light they promise. */
public class KitGameTest {
	/** Puts the items in a crafting grid, like a player would, and checks what comes out. */
	@GameTest
	public void everyRecipeGivesTheRightItem(GameTestHelper helper) {
		for (DyeColor colour : DyeColor.values()) {
			Item cap = ModItems.SPORE_CAPS.get(colour);
			Item block = ModBlocks.PUFFCAP_BLOCKS.get(colour).asItem();
			Item nugget = Items.IRON_NUGGET;
			Item glass = Items.GLASS;
			Item none = Items.AIR;

			assertCrafts(helper, 2, 2, ModBlocks.PUFFCAP_BLOCKS.get(colour), 1, cap, cap, cap, cap);
			assertCrafts(helper, 1, 1, cap, 4, block);
			assertCrafts(helper, 3, 3, ModBlocks.SPORE_LAMPS.get(colour), 1,
					nugget, glass, nugget,
					glass, cap, glass,
					nugget, glass, nugget);
			assertCrafts(helper, 2, 1, ModBlocks.SPORE_CARPETS.get(colour), 3, block, block);
			assertCrafts(helper, 1, 3, ModBlocks.SPORE_LANTERNS.get(colour), 2, nugget, cap, nugget);
			assertCrafts(helper, 3, 1, ModItems.SPORE_BOMBS.get(colour), 2, cap, Items.GUNPOWDER, cap);
			// A cap of another colour must not make this colour's block.
			assertCraftsNothing(helper, 2, 2, cap, cap, cap, ModItems.SPORE_CAPS.get(other(colour)));
			assertCraftsNothing(helper, 1, 2, none, cap); // a lone cap is not a recipe
		}
		// The stew takes caps of any colour, even two different ones.
		assertCrafts(helper, 3, 1, ModItems.PUFFCAP_STEW, 1,
				ModItems.SPORE_CAPS.get(DyeColor.RED), Items.BOWL, ModItems.SPORE_CAPS.get(DyeColor.BLUE));
		helper.succeed();
	}

	@GameTest
	public void lanternsLampsAndCarpetsGiveLight(GameTestHelper helper) {
		BlockPos pos = new BlockPos(1, 1, 1);
		for (DyeColor colour : DyeColor.values()) {
			helper.setBlock(pos, ModBlocks.SPORE_LAMPS.get(colour));
			helper.assertValueEqual(15, helper.getBlockState(pos).getLightEmission(), colour.getName() + " lamp light");
			helper.setBlock(pos, ModBlocks.SPORE_CARPETS.get(colour));
			helper.assertValueEqual(6, helper.getBlockState(pos).getLightEmission(), colour.getName() + " carpet light");
			helper.setBlock(pos, ModBlocks.SPORE_LANTERNS.get(colour));
			helper.assertValueEqual(13, helper.getBlockState(pos).getLightEmission(), colour.getName() + " lantern light");
		}
		helper.succeed();
	}

	/** A lantern hung under a block falls off (drops) when that block is removed, like vanilla's lantern. */
	@GameTest
	public void hangingLanternDropsWhenItsCeilingGoes(GameTestHelper helper) {
		BlockPos ceiling = new BlockPos(2, 4, 2);
		BlockPos lantern = ceiling.below();
		helper.setBlock(ceiling, Blocks.STONE);
		helper.setBlock(lantern, ModBlocks.SPORE_LANTERNS.get(DyeColor.CYAN).defaultBlockState().setValue(LanternBlock.HANGING, true));
		helper.setBlock(ceiling, Blocks.AIR);
		helper.succeedWhen(() -> helper.assertBlockPresent(Blocks.AIR, lantern));
	}

	/** Only hanging lanterns sway, so only they carry the block entity the swaying renderer needs. */
	@GameTest
	public void onlyHangingLanternsHaveABlockEntity(GameTestHelper helper) {
		BlockPos hanging = new BlockPos(1, 3, 1);
		BlockPos standing = new BlockPos(3, 1, 3);
		helper.setBlock(hanging.above(), Blocks.STONE);
		helper.setBlock(hanging, ModBlocks.SPORE_LANTERNS.get(DyeColor.ORANGE).defaultBlockState().setValue(LanternBlock.HANGING, true));
		helper.setBlock(standing.below(), Blocks.STONE);
		helper.setBlock(standing, ModBlocks.SPORE_LANTERNS.get(DyeColor.ORANGE));
		helper.assertTrue(helper.getBlockEntity(hanging, SporeLanternBlockEntity.class) != null, "hanging lantern has a block entity");
		helper.assertTrue(helper.getLevel().getBlockEntity(helper.absolutePos(standing)) == null, "standing lantern has none");
		helper.succeed();
	}

	private static void assertCrafts(GameTestHelper helper, int width, int height, ItemLike expected, int count, Item... grid) {
		CraftingInput input = grid(width, height, grid);
		Optional<RecipeHolder<CraftingRecipe>> recipe =
				helper.getLevel().recipeAccess().getRecipeFor(RecipeType.CRAFTING, input, helper.getLevel());
		String what = describe(grid);
		helper.assertTrue(recipe.isPresent(), "no recipe for " + what);
		ItemStack result = recipe.get().value().assemble(input);
		helper.assertValueEqual(expected.asItem(), result.getItem(), "result of " + what);
		helper.assertValueEqual(count, result.getCount(), "count from " + what);
	}

	private static void assertCraftsNothing(GameTestHelper helper, int width, int height, Item... grid) {
		CraftingInput input = grid(width, height, grid);
		helper.assertFalse(helper.getLevel().recipeAccess().getRecipeFor(RecipeType.CRAFTING, input, helper.getLevel()).isPresent(),
				"a recipe accepted " + describe(grid));
	}

	private static CraftingInput grid(int width, int height, Item... items) {
		List<ItemStack> stacks = Arrays.stream(items).map(item -> item == Items.AIR ? ItemStack.EMPTY : new ItemStack(item)).toList();
		return CraftingInput.of(width, height, stacks);
	}

	private static String describe(Item... grid) {
		return Arrays.toString(grid);
	}

	private static DyeColor other(DyeColor colour) {
		return DyeColor.byId((colour.getId() + 1) % DyeColor.values().length);
	}
}
