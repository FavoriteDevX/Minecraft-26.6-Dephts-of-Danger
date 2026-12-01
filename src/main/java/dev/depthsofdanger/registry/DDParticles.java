package dev.depthsofdanger.registry;

import dev.depthsofdanger.DepthsOfDanger;
import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;

public final class DDParticles {
	/** Sand blown sideways by a desert sandstorm. */
	public static final SimpleParticleType SAND_GUST = Registry.register(
		BuiltInRegistries.PARTICLE_TYPE, DepthsOfDanger.id("sand_gust"), FabricParticleTypes.simple(true));

	private DDParticles() {}

	public static void init() {}
}
