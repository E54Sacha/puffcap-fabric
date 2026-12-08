package io.github.e54sacha.puffcap.registry;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import java.util.function.Function;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.level.block.DispenserBlock;

import io.github.e54sacha.puffcap.Puffcap;
import io.github.e54sacha.puffcap.item.SporeBombItem;

/** The mod's items (block items are registered in ModBlocks). */
public final class ModItems {
	/** What a Puffcap drops, in its own colour: "red_spore_cap"… The ingredient for that colour's block and lamp. */
	public static final Map<DyeColor, Item> SPORE_CAPS = sporeCaps();

	/** All 16 spore caps, so a recipe can accept any colour (the stew). Filled by data generation. */
	public static final TagKey<Item> SPORE_CAPS_TAG = TagKey.create(Registries.ITEM, Puffcap.id("spore_caps"));

	/** Filling like mushroom stew, plus 30 seconds of night vision for exploring dark forests. */
	public static final FoodProperties PUFFCAP_STEW_FOOD = new FoodProperties.Builder()
			.nutrition(6)
			.saturationModifier(0.6F)
			.build();
	public static final Consumable PUFFCAP_STEW_EFFECT = Consumables.defaultFood()
			// 20 ticks = 1 second
			.onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 30 * 20), 1.0F))
			.build();
	public static final Item PUFFCAP_STEW = register(
			"puffcap_stew",
			Item::new,
			new Item.Properties()
					.stacksTo(1)
					.food(PUFFCAP_STEW_FOOD, PUFFCAP_STEW_EFFECT)
					// Gives the bowl back, like vanilla stews.
					.usingConvertsTo(Items.BOWL)
	);

	/** Creative-mode egg that spawns a Puffcap of a random colour. */
	public static final Item PUFFCAP_SPAWN_EGG = register("puffcap_spawn_egg", SpawnEggItem::new,
			new Item.Properties().spawnEgg(ModEntities.PUFFCAP));

	/** Thrown puffball, one per colour: its spore cloud makes mobs glow and pushes them back a little. */
	public static final Map<DyeColor, Item> SPORE_BOMBS = sporeBombs();

	private ModItems() {
	}

	private static Map<DyeColor, Item> sporeBombs() {
		Map<DyeColor, Item> bombs = new EnumMap<>(DyeColor.class);
		for (DyeColor colour : DyeColor.values()) {
			bombs.put(colour, register(colour.getName() + "_spore_bomb", props -> new SporeBombItem(colour, props),
					new Item.Properties().stacksTo(16)));
		}
		return Collections.unmodifiableMap(bombs);
	}

	private static Map<DyeColor, Item> sporeCaps() {
		Map<DyeColor, Item> caps = new EnumMap<>(DyeColor.class);
		for (DyeColor colour : DyeColor.values()) {
			caps.put(colour, register(colour.getName() + "_spore_cap", Item::new, new Item.Properties()));
		}
		return Collections.unmodifiableMap(caps);
	}

	private static Item register(String name, Function<Item.Properties, Item> factory, Item.Properties properties) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, Puffcap.id(name));
		return Registry.register(BuiltInRegistries.ITEM, key, factory.apply(properties.setId(key)));
	}

	/** Called from Puffcap.onInitialize() so the static fields above run at the right time. */
	public static void initialize() {
		// Dispensers fire bombs instead of dropping them (uses SporeBombItem.asProjectile).
		SPORE_BOMBS.values().forEach(DispenserBlock::registerProjectileBehavior);
	}
}
