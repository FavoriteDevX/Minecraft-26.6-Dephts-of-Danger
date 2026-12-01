package dev.depthsofdanger.mixin;

import dev.depthsofdanger.gameplay.Soulbound;
import dev.depthsofdanger.gameplay.Thirst;
import dev.depthsofdanger.registry.DDItems;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.gamerules.GameRules;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public abstract class PlayerMixin {
	/** Soulbound bundles stay behind when everything else drops. */
	@Inject(method = "dropEquipment", at = @At("HEAD"))
	private void depthsofdanger$keepSoulbound(ServerLevel level, CallbackInfo ci) {
		if (!level.getGameRules().get(GameRules.KEEP_INVENTORY)) {
			Soulbound.stash((Player) (Object) this);
		}
	}

	/** Too thirsty to sprint (same threshold as hunger). Runs on the client too: the bar is synced. */
	@Inject(method = "hasEnoughFoodToDoExhaustiveManoeuvres", at = @At("RETURN"), cancellable = true)
	private void depthsofdanger$thirstStopsSprinting(CallbackInfoReturnable<Boolean> cir) {
		if (cir.getReturnValueZ() && !Thirst.canSprint((Player) (Object) this)) {
			cir.setReturnValue(false);
		}
	}

	/** Everything that makes you hungry also makes you thirsty. */
	@Inject(method = "causeFoodExhaustion", at = @At("HEAD"))
	private void depthsofdanger$thirstFromExertion(float amount, CallbackInfo ci) {
		Thirst.addExhaustion((Player) (Object) this, amount * Thirst.FROM_FOOD_EXHAUSTION);
	}

	/** Sneaking with a Sniper Rifle looks through its scope (zoom and scope overlay, like a spyglass). */
	@Inject(method = "isScoping", at = @At("RETURN"), cancellable = true)
	private void depthsofdanger$sniperScope(CallbackInfoReturnable<Boolean> cir) {
		Player self = (Player) (Object) this;
		if (!cir.getReturnValueZ() && self.isShiftKeyDown() && self.getMainHandItem().is(DDItems.SNIPER_RIFLE)) {
			cir.setReturnValue(true);
		}
	}
}
