package io.github.e54sacha.puffcap.client;

import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;

import io.github.e54sacha.puffcap.client.block.SporeLanternModel;
import io.github.e54sacha.puffcap.client.block.SporeLanternRenderer;
import io.github.e54sacha.puffcap.client.entity.PuffcapModel;
import io.github.e54sacha.puffcap.client.entity.PuffcapRenderer;
import io.github.e54sacha.puffcap.registry.ModBlockEntities;
import io.github.e54sacha.puffcap.registry.ModEntities;

/** Client-only setup: how the Puffcap, the thrown Spore Bomb and the swaying lanterns are drawn. */
public class PuffcapClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		ModelLayerRegistry.registerModelLayer(PuffcapModel.LAYER, PuffcapModel::createLayer);
		EntityRenderers.register(ModEntities.PUFFCAP, PuffcapRenderer::new);
		// A flying bomb is drawn as its item picture, like a snowball.
		EntityRenderers.register(ModEntities.SPORE_BOMB, ThrownItemRenderer::new);
		// Hanging lanterns are drawn every frame so they can sway.
		ModelLayerRegistry.registerModelLayer(SporeLanternModel.LAYER, SporeLanternModel::createLayer);
		BlockEntityRenderers.register(ModBlockEntities.SPORE_LANTERN, SporeLanternRenderer::new);
	}
}
