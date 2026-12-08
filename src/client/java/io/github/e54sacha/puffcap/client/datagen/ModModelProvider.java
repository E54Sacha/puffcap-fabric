package io.github.e54sacha.puffcap.client.datagen;

import java.util.Optional;

import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.MultiVariant;
import net.minecraft.client.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.client.data.models.model.ItemModelUtils;
import net.minecraft.client.data.models.model.ModelTemplate;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.client.data.models.model.TextureMapping;
import net.minecraft.client.data.models.model.TextureSlot;
import net.minecraft.client.data.models.model.TexturedModel;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LanternBlock;

import net.fabricmc.fabric.api.client.datagen.v1.provider.FabricModelProvider;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;

import io.github.e54sacha.puffcap.Puffcap;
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
		ModBlocks.SPORE_LANTERNS.values().forEach(lantern -> createSporeLantern(blocks, lantern));
	}

	// The pod's shape is drawn by hand once (assets/puffcap/models/block/template_spore_lantern*.json);
	// each colour's model only says which texture to put on it.
	private static final ModelTemplate LANTERN = new ModelTemplate(
			Optional.of(Puffcap.id("block/template_spore_lantern")), Optional.empty(), TextureSlot.LANTERN);
	private static final ModelTemplate HANGING_LANTERN = new ModelTemplate(
			Optional.of(Puffcap.id("block/template_spore_lantern_hanging")), Optional.of("_hanging"), TextureSlot.LANTERN);

	/** Two models per colour, standing and hanging; the block state picks one from the HANGING property. */
	private static void createSporeLantern(BlockModelGenerators blocks, Block lantern) {
		TextureMapping texture = TextureMapping.singleSlot(TextureSlot.LANTERN, TextureMapping.getBlockTexture(lantern));
		MultiVariant standing = BlockModelGenerators.plainVariant(LANTERN.create(lantern, texture, blocks.modelOutput));
		MultiVariant hanging = BlockModelGenerators.plainVariant(HANGING_LANTERN.create(lantern, texture, blocks.modelOutput));
		blocks.blockStateOutput.accept(MultiVariantGenerator.dispatch(lantern)
				.with(BlockModelGenerators.createBooleanModelDispatch(LanternBlock.HANGING, hanging, standing)));
	}

	@Override
	public void generateItemModels(ItemModelGenerators items) {
		// A flat picture in the hand and the inventory (textures/item/<name>.png).
		ModItems.SPORE_CAPS.values().forEach(cap -> items.generateFlatItem(cap, ModelTemplates.FLAT_ITEM));
		items.generateFlatItem(ModItems.PUFFCAP_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
		ModItems.SPORE_BOMBS.values().forEach(bomb -> items.generateFlatItem(bomb, ModelTemplates.FLAT_ITEM));
		// Like vanilla's lantern, the item is a flat picture rather than the 3D block (textures/item/<colour>_spore_lantern.png).
		ModBlocks.SPORE_LANTERNS.values().forEach(lantern -> items.generateFlatItem(lantern.asItem(), ModelTemplates.FLAT_ITEM));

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
