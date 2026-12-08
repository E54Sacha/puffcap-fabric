package io.github.e54sacha.puffcap.client.block;

import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.world.item.DyeColor;

/** What the renderer needs to draw one hanging lantern this frame: its colour and how far it leans. */
public class SporeLanternRenderState extends BlockEntityRenderState {
	public DyeColor colour = DyeColor.RED;
	/** Lean in radians: side to side (z) and front to back (x). */
	public float swayZ;
	public float swayX;
}
