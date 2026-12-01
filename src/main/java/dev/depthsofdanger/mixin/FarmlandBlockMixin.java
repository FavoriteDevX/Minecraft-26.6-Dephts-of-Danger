package dev.depthsofdanger.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import dev.depthsofdanger.gameplay.Hazards;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.FarmlandBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Feather Falling boots don't trample crops. */
@Mixin(FarmlandBlock.class)
public abstract class FarmlandBlockMixin {
	@WrapWithCondition(method = "fallOn", at = @At(value = "INVOKE",
		target = "Lnet/minecraft/world/level/block/FarmlandBlock;turnToBaseBlock(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;)V"))
	private boolean depthsofdanger$featherFalling(FarmlandBlock block, @Nullable Entity sourceEntity, BlockState state, Level level, BlockPos pos) {
		return sourceEntity == null || Hazards.tramples(sourceEntity);
	}
}
