package io.github.e54sacha.puffcap.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import io.github.e54sacha.puffcap.registry.ModBlockEntities;

/**
 * Stores nothing: it only exists so the client can attach a renderer (SporeLanternRenderer) that draws the
 * hanging pod swaying, which a normal block model can't do.
 */
public class SporeLanternBlockEntity extends BlockEntity {
	public SporeLanternBlockEntity(BlockPos pos, BlockState state) {
		super(ModBlockEntities.SPORE_LANTERN, pos, state);
	}
}
