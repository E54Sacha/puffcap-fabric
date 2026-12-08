package io.github.e54sacha.puffcap.test;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import io.github.e54sacha.puffcap.entity.PuffcapEntity;
import io.github.e54sacha.puffcap.registry.ModEntities;
import io.github.e54sacha.puffcap.registry.ModItems;

/** The Puffcap mob: it spawns, keeps its colour when the world is saved, and drops caps of that colour. */
public class PuffcapGameTest {
	static void floor(GameTestHelper helper) {
		for (int x = 0; x < 8; x++) {
			for (int z = 0; z < 8; z++) {
				helper.setBlock(x, 0, z, Blocks.STONE);
			}
		}
	}

	@GameTest
	public void dropsCapsOfItsColour(GameTestHelper helper) {
		floor(helper);
		BlockPos pos = new BlockPos(3, 1, 3);
		PuffcapEntity puffcap = helper.spawn(ModEntities.PUFFCAP, pos);
		puffcap.setColour(DyeColor.LIME);
		puffcap.kill(helper.getLevel());

		helper.succeedWhen(() -> {
			helper.assertItemEntityPresent(ModItems.SPORE_CAPS.get(DyeColor.LIME), pos, 3);
			helper.assertItemEntityNotPresent(ModItems.SPORE_CAPS.get(DyeColor.RED), pos, 3);
		});
	}

	@GameTest
	public void keepsItsColourWhenSaved(GameTestHelper helper) {
		floor(helper);
		PuffcapEntity puffcap = helper.spawn(ModEntities.PUFFCAP, new BlockPos(3, 1, 3));
		puffcap.setColour(DyeColor.PURPLE);

		// Save it the way the world does, then load the data into a fresh Puffcap.
		TagValueOutput saved = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, helper.getLevel().registryAccess());
		puffcap.saveWithoutId(saved);
		CompoundTag tag = saved.buildResult();
		PuffcapEntity loaded = new PuffcapEntity(ModEntities.PUFFCAP, helper.getLevel());
		loaded.load(TagValueInput.create(ProblemReporter.DISCARDING, helper.getLevel().registryAccess(), tag));

		helper.assertValueEqual(DyeColor.PURPLE, loaded.getColour(), "colour after loading");
		helper.succeed();
	}
}
