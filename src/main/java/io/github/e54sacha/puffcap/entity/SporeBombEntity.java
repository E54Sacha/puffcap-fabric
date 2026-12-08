package io.github.e54sacha.puffcap.entity;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import io.github.e54sacha.puffcap.item.SporeBombItem;
import io.github.e54sacha.puffcap.registry.ModEntities;
import io.github.e54sacha.puffcap.registry.ModItems;

/**
 * A thrown Spore Bomb. When it hits anything it bursts: every mob within RADIUS blocks glows for 30 seconds
 * (outlined through walls) and gets a small push away from the burst. No damage, no broken blocks.
 */
public class SporeBombEntity extends ThrowableItemProjectile {
	public static final double RADIUS = 4.0;
	public static final int GLOW_TICKS = 30 * 20;
	private static final double PUSH = 0.5;

	public SporeBombEntity(EntityType<? extends SporeBombEntity> type, Level level) {
		super(type, level);
	}

	/** Thrown by a player (or any mob): starts at its eyes. */
	public SporeBombEntity(Level level, LivingEntity owner, ItemStack stack) {
		super(ModEntities.SPORE_BOMB, owner, level, stack);
	}

	/** Fired by a dispenser, or placed by a test. */
	public SporeBombEntity(Level level, double x, double y, double z, ItemStack stack) {
		super(ModEntities.SPORE_BOMB, x, y, z, level, stack);
	}

	@Override
	protected Item getDefaultItem() {
		return ModItems.SPORE_BOMBS.get(DyeColor.RED);
	}

	/** The cloud's colour comes from the item that was thrown. */
	public DyeColor colour() {
		return getItem().getItem() instanceof SporeBombItem bomb ? bomb.colour() : DyeColor.RED;
	}

	@Override
	protected void onHit(HitResult hit) {
		super.onHit(hit);
		if (level() instanceof ServerLevel level) {
			burst(level);
			discard();
		}
	}

	private void burst(ServerLevel level) {
		Vec3 centre = position();
		Entity owner = getOwner();

		for (LivingEntity mob : level.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(RADIUS),
				mob -> mob != owner && mob.isAlive() && mob.distanceToSqr(centre) <= RADIUS * RADIUS)) {
			mob.addEffect(new MobEffectInstance(MobEffects.GLOWING, GLOW_TICKS), this);

			// Push straight away from the burst, a little upwards, weaker the further away.
			Vec3 away = mob.position().subtract(centre).multiply(1, 0, 1);
			double strength = PUSH * (1.0 - Math.sqrt(mob.distanceToSqr(centre)) / RADIUS);
			Vec3 push = away.lengthSqr() < 1.0E-4 ? Vec3.ZERO : away.normalize().scale(strength);
			mob.push(push.x, 0.2 + strength * 0.4, push.z);
		}

		int rgb = colour().getTextureDiffuseColor();
		level.sendParticles(new DustParticleOptions(rgb, 2.0F), centre.x, centre.y + 0.5, centre.z, 80, 1.6, 0.8, 1.6, 0.0);
		level.sendParticles(ParticleTypes.POOF, centre.x, centre.y + 0.3, centre.z, 12, 0.4, 0.3, 0.4, 0.05);
		level.playSound(null, centre.x, centre.y, centre.z, SoundEvents.PUFFER_FISH_BLOW_UP, SoundSource.NEUTRAL, 1.0F, 1.2F);
	}
}
