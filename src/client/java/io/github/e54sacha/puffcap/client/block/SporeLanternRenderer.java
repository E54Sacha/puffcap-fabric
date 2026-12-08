package io.github.e54sacha.puffcap.client.block;

import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import io.github.e54sacha.puffcap.Puffcap;
import io.github.e54sacha.puffcap.block.SporeLanternBlock;
import io.github.e54sacha.puffcap.block.SporeLanternBlockEntity;

/**
 * Draws hanging Spore Lanterns swinging gently in the wind: about ±4° side to side and less front to back, one
 * swing every ~4 seconds. Each lantern gets its own timing from its position, so a row of them never moves in step.
 */
public class SporeLanternRenderer implements BlockEntityRenderer<SporeLanternBlockEntity, SporeLanternRenderState> {
	private static final float PERIOD_TICKS = 80; // 4 seconds
	private static final float SIDE_SWAY = 4 * Mth.DEG_TO_RAD;
	private static final float FRONT_SWAY = 2.5F * Mth.DEG_TO_RAD;

	private final SporeLanternModel model;

	public SporeLanternRenderer(BlockEntityRendererProvider.Context context) {
		this.model = new SporeLanternModel(context.bakeLayer(SporeLanternModel.LAYER));
	}

	@Override
	public SporeLanternRenderState createRenderState() {
		return new SporeLanternRenderState();
	}

	@Override
	public void extractRenderState(SporeLanternBlockEntity lantern, SporeLanternRenderState state, float partialTick, Vec3 cameraPos,
			ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
		BlockEntityRenderer.super.extractRenderState(lantern, state, partialTick, cameraPos, breakProgress);
		if (lantern.getBlockState().getBlock() instanceof SporeLanternBlock block) {
			state.colour = block.colour();
		}

		// Same position → same numbers every frame; neighbouring positions → very different numbers.
		long seed = Mth.getSeed(lantern.getBlockPos());
		float phase = (seed & 0xFFFF) / 65536F * Mth.TWO_PI;
		float speed = 0.85F + ((seed >> 16) & 0xFF) / 255F * 0.3F; // 0.85 to 1.15: some lanterns swing a bit faster

		float time = lantern.getLevel() == null ? 0 : lantern.getLevel().getGameTime() + partialTick;
		float angle = time / PERIOD_TICKS * Mth.TWO_PI * speed;
		state.swayZ = Mth.sin(angle + phase) * SIDE_SWAY;
		state.swayX = Mth.sin(angle * 0.73F + phase * 1.7F) * FRONT_SWAY; // a different rhythm, so it drifts in a loop
	}

	@Override
	public void submit(SporeLanternRenderState state, PoseStack pose, SubmitNodeCollector queue, CameraRenderState camera) {
		pose.pushPose();
		// Start at the middle of the block's ceiling, then flip so the model's y points down, as entity models do.
		pose.translate(0.5, 1.0, 0.5);
		pose.scale(-1, -1, 1);
		model.setupAnim(state);
		Identifier texture = Puffcap.id("textures/entity/spore_lantern/" + state.colour.getName() + ".png");
		queue.submitModel(model, state, pose, model.renderType(texture), state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
		pose.popPose();
	}
}
