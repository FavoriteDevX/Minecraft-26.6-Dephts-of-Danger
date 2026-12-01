package dev.depthsofdanger.mixin;

import dev.depthsofdanger.registry.DDSounds;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Crying Obsidian sobs on every pickaxe hit. */
@Mixin(BlockBehaviour.class)
public abstract class BlockBehaviourMixin {
	@Inject(method = "getSoundType", at = @At("HEAD"), cancellable = true)
	private void depthsofdanger$cryingObsidian(BlockState state, CallbackInfoReturnable<SoundType> cir) {
		if ((Object) this == Blocks.CRYING_OBSIDIAN) {
			cir.setReturnValue(DDSounds.CRYING_OBSIDIAN);
		}
	}
}
