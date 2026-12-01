package dev.depthsofdanger.mixin;

import dev.depthsofdanger.gameplay.Hazards;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.StonecutterBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;

/** Stepping on a stonecutter's spinning blade hurts (unless you sneak). */
@Mixin(StonecutterBlock.class)
public abstract class StonecutterBlockMixin extends Block {
	public StonecutterBlockMixin(Block.Properties properties) {
		super(properties);
	}

	@Override
	public void stepOn(Level level, BlockPos pos, BlockState onState, Entity entity) {
		Hazards.stonecutterStep(level, entity);
		super.stepOn(level, pos, onState, entity);
	}
}
