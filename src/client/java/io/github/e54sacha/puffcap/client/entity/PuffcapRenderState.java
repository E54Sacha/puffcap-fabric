package io.github.e54sacha.puffcap.client.entity;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.item.DyeColor;

/** What the renderer needs to draw one Puffcap this frame, copied from the entity (see PuffcapRenderer). */
public class PuffcapRenderState extends LivingEntityRenderState {
	public DyeColor colour = DyeColor.RED;
	/** 1 right after a hit, down to 0 when the squash is over. */
	public float squash;
}
