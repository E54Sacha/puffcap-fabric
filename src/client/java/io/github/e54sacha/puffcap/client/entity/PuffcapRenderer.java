package io.github.e54sacha.puffcap.client.entity;

import java.util.EnumMap;
import java.util.Map;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.item.DyeColor;

import io.github.e54sacha.puffcap.Puffcap;
import io.github.e54sacha.puffcap.entity.PuffcapEntity;

/** Draws Puffcaps: the shared model, with the texture of each one's colour (textures/entity/puffcap/<colour>.png). */
public class PuffcapRenderer extends MobRenderer<PuffcapEntity, PuffcapRenderState, PuffcapModel> {
	private static final Map<DyeColor, Identifier> TEXTURES = new EnumMap<>(DyeColor.class);

	static {
		for (DyeColor colour : DyeColor.values()) {
			TEXTURES.put(colour, Puffcap.id("textures/entity/puffcap/" + colour.getName() + ".png"));
		}
	}

	public PuffcapRenderer(EntityRendererProvider.Context context) {
		super(context, new PuffcapModel(context.bakeLayer(PuffcapModel.LAYER)), 0.35F);   // 0.35 = shadow radius
	}

	@Override
	public PuffcapRenderState createRenderState() {
		return new PuffcapRenderState();
	}

	@Override
	public void extractRenderState(PuffcapEntity entity, PuffcapRenderState state, float partialTick) {
		super.extractRenderState(entity, state, partialTick);
		state.colour = entity.getColour();
		// Smooth between game ticks (20 per second) so the squash doesn't stutter at high frame rates.
		state.squash = Mth.clamp((entity.squashTicks - partialTick) / PuffcapEntity.SQUASH_TICKS, 0.0F, 1.0F);
	}

	@Override
	public Identifier getTextureLocation(PuffcapRenderState state) {
		return TEXTURES.get(state.colour);
	}
}
