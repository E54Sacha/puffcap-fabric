package io.github.e54sacha.puffcap.item;

import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileItem;
import net.minecraft.world.level.Level;

import io.github.e54sacha.puffcap.entity.SporeBombEntity;

/** A puffball packed with spores, thrown like a snowball. ProjectileItem also lets dispensers fire it. */
public class SporeBombItem extends Item implements ProjectileItem {
	private final DyeColor colour;

	public SporeBombItem(DyeColor colour, Properties properties) {
		super(properties);
		this.colour = colour;
	}

	/** The colour of the spore cloud. */
	public DyeColor colour() {
		return colour;
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.SNOWBALL_THROW, SoundSource.NEUTRAL,
				0.5F, 0.4F / (level.getRandom().nextFloat() * 0.4F + 0.8F));
		// The bomb only exists on the server; the client sees it through the entity sync.
		if (level instanceof ServerLevel serverLevel) {
			Projectile.spawnProjectileFromRotation(SporeBombEntity::new, serverLevel, stack, player, 0.0F, 1.2F, 1.0F);
		}
		player.awardStat(Stats.ITEM_USED.get(this));
		stack.consume(1, player);
		return InteractionResult.SUCCESS;
	}

	@Override
	public Projectile asProjectile(Level level, Position position, ItemStack stack, Direction direction) {
		return new SporeBombEntity(level, position.x(), position.y(), position.z(), stack);
	}
}
