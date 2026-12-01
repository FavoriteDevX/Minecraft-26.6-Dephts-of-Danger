package dev.depthsofdanger.gameplay;

import dev.depthsofdanger.registry.DDEffects;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.bee.Bee;
import net.minecraft.world.phys.Vec3;

/**
 * Bee allergies: a bee carrying pollen that flies within {@value #RANGE} blocks of you can set off
 * an allergy ({@value #CHANCE_PERCENT}% per second). For 30 s you sneeze at random — a loud
 * "achoo", a cloud of spray and a jolt that knocks you back and stops your sprint.
 * A Honey Bottle clears it up.
 */
public final class Allergies {
	public static final double RANGE = 3.0;
	public static final int CHANCE_PERCENT = 30;
	public static final int DURATION = 600;
	/** One sneeze every ~{@value} ticks on average (≈ 4 s). */
	public static final int SNEEZE_ODDS = 80;

	private Allergies() {}

	/** Once per second for every player. */
	public static void tickSecond(ServerPlayer player) {
		if (player.isSpectator() || player.getAbilities().invulnerable || player.hasEffect(DDEffects.ALLERGIES)) {
			return;
		}
		boolean pollen = !player.level().getEntitiesOfClass(Bee.class, player.getBoundingBox().inflate(RANGE), Bee::hasNectar).isEmpty();
		if (pollen && player.getRandom().nextInt(100) < CHANCE_PERCENT) {
			trigger(player);
		}
	}

	public static void trigger(LivingEntity entity) {
		entity.addEffect(new MobEffectInstance(DDEffects.ALLERGIES, DURATION, 0, false, false, true));
	}

	public static void sneeze(ServerLevel level, LivingEntity entity) {
		Vec3 look = entity.getViewVector(1.0F);
		Vec3 nose = entity.getEyePosition().add(look.scale(0.4));
		level.sendParticles(ParticleTypes.SNEEZE, nose.x, nose.y, nose.z, 12, 0.1, 0.1, 0.1, 0.08);
		level.playSound(null, entity.getX(), entity.getY(), entity.getZ(), SoundEvents.PANDA_SNEEZE, SoundSource.PLAYERS, 1.0F, 1.25F + level.getRandom().nextFloat() * 0.2F);
		entity.setSprinting(false);
		entity.push(-look.x * 0.35, 0.1, -look.z * 0.35);
		entity.syncVelocity = true;
	}
}
