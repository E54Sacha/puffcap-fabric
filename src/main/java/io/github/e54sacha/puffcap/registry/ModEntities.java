package io.github.e54sacha.puffcap.registry;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.levelgen.Heightmap;

import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;

import io.github.e54sacha.puffcap.Puffcap;
import io.github.e54sacha.puffcap.entity.PuffcapEntity;

/** The Puffcap mob: its type (size, category), its stats, and where it spawns. */
public final class ModEntities {
	public static final ResourceKey<EntityType<?>> PUFFCAP_KEY = ResourceKey.create(Registries.ENTITY_TYPE, Puffcap.id("puffcap"));

	/** Fox-sized: 0.6 blocks wide, 0.75 tall. CREATURE = spawns like passive animals. */
	public static final EntityType<PuffcapEntity> PUFFCAP = Registry.register(BuiltInRegistries.ENTITY_TYPE, PUFFCAP_KEY,
			EntityType.Builder.<PuffcapEntity>of(PuffcapEntity::new, MobCategory.CREATURE)
					.sized(0.6F, 0.75F)
					.eyeHeight(0.45F)
					.build(PUFFCAP_KEY));

	private ModEntities() {
	}

	public static void initialize() {
		FabricDefaultAttributeRegistry.register(PUFFCAP, PuffcapEntity.createAttributes());

		// Spawns on the ground in dark forests, in groups of 2 to 4. Weight 10 is about as common as rabbits.
		SpawnPlacements.register(PUFFCAP, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
				Mob::checkMobSpawnRules);
		BiomeModifications.addSpawn(BiomeSelectors.includeByKey(Biomes.DARK_FOREST), MobCategory.CREATURE, PUFFCAP, 10, 2, 4);
	}
}
