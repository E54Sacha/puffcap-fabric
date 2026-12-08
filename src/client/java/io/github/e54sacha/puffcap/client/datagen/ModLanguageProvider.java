package io.github.e54sacha.puffcap.client.datagen;

import java.util.concurrent.CompletableFuture;

import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.DyeColor;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider;

import io.github.e54sacha.puffcap.registry.ModBlocks;
import io.github.e54sacha.puffcap.registry.ModEntities;
import io.github.e54sacha.puffcap.registry.ModItems;

/** Names shown in game, one class per language (lang/en_us.json, lang/fr_fr.json). */
public final class ModLanguageProvider {
	private ModLanguageProvider() {
	}

	public static class English extends FabricLanguageProvider {
		public English(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
			super(output, "en_us", registries);
		}

		@Override
		public void generateTranslations(HolderLookup.Provider registries, TranslationBuilder names) {
			names.add("itemGroup.puffcap", "Puffcap");
			names.add(ModItems.PUFFCAP_STEW, "Puffcap Stew");
			names.add(ModEntities.PUFFCAP, "Puffcap");
			names.add(ModItems.PUFFCAP_SPAWN_EGG, "Puffcap Spawn Egg");
			for (DyeColor colour : DyeColor.values()) {
				String c = english(colour);
				names.add(ModItems.SPORE_CAPS.get(colour), c + " Spore Cap");
				names.add(ModBlocks.PUFFCAP_BLOCKS.get(colour), c + " Puffcap Block");
				names.add(ModBlocks.SPORE_LAMPS.get(colour), c + " Spore Lamp");
				names.add(ModBlocks.SPORE_CARPETS.get(colour), c + " Spore Carpet");
				names.add(ModBlocks.SPORE_LANTERNS.get(colour), c + " Spore Lantern");
				names.add(ModItems.SPORE_BOMBS.get(colour), c + " Spore Bomb");
			}
			names.add(ModEntities.SPORE_BOMB, "Spore Bomb");
		}

		/** "light_blue" → "Light Blue", the same words as vanilla's dyes. */
		private static String english(DyeColor colour) {
			StringBuilder name = new StringBuilder();
			for (String word : colour.getName().split("_")) {
				name.append(name.isEmpty() ? "" : " ").append(Character.toUpperCase(word.charAt(0))).append(word.substring(1));
			}
			return name.toString();
		}
	}

	public static class French extends FabricLanguageProvider {
		public French(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
			super(output, "fr_fr", registries);
		}

		@Override
		public void generateTranslations(HolderLookup.Provider registries, TranslationBuilder names) {
			names.add("itemGroup.puffcap", "Puffcap");
			names.add(ModItems.PUFFCAP_STEW, "Ragoût de Puffcap");
			names.add(ModEntities.PUFFCAP, "Puffcap");
			names.add(ModItems.PUFFCAP_SPAWN_EGG, "Œuf d’apparition de Puffcap");
			for (DyeColor colour : DyeColor.values()) {
				// "chapeau", "bloc", "tapis" are masculine; "lampe", "lanterne", "bombe" are feminine: the colour agrees with each.
				names.add(ModItems.SPORE_CAPS.get(colour), "Chapeau de spores " + masculine(colour));
				names.add(ModBlocks.PUFFCAP_BLOCKS.get(colour), "Bloc de Puffcap " + masculine(colour));
				names.add(ModBlocks.SPORE_LAMPS.get(colour), "Lampe à spores " + feminine(colour));
				names.add(ModBlocks.SPORE_CARPETS.get(colour), "Tapis de spores " + masculine(colour));
				names.add(ModBlocks.SPORE_LANTERNS.get(colour), "Lanterne à spores " + feminine(colour));
				names.add(ModItems.SPORE_BOMBS.get(colour), "Bombe à spores " + feminine(colour));
			}
			names.add(ModEntities.SPORE_BOMB, "Bombe à spores");
		}

		/** The colour words vanilla Minecraft uses in French. */
		private static String masculine(DyeColor colour) {
			return switch (colour) {
				case WHITE -> "blanc";
				case LIGHT_GRAY -> "gris clair";
				case GRAY -> "gris";
				case BLACK -> "noir";
				case BROWN -> "marron";
				case RED -> "rouge";
				case ORANGE -> "orange";
				case YELLOW -> "jaune";
				case LIME -> "vert clair";
				case GREEN -> "vert";
				case CYAN -> "cyan";
				case LIGHT_BLUE -> "bleu clair";
				case BLUE -> "bleu";
				case PURPLE -> "violet";
				case MAGENTA -> "magenta";
				case PINK -> "rose";
			};
		}

		/** Compound colours ("bleu clair") and colours named after things ("marron", "orange") don't change. */
		private static String feminine(DyeColor colour) {
			return switch (colour) {
				case WHITE -> "blanche";
				case GRAY -> "grise";
				case BLACK -> "noire";
				case GREEN -> "verte";
				case BLUE -> "bleue";
				case PURPLE -> "violette";
				default -> masculine(colour);
			};
		}
	}
}
