package dev.depthsofdanger.gameplay;

import net.minecraft.world.entity.LivingEntity;

/** Shove helper: knockback that also reaches players (their velocity is client-side, so it must be synced). */
public final class Knockback {
	private Knockback() {}

	public static void apply(LivingEntity target, double power, double xd, double zd) {
		target.knockback(power, xd, zd, target.damageSources().generic(), 0.0F);
		target.syncVelocity = true;
	}
}
