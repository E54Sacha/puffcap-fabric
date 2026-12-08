package io.github.e54sacha.puffcap.registry;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.Function;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CarpetBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.PushReaction;

import io.github.e54sacha.puffcap.Puffcap;
import io.github.e54sacha.puffcap.block.SporeLanternBlock;

/**
 * The mod's blocks, one of each per dye colour (16): "red_puffcap_block", "red_spore_lamp", "red_spore_lantern"…
 * Each one also gets an item with the same name, so it can sit in an inventory.
 */
public final class ModBlocks {
	/** Decorative block made of spore caps, soft like a mushroom block. */
	public static final Map<DyeColor, Block> PUFFCAP_BLOCKS = perColour("puffcap_block", Block::new, colour -> BlockBehaviour.Properties.of()
			.mapColor(colour.getMapColor())
			.strength(0.2F)
			.sound(SoundType.WOOL));

	/** Glowing spore orb: gives the brightest light there is (15), like glowstone. */
	public static final Map<DyeColor, Block> SPORE_LAMPS = perColour("spore_lamp", Block::new, colour -> BlockBehaviour.Properties.of()
			.mapColor(colour.getMapColor())
			.strength(0.3F)
			.sound(SoundType.GLASS)
			.lightLevel(state -> 15));

	/** A thin mycelium mat dotted with glowing spores: soft light (6) for floors and paths. Behaves like a vanilla carpet. */
	public static final Map<DyeColor, Block> SPORE_CARPETS = perColour("spore_carpet", CarpetBlock::new, colour -> BlockBehaviour.Properties.of()
			.mapColor(colour.getMapColor())
			.strength(0.1F)
			.sound(SoundType.MOSS_CARPET)
			.ignitedByLava()
			.lightLevel(state -> 6));

	/** A small glowing pod (light 13) that hangs under a block or stands on one, like vanilla's lantern. */
	public static final Map<DyeColor, Block> SPORE_LANTERNS = perColour("spore_lantern",
			(BiFunction<DyeColor, BlockBehaviour.Properties, Block>) SporeLanternBlock::new, colour -> BlockBehaviour.Properties.of()
			.mapColor(colour.getMapColor())
			.strength(0.5F)
			.sound(SoundType.SHROOMLIGHT)
			.lightLevel(state -> 13)
			.noOcclusion()
			.pushReaction(PushReaction.POPPED));

	private ModBlocks() {
	}

	/** Registers "<colour>_<name>" for every dye colour, in DyeColor order (white first, pink last). */
	private static Map<DyeColor, Block> perColour(String name, Function<BlockBehaviour.Properties, Block> factory,
			Function<DyeColor, BlockBehaviour.Properties> properties) {
		return perColour(name, (colour, props) -> factory.apply(props), properties);
	}

	/** Same, for blocks that need to know their own colour (the lantern's drifting spores). */
	private static Map<DyeColor, Block> perColour(String name, BiFunction<DyeColor, BlockBehaviour.Properties, Block> factory,
			Function<DyeColor, BlockBehaviour.Properties> properties) {
		Map<DyeColor, Block> blocks = new EnumMap<>(DyeColor.class);
		for (DyeColor colour : DyeColor.values()) {
			blocks.put(colour, register(colour.getName() + "_" + name, props -> factory.apply(colour, props), properties.apply(colour)));
		}
		return Collections.unmodifiableMap(blocks);
	}

	private static Block register(String name, Function<BlockBehaviour.Properties, Block> factory, BlockBehaviour.Properties properties) {
		ResourceKey<Block> blockKey = ResourceKey.create(Registries.BLOCK, Puffcap.id(name));
		ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, Puffcap.id(name));

		Block block = Registry.register(BuiltInRegistries.BLOCK, blockKey, factory.apply(properties.setId(blockKey)));
		// useBlockDescriptionPrefix: the item shows the block's name instead of needing its own translation.
		Registry.register(BuiltInRegistries.ITEM, itemKey,
				new BlockItem(block, new Item.Properties().useBlockDescriptionPrefix().setId(itemKey)));
		return block;
	}

	/** Called from Puffcap.onInitialize() so the static fields above run at the right time. */
	public static void initialize() {
	}
}
