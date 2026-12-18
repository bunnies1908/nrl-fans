package com.nrlfans;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.server.level.ServerLevel;

/**
 * A seated/standing supporter. No AI goals: all behaviour is the crowd-mood logic in tick().
 * Server decides the animation, syncs it to clients; the renderer reads TEAM + ANIM.
 */
public class FanEntity extends PathfinderMob {
	public static final EntityDataAccessor<Integer> TEAM = SynchedEntityData.defineId(FanEntity.class, EntityDataSerializers.INT);
	public static final EntityDataAccessor<Integer> ANIM = SynchedEntityData.defineId(FanEntity.class, EntityDataSerializers.INT);
	private final int phase;   // per-fan random offset so the crowd isn't robotic

	public FanEntity(EntityType<? extends FanEntity> type, Level level) {
		super(type, level);
		this.phase = this.random.nextInt(20);
		this.setPersistenceRequired();
	}

	public static AttributeSupplier.Builder createAttributes() {
		return PathfinderMob.createMobAttributes().add(Attributes.MAX_HEALTH, 20.0).add(Attributes.MOVEMENT_SPEED, 0.0);
	}

	@Override protected void defineSynchedData(SynchedEntityData.Builder b) {
		super.defineSynchedData(b);
		b.define(TEAM, 0);
		b.define(ANIM, 0);
	}

	public int teamIndex() { return this.entityData.get(TEAM); }
	public Team team() { return Teams.get(teamIndex()); }
	public int animation() { return this.entityData.get(ANIM); }

	public void setTeam(int i) {
		this.entityData.set(TEAM, i);
		// Hand-held flag: a plain banner in the club's closest vanilla dye colour.
		var banner = BuiltInRegistries.ITEM.getValue(Identifier.withDefaultNamespace(team().dye() + "_banner"));
		this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(banner));
	}

	@Override public void tick() {
		super.tick();
		if (this.level().isClientSide()) return;
		Mood mood = Mood.current;
		this.entityData.set(ANIM, mood.ordinal());
		int t = this.tickCount;
		switch (mood) {
			case CHEER -> { if (this.onGround() && (t + phase) % 24 == 0) hop(); }
			case WAVE -> {
				// Mexican wave travelling along X: each fan jumps when the wave front reaches its column.
				long front = (t / 2) % 160;
				long col = Math.floorMod((long) Math.floor(this.getX()) , 160L);
				if (this.onGround() && Math.abs(front - col) < 2) hop();
			}
			case SING -> {
				// Only ~1 in 10 fans emits audio per cycle, otherwise 25k fans would be a wall of noise.
				if (t % 160 == 0 && Math.floorMod(this.getId(), 10) == 0 && Chants.EVENTS.size() > teamIndex()) {
					this.level().playSound(null, this.blockPosition(), Chants.EVENTS.get(teamIndex()), SoundSource.NEUTRAL, 3.0f, 0.95f + this.random.nextFloat() * 0.1f);
				}
				if (this.onGround() && (t + phase) % 40 == 0) hop();
			}
			default -> {}
		}
	}

	private void hop() {
		this.setDeltaMovement(0, 0.42, 0);
		this.hurtMarked = true; // push velocity to clients
	}

	// Fans are decoration: can't be pushed, hurt, or despawn.
	@Override public boolean isPushable() { return false; }
	@Override public boolean isInvulnerableTo(ServerLevel level, DamageSource source) { return true; }
	@Override public boolean removeWhenFarAway(double d) { return false; }

	@Override protected void addAdditionalSaveData(ValueOutput out) {
		super.addAdditionalSaveData(out);
		out.putInt("Team", teamIndex());
	}
	@Override protected void readAdditionalSaveData(ValueInput in) {
		super.readAdditionalSaveData(in);
		setTeam(in.getIntOr("Team", 0));
	}
}
