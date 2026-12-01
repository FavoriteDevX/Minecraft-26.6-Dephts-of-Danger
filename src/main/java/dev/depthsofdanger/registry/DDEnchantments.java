package dev.depthsofdanger.registry;

import dev.depthsofdanger.DepthsOfDanger;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;

/** Enchantments are data ({@code data/depthsofdanger/enchantment}); their behavior lives in code. */
public final class DDEnchantments {
	/** Shields: blocking right after raising the shield staggers melee attackers and sends projectiles back. */
	public static final ResourceKey<Enchantment> PARRY = key("parry");
	/** Bundles: the bundle and everything in it stays with you when you die. */
	public static final ResourceKey<Enchantment> SOULBOUND = key("soulbound");

	private DDEnchantments() {}

	private static ResourceKey<Enchantment> key(String name) {
		return ResourceKey.create(Registries.ENCHANTMENT, DepthsOfDanger.id(name));
	}

	public static int level(Level level, ResourceKey<Enchantment> key, ItemStack stack) {
		if (stack.isEmpty()) {
			return 0;
		}
		Holder<Enchantment> holder = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).get(key).orElse(null);
		return holder == null ? 0 : EnchantmentHelper.getItemEnchantmentLevel(holder, stack);
	}

	public static int level(LivingEntity entity, ResourceKey<Enchantment> key, ItemStack stack) {
		return level(entity.level(), key, stack);
	}
}
