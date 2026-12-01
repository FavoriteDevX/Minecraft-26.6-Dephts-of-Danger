package dev.depthsofdanger.effect;

import dev.depthsofdanger.gameplay.Allergies;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

/** Pollen allergy: random sneezes (see {@link Allergies}). */
public class AllergiesEffect extends MobEffect {
	public AllergiesEffect() {
		super(MobEffectCategory.HARMFUL, 0xF2D64B);
	}

	@Override
	public boolean shouldApplyEffectTickThisTick(int tickCount, int amplification) {
		return true;
	}

	@Override
	public boolean applyEffectTick(ServerLevel level, LivingEntity mob, int amplification) {
		if (level.getRandom().nextInt(Allergies.SNEEZE_ODDS) == 0) {
			Allergies.sneeze(level, mob);
		}
		return true;
	}
}
