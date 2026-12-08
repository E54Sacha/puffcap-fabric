package io.github.e54sacha.puffcap.entity;

import java.util.EnumMap;
import java.util.Map;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.loot.LootTable;

import io.github.e54sacha.puffcap.Puffcap;

/**
 * The Puffcap: a fox-sized walking mushroom that hops on its stem. Each one has one of the 16 dye colours, chosen when
 * it spawns and saved with the world. When hit, its cap squashes, it puffs spores of its colour and runs away.
 */
public class PuffcapEntity extends PathfinderMob {
	/** The colour, synced to every player's game so they draw the right texture. Stored as DyeColor.getId(). */
	private static final EntityDataAccessor<Integer> COLOUR = SynchedEntityData.defineId(PuffcapEntity.class, EntityDataSerializers.INT);

	/** Sent from the server to players' games when it's hit: start the squash animation. */
	private static final byte SQUASH_EVENT = 60;
	public static final int SQUASH_TICKS = 8;

	/** What a Puffcap of each colour drops: loot_table/entities/puffcap/<colour>.json, written by data generation. */
	public static final Map<DyeColor, ResourceKey<LootTable>> LOOT_TABLES = lootTables();

	/** Client side only: counts down from SQUASH_TICKS after a hit; the model squashes the cap while it's above 0. */
	public int squashTicks;

	public PuffcapEntity(EntityType<? extends PuffcapEntity> type, Level level) {
		super(type, level);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Mob.createMobAttributes()
				.add(Attributes.MAX_HEALTH, 8.0)
				.add(Attributes.MOVEMENT_SPEED, 0.25);
	}

	@Override
	protected void registerGoals() {
		// Lower number = higher priority. Panic takes over from wandering as soon as it's hurt.
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(1, new PanicGoal(this, 1.8));
		this.goalSelector.addGoal(2, new WaterAvoidingRandomStrollGoal(this, 1.0));
		this.goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 6.0F));
		this.goalSelector.addGoal(4, new RandomLookAroundGoal(this));
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(COLOUR, DyeColor.RED.getId());
	}

	public DyeColor getColour() {
		return DyeColor.byId(this.entityData.get(COLOUR));
	}

	public void setColour(DyeColor colour) {
		this.entityData.set(COLOUR, colour.getId());
	}

	/** A new Puffcap (natural spawn, spawn egg, command) gets a random colour; all 16 are equally likely. */
	@Override
	public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason reason,
			SpawnGroupData groupData) {
		DyeColor[] colours = DyeColor.values();
		setColour(colours[level.getRandom().nextInt(colours.length)]);
		return super.finalizeSpawn(level, difficulty, reason, groupData);
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
		super.addAdditionalSaveData(output);
		output.putInt("Colour", getColour().getId());
	}

	@Override
	protected void readAdditionalSaveData(ValueInput input) {
		super.readAdditionalSaveData(input);
		setColour(DyeColor.byId(input.getIntOr("Colour", DyeColor.RED.getId())));
	}

	/** Hit: puff a cloud of spores in its own colour and tell players' games to squash the cap. */
	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
		boolean hurt = super.hurtServer(level, source, amount);
		if (hurt) {
			level.sendParticles(new DustParticleOptions(getColour().getTextureDiffuseColor(), 1.4F),
					getX(), getY() + 0.6, getZ(), 24, 0.35, 0.25, 0.35, 0.02);
			level.broadcastEntityEvent(this, SQUASH_EVENT);
			playSound(SoundEvents.PUFFER_FISH_BLOW_OUT, 0.6F, 1.4F);
		}
		return hurt;
	}

	@Override
	public void handleEntityEvent(byte event) {
		if (event == SQUASH_EVENT) {
			this.squashTicks = SQUASH_TICKS;
		} else {
			super.handleEntityEvent(event);
		}
	}

	@Override
	public void tick() {
		super.tick();
		if (this.squashTicks > 0) {
			this.squashTicks--;
		}
	}

	/** Drops come from the table of its colour instead of one shared table. */
	@Override
	protected void dropFromLootTable(ServerLevel level, DamageSource source, boolean killedByPlayer) {
		dropFromLootTable(level, source, killedByPlayer, LOOT_TABLES.get(getColour()));
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.SLIME_HURT_SMALL;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.SLIME_DEATH_SMALL;
	}

	/** A soft squish on every hop instead of footsteps. */
	@Override
	protected void playStepSound(BlockPos pos, BlockState state) {
		playSound(SoundEvents.SLIME_JUMP_SMALL, 0.25F, 1.2F);
	}

	private static Map<DyeColor, ResourceKey<LootTable>> lootTables() {
		Map<DyeColor, ResourceKey<LootTable>> tables = new EnumMap<>(DyeColor.class);
		for (DyeColor colour : DyeColor.values()) {
			tables.put(colour, ResourceKey.create(Registries.LOOT_TABLE, Puffcap.id("entities/puffcap/" + colour.getName())));
		}
		return tables;
	}
}
