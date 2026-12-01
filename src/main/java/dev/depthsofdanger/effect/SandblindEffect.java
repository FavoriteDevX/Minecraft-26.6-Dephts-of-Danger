package dev.depthsofdanger.effect;

import dev.depthsofdanger.DepthsOfDanger;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

/** The sand in your eyes. The fog itself is drawn by the client ({@code SandstormFogEnvironment}). */
public class SandblindEffect extends MobEffect {
	public SandblindEffect() {
		super(MobEffectCategory.HARMFUL, 0xD9B77A);
		this.addAttributeModifier(Attributes.MOVEMENT_SPEED, DepthsOfDanger.id("effect.sandblind"), -0.15,
			AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
	}
}
