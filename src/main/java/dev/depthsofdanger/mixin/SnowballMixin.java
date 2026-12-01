package dev.depthsofdanger.mixin;

import dev.depthsofdanger.gameplay.SlimeBalls;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.throwableitemprojectile.Snowball;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.EntityHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** A thrown slime ball travels as a snowball carrying a slime ball item: it gums up what it hits. */
@Mixin(Snowball.class)
public abstract class SnowballMixin {
	@Inject(method = "onHitEntity", at = @At("TAIL"))
	private void depthsofdanger$slimeHit(EntityHitResult hitResult, CallbackInfo ci) {
		Snowball self = (Snowball) (Object) this;
		if (!self.level().isClientSide() && self.getItem().is(Items.SLIME_BALL) && hitResult.getEntity() instanceof LivingEntity victim) {
			SlimeBalls.onHit(victim);
		}
	}
}
