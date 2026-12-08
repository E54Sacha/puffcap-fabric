package io.github.e54sacha.puffcap.client.datagen;

import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;

/**
 * `./gradlew runDatagen` runs this: it writes the JSON files Minecraft reads (models, recipes, loot tables,
 * translations) to src/main/generated, from Java code, so a typo becomes a compile error instead of a missing texture.
 */
public class PuffcapDataGenerator implements DataGeneratorEntrypoint {
	@Override
	public void onInitializeDataGenerator(FabricDataGenerator generator) {
		FabricDataGenerator.Pack pack = generator.createPack();
		pack.addProvider(ModModelProvider::new);
		pack.addProvider(ModItemTagProvider::new);
		pack.addProvider(ModRecipeProvider::new);
		pack.addProvider(ModBlockLootProvider::new);
		pack.addProvider(ModEntityLootProvider::new);
		pack.addProvider(ModLanguageProvider.English::new);
		pack.addProvider(ModLanguageProvider.French::new);
	}
}
