package dev.depthsofdanger.registry;

import dev.depthsofdanger.DepthsOfDanger;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageType;

/** Damage types are data ({@code data/depthsofdanger/damage_type}); these are the keys code uses. */
public final class DDDamageTypes {
	public static final ResourceKey<DamageType> STONECUTTER = key("stonecutter");
	public static final ResourceKey<DamageType> SPIKE_TRAP = key("spike_trap");
	public static final ResourceKey<DamageType> HEATSTROKE = key("heatstroke");
	public static final ResourceKey<DamageType> DEHYDRATION = key("dehydration");
	public static final ResourceKey<DamageType> BULLET = key("bullet");

	private DDDamageTypes() {}

	private static ResourceKey<DamageType> key(String name) {
		return ResourceKey.create(Registries.DAMAGE_TYPE, DepthsOfDanger.id(name));
	}
}
