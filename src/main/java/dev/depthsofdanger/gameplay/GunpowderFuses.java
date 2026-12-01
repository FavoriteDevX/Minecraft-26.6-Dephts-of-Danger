package dev.depthsofdanger.gameplay;

import dev.depthsofdanger.block.GunpowderTrailBlock;
import dev.depthsofdanger.registry.DDBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;

/** Pouring gunpowder: use gunpowder on the top of a block to lay a trail (see {@link GunpowderTrailBlock}). */
public final class GunpowderFuses {
	private GunpowderFuses() {}

	public static void init() {}

	public static InteractionResult pour(UseOnContext context) {
		Level level = context.getLevel();
		BlockPos clicked = context.getClickedPos();
		BlockPos pos = level.getBlockState(clicked).canBeReplaced() ? clicked : clicked.relative(context.getClickedFace());
		BlockState existing = level.getBlockState(pos);
		if (!existing.canBeReplaced() || !existing.getFluidState().isEmpty() || existing.is(DDBlocks.GUNPOWDER_TRAIL)) {
			return InteractionResult.PASS;
		}
		GunpowderTrailBlock trail = (GunpowderTrailBlock) DDBlocks.GUNPOWDER_TRAIL;
		BlockState state = trail.connected(level, pos, trail.defaultBlockState());
		if (!state.canSurvive(level, pos)) {
			return InteractionResult.PASS;
		}
		if (!level.isClientSide()) {
			level.setBlock(pos, state, Block.UPDATE_ALL);
			level.playSound(null, pos, SoundEvents.SAND_PLACE, SoundSource.BLOCKS, 0.8F, 1.3F);
			level.gameEvent(context.getPlayer(), GameEvent.BLOCK_PLACE, pos);
			Player player = context.getPlayer();
			ItemStack stack = context.getItemInHand();
			if (player == null || !player.getAbilities().instabuild) {
				stack.shrink(1);
			}
		}
		return InteractionResult.SUCCESS;
	}
}
