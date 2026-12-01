package dev.depthsofdanger.mixin;

import dev.depthsofdanger.gameplay.GunpowderFuses;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Gunpowder can be poured on the ground (after the clicked block had its say, like any item use). */
@Mixin(Item.class)
public abstract class ItemMixin {
	@Inject(method = "useOn", at = @At("HEAD"), cancellable = true)
	private void depthsofdanger$pourGunpowder(UseOnContext context, CallbackInfoReturnable<InteractionResult> cir) {
		if ((Object) this == Items.GUNPOWDER) {
			InteractionResult result = GunpowderFuses.pour(context);
			if (result != InteractionResult.PASS) {
				cir.setReturnValue(result);
			}
		}
	}
}
