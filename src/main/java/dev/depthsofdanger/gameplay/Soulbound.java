package dev.depthsofdanger.gameplay;

import dev.depthsofdanger.registry.DDAttachments;
import dev.depthsofdanger.registry.DDEnchantments;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * Soulbound: a bundle with this enchantment is never dropped on death. It (and everything packed
 * inside it) is waiting in your inventory when you respawn — a keep-inventory you have to earn
 * and choose what to put in.
 */
public final class Soulbound {
	private Soulbound() {}

	public static void init() {
		ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> restore(newPlayer));
	}

	public static boolean isSoulbound(Player player, ItemStack stack) {
		return stack.is(ItemTags.BUNDLES) && DDEnchantments.level(player, DDEnchantments.SOULBOUND, stack) > 0;
	}

	/** Pulls soulbound bundles out of the inventory before the death drop. */
	public static int stash(Player player) {
		Inventory inventory = player.getInventory();
		List<ItemStack> kept = new ArrayList<>(player.getAttachedOrElse(DDAttachments.SOULBOUND_ITEMS, List.of()));
		int count = 0;
		for (int i = 0; i < inventory.getContainerSize(); i++) {
			ItemStack stack = inventory.getItem(i);
			if (!stack.isEmpty() && isSoulbound(player, stack)) {
				kept.add(stack.copy());
				inventory.setItem(i, ItemStack.EMPTY);
				count++;
			}
		}
		if (count > 0) {
			player.setAttached(DDAttachments.SOULBOUND_ITEMS, List.copyOf(kept));
		}
		return count;
	}

	public static void restore(ServerPlayer player) {
		List<ItemStack> kept = player.removeAttached(DDAttachments.SOULBOUND_ITEMS);
		if (kept == null || kept.isEmpty()) {
			return;
		}
		for (ItemStack stack : kept) {
			if (!player.getInventory().add(stack.copy())) {
				net.minecraft.world.level.block.Block.popResource(player.level(), player.blockPosition(), stack.copy());
			}
		}
		player.sendSystemMessage(Component.translatable("message.depthsofdanger.soulbound_returned", kept.size()).withStyle(ChatFormatting.LIGHT_PURPLE));
	}
}
