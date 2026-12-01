package dev.depthsofdanger.effect;

import dev.depthsofdanger.gameplay.Thirst;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/** Sun exposure: makes you hungry and thirsty much faster. The nastier parts live in {@code Heat}. */
public class HeatstrokeEffect extends MobEffect {
	public HeatstrokeEffect() {
		super(MobEffectCategory.HARMFUL, 0xE8641E);
	}

	@Override
	public boolean shouldApplyEffectTickThisTick(int tickCount, int amplification) {
		return true;
	}

	@Override
	public boolean applyEffectTick(ServerLevel level, LivingEntity mob, int amplification) {
		if (mob instanceof Player player) {
			player.causeFoodExhaustion(0.0025F * (amplification + 1));
			Thirst.addExhaustion(player, 0.01F * (amplification + 1));
		}
		return true;
	}
}
