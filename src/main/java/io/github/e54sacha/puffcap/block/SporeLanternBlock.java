package io.github.e54sacha.puffcap.block;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A small glowing spore pod. Vanilla's lantern already does the hard part (hang it under a block or stand it on one,
 * pop off when that block goes, waterlog), so this changes the outline to fit the pod, lets spores drift off it,
 * and gives hanging pods a block entity so the client can draw them swaying in the wind.
 */
public class SporeLanternBlock extends LanternBlock implements EntityBlock {
	// Sizes in sixteenths of a block, matching the models (template_spore_lantern.json, SporeLanternModel).
	private static final VoxelShape STANDING = Block.box(5, 0, 5, 11, 10, 11);
	private static final VoxelShape HANGING_SHAPE = Block.box(5, 3, 5, 11, 16, 11);

	private final DyeColor colour;

	public SporeLanternBlock(DyeColor colour, Properties properties) {
		super(properties);
		this.colour = colour;
	}

	public DyeColor colour() {
		return colour;
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return state.getValue(HANGING) ? HANGING_SHAPE : STANDING;
	}

	/** Only hanging pods sway, so only they need a block entity; a pod can't switch between the two once placed. */
	@Override
	public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return state.getValue(HANGING) ? new SporeLanternBlockEntity(pos, state) : null;
	}

	/** Client only, called now and then for blocks near the player: a spore drifts off the pod, carried by the wind. */
	@Override
	public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
		double y = pos.getY() + (state.getValue(HANGING) ? 0.45 : 0.35);
		double x = pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.3;
		double z = pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.3;
		// Speeds are tiny: the spore floats sideways and a little up, the same way for every lantern (one wind).
		level.addParticle(new DustParticleOptions(colour.getTextureDiffuseColor(), 0.6F), x, y, z, 0.02, 0.005, 0.01);
	}
}
