package dev.depthsofdanger.mixin;

import dev.depthsofdanger.gameplay.Disguises;
import dev.depthsofdanger.gameplay.TamedCreepers;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Mob head disguises and tamed creepers: some targets are simply not valid. */
@Mixin(Mob.class)
public abstract class MobMixin {
	@Inject(method = "asValidTarget", at = @At("HEAD"), cancellable = true)
	private void depthsofdanger$disguisesAndPets(@Nullable LivingEntity target, CallbackInfoReturnable<LivingEntity> cir) {
		Mob self = (Mob) (Object) this;
		if (target != null && (Disguises.fools(self, target) || TamedCreepers.refusesTarget(self, target))) {
			cir.setReturnValue(null);
		}
	}
}
