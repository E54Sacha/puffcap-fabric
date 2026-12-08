package io.github.e54sacha.puffcap.client;

import net.minecraft.client.renderer.entity.EntityRenderers;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;

import io.github.e54sacha.puffcap.client.entity.PuffcapModel;
import io.github.e54sacha.puffcap.client.entity.PuffcapRenderer;
import io.github.e54sacha.puffcap.registry.ModEntities;

/** Client-only setup: how the Puffcap is drawn. */
public class PuffcapClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		ModelLayerRegistry.registerModelLayer(PuffcapModel.LAYER, PuffcapModel::createLayer);
		EntityRenderers.register(ModEntities.PUFFCAP, PuffcapRenderer::new);
	}
}
