package io.github.e54sacha.puffcap;

import net.minecraft.resources.Identifier;

import net.fabricmc.api.ModInitializer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.github.e54sacha.puffcap.registry.ModBlockEntities;
import io.github.e54sacha.puffcap.registry.ModBlocks;
import io.github.e54sacha.puffcap.registry.ModCreativeTab;
import io.github.e54sacha.puffcap.registry.ModEntities;
import io.github.e54sacha.puffcap.registry.ModItems;

/** Entry point: Fabric calls onInitialize() once, on both the client and the server, while the game starts. */
public class Puffcap implements ModInitializer {
	public static final String MOD_ID = "puffcap";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		// Loading these classes runs their static fields, which register everything.
		// Blocks first: their block items must exist before the creative tab lists them.
		ModBlocks.initialize();
		ModBlockEntities.initialize(); // after blocks: the lantern's block entity lists the 16 lanterns
		ModEntities.initialize();   // before items: the spawn egg needs the entity type
		ModItems.initialize();
		ModCreativeTab.initialize();
		LOGGER.info("Puffcap loaded");
	}

	/** puffcap:<path>, the full name of anything this mod adds. */
	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
