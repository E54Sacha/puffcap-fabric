package io.github.e54sacha.puffcap.registry;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;

import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;

import io.github.e54sacha.puffcap.Puffcap;
import io.github.e54sacha.puffcap.block.SporeLanternBlockEntity;

/** Block entities: one type shared by the 16 Spore Lanterns. */
public final class ModBlockEntities {
	public static final BlockEntityType<SporeLanternBlockEntity> SPORE_LANTERN = Registry.register(
			BuiltInRegistries.BLOCK_ENTITY_TYPE, Puffcap.id("spore_lantern"),
			FabricBlockEntityTypeBuilder.create(SporeLanternBlockEntity::new,
					ModBlocks.SPORE_LANTERNS.values().toArray(Block[]::new)).build());

	private ModBlockEntities() {
	}

	/** Called from Puffcap.onInitialize(), after ModBlocks. */
	public static void initialize() {
	}
}
