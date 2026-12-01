package dev.depthsofdanger.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

/** A status effect whose behavior is handled elsewhere (it is a marker the player can see). */
public class SimpleEffect extends MobEffect {
	public SimpleEffect(MobEffectCategory category, int color) {
		super(category, color);
	}
}
