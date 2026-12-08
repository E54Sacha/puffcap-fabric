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
import io.github.e54sacha.puffcap.entity.SporeBombEntity;

/** The mod's entities: the Puffcap mob (size, stats, where it spawns) and the thrown Spore Bomb. */
public final class ModEntities {
	public static final ResourceKey<EntityType<?>> SPORE_BOMB_KEY = ResourceKey.create(Registries.ENTITY_TYPE, Puffcap.id("spore_bomb"));

	/** Snowball-sized; clients track it within 4 chunks and get its position every 10 ticks, like vanilla throwables. */
	public static final EntityType<SporeBombEntity> SPORE_BOMB = Registry.register(BuiltInRegistries.ENTITY_TYPE, SPORE_BOMB_KEY,
			EntityType.Builder.<SporeBombEntity>of(SporeBombEntity::new, MobCategory.MISC)
					.sized(0.25F, 0.25F)
					.clientTrackingRange(4)
					.updateInterval(10)
					.build(SPORE_BOMB_KEY));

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
