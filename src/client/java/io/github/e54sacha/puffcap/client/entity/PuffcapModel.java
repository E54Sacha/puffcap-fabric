package io.github.e54sacha.puffcap.client.entity;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

import io.github.e54sacha.puffcap.Puffcap;

/**
 * The Puffcap's 3D model: a stem with a sleepy face, under a two-layer puffball cap. Same shapes as
 * models/puffcap.bbmodel (open it in Blockbench). Units are pixels: 16 = one block; y grows downwards, 24 = the ground.
 */
public class PuffcapModel extends EntityModel<PuffcapRenderState> {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(Puffcap.id("puffcap"), "main");

	private final ModelPart body;
	private final ModelPart cap;

	public PuffcapModel(ModelPart root) {
		super(root);
		this.body = root.getChild("body");
		this.cap = this.body.getChild("cap");
	}

	/** The shapes and where each one takes its pixels on the 64×32 texture (texOffs = top-left corner of its unfolded box). */
	public static LayerDefinition createLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();

		// Everything hangs from "body", pivoting on the ground, so one offset makes the whole Puffcap hop.
		PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.offset(0, 24, 0));

		// Stem: 6×6×6, the face is painted on its front.
		body.addOrReplaceChild("stem", CubeListBuilder.create().texOffs(32, 16).addBox(-3, -6, -3, 6, 6, 6), PartPose.ZERO);

		// Cap: pivots on top of the stem, so squashing it keeps its bottom on the stem.
		body.addOrReplaceChild("cap", CubeListBuilder.create()
				.texOffs(0, 0).addBox(-6, -4, -6, 12, 4, 12)    // wide lower part
				.texOffs(0, 16).addBox(-4, -6, -4, 8, 2, 8),    // rounded top
				PartPose.offset(0, -6, 0));

		return LayerDefinition.create(mesh, 64, 32);
	}

	@Override
	public void setupAnim(PuffcapRenderState state) {
		super.setupAnim(state);   // resets every part to its rest pose

		// Hopping: while it walks, the body bounces up to 3 pixels, once per step, and leans with each hop.
		float speed = Math.min(state.walkAnimationSpeed * 2.5F, 1.0F);
		float phase = state.walkAnimationPos * 0.6F;
		this.body.y -= Math.abs(Mth.sin(phase)) * 3.0F * speed;
		this.body.xRot = Mth.sin(phase * 2.0F) * 0.08F * speed;

		// Breathing when idle: the cap swells very slightly.
		float breath = 1.0F + Mth.sin(state.ageInTicks * 0.08F) * 0.025F;

		// Squash after a hit: the cap flattens and widens, then springs back.
		float squash = state.squash;
		this.cap.yScale = breath * (1.0F - 0.45F * squash);
		this.cap.xScale = this.cap.zScale = breath * (1.0F + 0.25F * squash);
	}
}
