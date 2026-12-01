package dev.depthsofdanger.client;

import dev.depthsofdanger.registry.DDEffects;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.environment.FogEnvironment;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.material.FogType;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;

/** Sandblind: a thick tan fog that closes in to about a dozen blocks. */
public class SandstormFogEnvironment extends FogEnvironment {
	private static final Vector3fc COLOR = ARGB.vector3fFromRGB24(0xC9A46A);
	public static final float VISIBILITY = 12.0F;

	@Override
	public Vector3fc getBaseColor(ClientLevel level, Camera camera, int renderDistance, float partialTicks) {
		return COLOR;
	}

	@Override
	public void setupFog(FogData fog, Camera camera, ClientLevel level, float renderDistance, DeltaTracker deltaTracker) {
		if (camera.entity() instanceof LivingEntity living) {
			MobEffectInstance effect = living.getEffect(DDEffects.SANDBLIND);
			float fade = effect == null ? 0.0F : Math.min(1.0F, effect.getDuration() / 20.0F);
			float distance = Mth.lerp(fade, renderDistance, VISIBILITY);
			fog.environmentalStart = 0.0F;
			fog.environmentalEnd = distance;
			fog.skyEnd = distance;
			fog.cloudEnd = distance;
		}
	}

	@Override
	public boolean isApplicable(@Nullable FogType fogType, Entity entity) {
		return fogType == FogType.ATMOSPHERIC && entity instanceof LivingEntity living && living.hasEffect(DDEffects.SANDBLIND);
	}
}
