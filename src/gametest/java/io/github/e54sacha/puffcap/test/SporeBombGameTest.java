package io.github.e54sacha.puffcap.test;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import io.github.e54sacha.puffcap.entity.SporeBombEntity;
import io.github.e54sacha.puffcap.registry.ModItems;

/** The Spore Bomb: a bomb dropped near mobs makes them glow, and leaves mobs far away alone. */
public class SporeBombGameTest {
	@GameTest(maxTicks = 100)
	public void makesNearbyMobsGlow(GameTestHelper helper) {
		PuffcapGameTest.floor(helper);
		Pig near = helper.spawnWithNoFreeWill(EntityTypes.PIG, new BlockPos(2, 1, 2));
		Pig far = helper.spawnWithNoFreeWill(EntityTypes.PIG, new BlockPos(7, 1, 7)); // about 6.4 blocks away, outside the cloud

		// Drop a bomb from 3 blocks above the first pig; it falls and bursts on the pig or the floor.
		Vec3 above = helper.absoluteVec(new Vec3(2.5, 4, 2.5));
		SporeBombEntity bomb = new SporeBombEntity(helper.getLevel(), above.x, above.y, above.z,
				new ItemStack(ModItems.SPORE_BOMBS.get(DyeColor.MAGENTA)));
		helper.getLevel().addFreshEntity(bomb);

		helper.succeedWhen(() -> {
			helper.assertTrue(bomb.isRemoved(), "bomb has burst");
			helper.assertTrue(near.hasEffect(MobEffects.GLOWING), "the pig next to the burst glows");
			helper.assertFalse(far.hasEffect(MobEffects.GLOWING), "the far pig does not glow");
		});
	}
}
