package dev.depthsofdanger.mixin;

import dev.depthsofdanger.gameplay.SpikeTraps;
import dev.depthsofdanger.registry.DDTags;
import net.minecraft.core.dispenser.DispenseItemBehavior;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DispenserBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Spears in a dispenser (not a dropper) stab instead of being thrown out. */
@Mixin(DispenserBlock.class)
public abstract class DispenserBlockMixin {
	@Inject(method = "getDispenseMethod", at = @At("HEAD"), cancellable = true)
	private void depthsofdanger$spikeTrap(Level level, ItemStack itemStack, CallbackInfoReturnable<DispenseItemBehavior> cir) {
		if (itemStack.is(DDTags.Items.SPIKE_TRAP_WEAPONS) && itemStack.isItemEnabled(level.enabledFeatures())) {
			cir.setReturnValue(SpikeTraps.BEHAVIOR);
		}
	}
}
