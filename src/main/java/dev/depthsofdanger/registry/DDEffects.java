package dev.depthsofdanger.registry;

import dev.depthsofdanger.DepthsOfDanger;
import dev.depthsofdanger.effect.HeatstrokeEffect;
import dev.depthsofdanger.effect.SandblindEffect;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

public final class DDEffects {
	/** Level I "Overheating": burns hunger and thirst. Level II "Heatstroke": nausea, mirages and slow damage. */
	public static final Holder<MobEffect> HEATSTROKE = register("heatstroke", new HeatstrokeEffect());
	/** Caught in a sandstorm without Dust Goggles: thick sand fog and 15% slower movement. */
	public static final Holder<MobEffect> SANDBLIND = register("sandblind", new SandblindEffect());

	/** From a glass of milk before bed: lets you fall asleep with monsters nearby. */
	public static final Holder<MobEffect> CALM = register("calm", new dev.depthsofdanger.effect.SimpleEffect(MobEffectCategory.BENEFICIAL, 0xF3EBDD));

	/** Pollen allergy from a bee buzzing too close: you sneeze at random. Honey clears it. */
	public static final Holder<MobEffect> ALLERGIES = register("allergies", new dev.depthsofdanger.effect.AllergiesEffect());

	private DDEffects() {}

	private static Holder<MobEffect> register(String name, MobEffect effect) {
		return Registry.registerForHolder(BuiltInRegistries.MOB_EFFECT, DepthsOfDanger.id(name), effect);
	}

	public static void init() {}
}
