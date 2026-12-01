package dev.depthsofdanger.gameplay;

import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.entity.player.Player;

/**
 * Chicken parachute: hold the leads of {@value #CHICKENS_NEEDED} or more chickens and jump. Their
 * flapping slows your fall (Slow Falling while you are in the air with them in tow).
 */
public final class ChickenParachute {
	public static final int CHICKENS_NEEDED = 4;

	private ChickenParachute() {}

	public static List<Chicken> leashedChickens(Player player) {
		return player.level().getEntitiesOfClass(Chicken.class, player.getBoundingBox().inflate(12.0), chicken -> chicken.getLeashHolder() == player);
	}

	/** Every 4 ticks for every player. */
	public static void tick(ServerPlayer player) {
		if (player.onGround() || player.isInWater() || player.isFallFlying() || player.getAbilities().flying || player.isPassenger()) {
			return;
		}
		if (leashedChickens(player).size() >= CHICKENS_NEEDED) {
			player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 40, 0, false, false, true));
		}
	}
}
