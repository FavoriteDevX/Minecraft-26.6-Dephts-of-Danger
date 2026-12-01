package dev.depthsofdanger.gameplay;

import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AnvilBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

/**
 * Anvil repair: sneak and use {@value #INGOTS} Iron Ingots on a chipped or damaged anvil to hammer
 * it back one stage (damaged → chipped → anvil).
 */
public final class AnvilRepair {
	public static final int INGOTS = 4;

	private AnvilRepair() {}

	public static void init() {
		UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
			ItemStack stack = player.getItemInHand(hand);
			if (!player.isSecondaryUseActive() || !stack.is(Items.IRON_INGOT) || repaired(level.getBlockState(hit.getBlockPos())) == null) {
				return InteractionResult.PASS;
			}
			if (stack.getCount() < INGOTS && !player.getAbilities().instabuild) {
				player.sendOverlayMessage(net.minecraft.network.chat.Component.translatable("message.depthsofdanger.anvil_needs_iron", INGOTS));
				return InteractionResult.FAIL;
			}
			if (!level.isClientSide()) {
				repair(level, hit.getBlockPos());
				if (!player.getAbilities().instabuild) {
					stack.shrink(INGOTS);
				}
			}
			return InteractionResult.SUCCESS;
		});
	}

	public static @Nullable BlockState repaired(BlockState state) {
		Block next = state.is(Blocks.DAMAGED_ANVIL) ? Blocks.CHIPPED_ANVIL : state.is(Blocks.CHIPPED_ANVIL) ? Blocks.ANVIL : null;
		return next == null ? null : next.defaultBlockState().setValue(AnvilBlock.FACING, state.getValue(AnvilBlock.FACING));
	}

	public static boolean repair(Level level, BlockPos pos) {
		BlockState next = repaired(level.getBlockState(pos));
		if (next == null) {
			return false;
		}
		level.setBlockAndUpdate(pos, next);
		level.playSound(null, pos, SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 0.8F, 1.2F);
		if (level instanceof ServerLevel serverLevel) {
			serverLevel.sendParticles(ParticleTypes.WAX_OFF, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, 10, 0.3, 0.2, 0.3, 0.05);
		}
		return true;
	}
}
