package dev.depthsofdanger.mixin;

import dev.depthsofdanger.gameplay.PhantomBombers;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.level.ServerLevelAccessor;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Phantom bombers: some phantoms carry a creeper and drop it on you. */
@Mixin(Phantom.class)
public abstract class PhantomMixin {
	@Inject(method = "finalizeSpawn", at = @At("RETURN"))
	private void depthsofdanger$armBomber(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason spawnReason,
		@Nullable SpawnGroupData groupData, CallbackInfoReturnable<SpawnGroupData> cir) {
		PhantomBombers.onSpawn((Phantom) (Object) this, level.getLevel(), spawnReason);
	}

	@Inject(method = "tick", at = @At("TAIL"))
	private void depthsofdanger$dropCreeper(CallbackInfo ci) {
		Phantom self = (Phantom) (Object) this;
		if (!self.level().isClientSide()) {
			PhantomBombers.tick(self);
		}
	}
}
