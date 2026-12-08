package io.github.e54sacha.puffcap.client.datagen;

import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.model.ItemModelUtils;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.client.data.models.model.TextureMapping;
import net.minecraft.client.data.models.model.TexturedModel;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.resources.Identifier;

import net.fabricmc.fabric.api.client.datagen.v1.provider.FabricModelProvider;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;

import io.github.e54sacha.puffcap.registry.ModBlocks;
import io.github.e54sacha.puffcap.registry.ModItems;

/** How each block and item looks: which texture goes where. */
public class ModModelProvider extends FabricModelProvider {
	public ModModelProvider(FabricPackOutput output) {
		super(output);
	}

	@Override
	public void generateBlockStateModels(BlockModelGenerators blocks) {
		// A plain cube with the same texture on all six faces (textures/block/<name>.png).
		ModBlocks.PUFFCAP_BLOCKS.values().forEach(blocks::createTrivialCube);
		ModBlocks.SPORE_LAMPS.values().forEach(blocks::createTrivialCube);
		// Vanilla's carpet shape (1/16 of a block thick), with our texture on it.
		ModBlocks.SPORE_CARPETS.values().forEach(carpet -> blocks.createTrivialBlock(carpet, TexturedModel.CARPET));
	}

	@Override
	public void generateItemModels(ItemModelGenerators items) {
		// A flat picture in the hand and the inventory (textures/item/<name>.png).
		ModItems.SPORE_CAPS.values().forEach(cap -> items.generateFlatItem(cap, ModelTemplates.FLAT_ITEM));
		items.generateFlatItem(ModItems.PUFFCAP_SPAWN_EGG, ModelTemplates.FLAT_ITEM);

		// The stew is two layers: Minecraft's own bowl, then our soup on top. Every vanilla stew is built
		// from the same bowl, so ours matches them exactly without copying Mojang's texture into the mod.
		Material vanillaBowl = new Material(Identifier.withDefaultNamespace("item/bowl"));
		Identifier stewModel = ModelTemplates.TWO_LAYERED_ITEM.create(
				ModItems.PUFFCAP_STEW,
				TextureMapping.layered(vanillaBowl, TextureMapping.getItemTexture(ModItems.PUFFCAP_STEW)),
				items.modelOutput
		);
		items.itemModelOutput.accept(ModItems.PUFFCAP_STEW, ItemModelUtils.plainModel(stewModel));
	}
}
