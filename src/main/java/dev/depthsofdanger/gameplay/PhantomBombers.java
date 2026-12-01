package dev.depthsofdanger.gameplay;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.entity.player.Player;

/**
 * Phantom bombers: one in four phantoms that come for a player who skipped sleep carries a
 * creeper. When it swoops over its target, it lets go — and the creeper lands already hissing.
 */
public final class PhantomBombers {
	public static final float CHANCE = 0.25F;
	public static final double DROP_RADIUS = 4.0;

	private PhantomBombers() {}

	/** Called when a phantom finishes spawning. */
	public static void onSpawn(Phantom phantom, ServerLevel level, EntitySpawnReason reason) {
		if (reason == EntitySpawnReason.NATURAL && level.getRandom().nextFloat() < CHANCE) {
			arm(phantom, level);
		}
	}

	/** Gives the phantom a creeper to carry (the creeper joins the world with the phantom). */
	public static Creeper arm(Phantom phantom, ServerLevel level) {
		Creeper creeper = EntityTypes.CREEPER.create(level, EntitySpawnReason.JOCKEY);
		if (creeper == null) {
			return null;
		}
		creeper.snapTo(phantom.getX(), phantom.getY(), phantom.getZ(), phantom.getYRot(), 0.0F);
		creeper.startRiding(phantom, true, false);
		return creeper;
	}

	/** Runs every tick for each phantom (server). */
	public static void tick(Phantom phantom) {
		if (!(phantom.getFirstPassenger() instanceof Creeper creeper) || !(phantom.level() instanceof ServerLevel level)) {
			return;
		}
		LivingEntity target = phantom.getTarget();
		if (target instanceof Player player && player.isAlive() && shouldDrop(phantom, player)) {
			drop(phantom, creeper, level);
		}
	}

	public static boolean shouldDrop(Phantom phantom, Player target) {
		double dx = phantom.getX() - target.getX();
		double dz = phantom.getZ() - target.getZ();
		double height = phantom.getY() - target.getY();
		return dx * dx + dz * dz <= DROP_RADIUS * DROP_RADIUS && height > 2.5 && height < 32.0;
	}

	public static void drop(Phantom phantom, Creeper creeper, ServerLevel level) {
		creeper.stopRiding();
		creeper.setDeltaMovement(phantom.getDeltaMovement().scale(0.5));
		creeper.ignite();
		level.playSound(null, phantom.getX(), phantom.getY(), phantom.getZ(), SoundEvents.PHANTOM_SWOOP, SoundSource.HOSTILE, 1.0F, 0.7F);
	}
}
