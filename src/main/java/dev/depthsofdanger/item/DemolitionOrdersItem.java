package dev.depthsofdanger.item;

import dev.depthsofdanger.gameplay.TamedCreepers;
import dev.depthsofdanger.registry.DDComponents;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;

/**
 * Demolition Orders: use on a block to mark a target, then use on a creeper you tamed with
 * gunpowder. It marches to the mark and blows up there.
 */
public class DemolitionOrdersItem extends Item {
	public DemolitionOrdersItem(Item.Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		Player player = context.getPlayer();
		BlockPos pos = context.getClickedPos();
		ItemStack stack = context.getItemInHand();
		if (!context.getLevel().isClientSide()) {
			stack.set(DDComponents.DEMOLITION_TARGET, GlobalPos.of(context.getLevel().dimension(), pos));
			context.getLevel().playSound(null, pos, SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 1.0F, 0.9F);
			if (player != null) {
				player.sendOverlayMessage(Component.translatable("item.depthsofdanger.demolition_orders.marked", pos.getX(), pos.getY(), pos.getZ())
					.withStyle(ChatFormatting.GREEN));
			}
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
		if (!(target instanceof Creeper creeper) || !TamedCreepers.isOwnedBy(creeper, player)) {
			return InteractionResult.PASS;
		}
		if (player.level().isClientSide()) {
			return InteractionResult.SUCCESS;
		}
		GlobalPos mark = stack.get(DDComponents.DEMOLITION_TARGET);
		if (mark == null) {
			player.sendOverlayMessage(Component.translatable("item.depthsofdanger.demolition_orders.no_target").withStyle(ChatFormatting.RED));
			return InteractionResult.FAIL;
		}
		if (!mark.dimension().equals(player.level().dimension())) {
			player.sendOverlayMessage(Component.translatable("item.depthsofdanger.demolition_orders.wrong_dimension").withStyle(ChatFormatting.RED));
			return InteractionResult.FAIL;
		}
		TamedCreepers.dispatch(creeper, mark.pos());
		int distance = (int) Math.sqrt(creeper.blockPosition().distSqr(mark.pos()));
		player.sendOverlayMessage(Component.translatable("item.depthsofdanger.demolition_orders.dispatched", distance).withStyle(ChatFormatting.GOLD));
		return InteractionResult.SUCCESS;
	}

	@Override
	public boolean isFoil(ItemStack stack) {
		return stack.has(DDComponents.DEMOLITION_TARGET);
	}

	@Override
	@SuppressWarnings("deprecation")
	public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> builder, TooltipFlag flag) {
		GlobalPos mark = stack.get(DDComponents.DEMOLITION_TARGET);
		if (mark == null) {
			builder.accept(Component.translatable("item.depthsofdanger.demolition_orders.tooltip.unmarked").withStyle(ChatFormatting.GRAY));
		} else {
			builder.accept(Component.translatable("item.depthsofdanger.demolition_orders.tooltip.target",
				mark.pos().getX(), mark.pos().getY(), mark.pos().getZ()).withStyle(ChatFormatting.GOLD));
		}
		builder.accept(Component.translatable("item.depthsofdanger.demolition_orders.tooltip.how").withStyle(ChatFormatting.DARK_GRAY));
	}
}
