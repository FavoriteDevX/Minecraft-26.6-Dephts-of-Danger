package dev.depthsofdanger.registry;

import dev.depthsofdanger.DepthsOfDanger;
import dev.depthsofdanger.item.GunItem;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;

public final class DDCreativeTab {
	public static final CreativeModeTab DEPTHS_OF_DANGER = Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, DepthsOfDanger.id("depths_of_danger"),
		FabricCreativeModeTab.builder()
			.title(Component.translatable("itemGroup.depthsofdanger"))
			.icon(() -> new ItemStack(DDItems.REVOLVER))
			.displayItems((parameters, output) -> {
				for (Item item : DDItems.CREATIVE_ORDER) {
					if (item instanceof GunItem gun) {
						ItemStack loaded = new ItemStack(item);
						loaded.set(DDComponents.LOADED_AMMO, gun.spec().capacity());
						output.accept(loaded);
					} else {
						output.accept(item);
					}
				}
				output.accept(Items.GUNPOWDER);
				var enchantments = parameters.holders().lookupOrThrow(Registries.ENCHANTMENT);
				for (ResourceKey<Enchantment> key : new ResourceKey[]{DDEnchantments.PARRY, DDEnchantments.SOULBOUND}) {
					enchantments.get(key).ifPresent(holder -> {
						for (int level = 1; level <= holder.value().getMaxLevel(); level++) {
							output.accept(book(holder, level));
						}
					});
				}
			})
			.build());

	private DDCreativeTab() {}

	public static ItemStack book(Holder<Enchantment> enchantment, int level) {
		return EnchantmentHelper.createBook(new EnchantmentInstance(enchantment, level));
	}

	public static void init() {}
}
