package io.github.e54sacha.puffcap.client.block;

import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.rendertype.RenderTypes;

import io.github.e54sacha.puffcap.Puffcap;

/**
 * The hanging lantern, drawn by SporeLanternRenderer so it can sway. Same shape as the standing model's pod
 * (template_spore_lantern.json), in pixels, with y pointing down from the block above: the whole thing pivots
 * where the fibre touches the ceiling, like a pendulum.
 */
public class SporeLanternModel extends Model<SporeLanternRenderState> {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(Puffcap.id("spore_lantern"), "main");

	private final ModelPart pod;

	public SporeLanternModel(ModelPart root) {
		super(root, RenderTypes::entityCutout);
		this.pod = root.getChild("pod");
	}

	public static LayerDefinition createLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		// Texture 32×32, laid out by tools/textures.py (LANTERN_BOXES): each box's faces unfolded at its texOffs.
		root.addOrReplaceChild("pod", CubeListBuilder.create()
						.texOffs(8, 16).addBox(-0.5F, 0, -0.5F, 1, 3, 1)   // fibre, from the ceiling down
						.texOffs(0, 16).addBox(-1, 3, -1, 2, 2, 2)         // stem
						.texOffs(0, 0).addBox(-3, 5, -3, 6, 7, 6)          // the glowing pod
						.texOffs(16, 16).addBox(-1, 12, -1, 2, 1, 2),      // little tip underneath
				PartPose.ZERO);
		return LayerDefinition.create(mesh, 32, 32);
	}

	@Override
	public void setupAnim(SporeLanternRenderState state) {
		resetPose();
		pod.zRot = state.swayZ;
		pod.xRot = state.swayX;
	}
}
