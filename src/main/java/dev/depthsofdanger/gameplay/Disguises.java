package dev.depthsofdanger.gameplay;

import dev.depthsofdanger.registry.DDTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jspecify.annotations.Nullable;

/**
 * Mob head disguises: wear a zombie head and zombies, husks, drowned and zombie villagers take
 * you for one of their own. Skeleton skull fools skeletons, strays and bogged; creeper head fools
 * creepers; wither skeleton skull fools wither skeletons; piglin head works like gold armor for
 * piglins. Hit one of them and that mob sees through it.
 */
public final class Disguises {
	private Disguises() {}

	public static @Nullable TagKey<EntityType<?>> fooledBy(ItemStack head) {
		if (head.is(Items.ZOMBIE_HEAD)) {
			return DDTags.Entities.FOOLED_BY_ZOMBIE_HEAD;
		}
		if (head.is(Items.SKELETON_SKULL)) {
			return DDTags.Entities.FOOLED_BY_SKELETON_SKULL;
		}
		if (head.is(Items.CREEPER_HEAD)) {
			return DDTags.Entities.FOOLED_BY_CREEPER_HEAD;
		}
		if (head.is(Items.WITHER_SKELETON_SKULL)) {
			return DDTags.Entities.FOOLED_BY_WITHER_SKELETON_SKULL;
		}
		return null;
	}

	/** Whether {@code mob} mistakes {@code target} for one of its own. */
	public static boolean fools(Mob mob, @Nullable LivingEntity target) {
		if (!(target instanceof Player player)) {
			return false;
		}
		TagKey<EntityType<?>> tag = fooledBy(player.getItemBySlot(EquipmentSlot.HEAD));
		return tag != null && mob.is(tag) && mob.getLastHurtByMob() != player;
	}
}
