package dev.depthsofdanger.gameplay;

import dev.depthsofdanger.registry.DDItems;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;

/**
 * Full turtle armor (the vanilla Turtle Shell helmet plus the new chestplate, leggings and boots).
 * Each piece swims faster; the full set adds <b>Shell Guard</b>: crouch to pull into your shell —
 * Resistance III while you hold still behind it, at the cost of moving very slowly.
 */
public final class TurtleShell {
	private static final Set<UUID> GUARDING = new HashSet<>();

	private TurtleShell() {}

	private static final int GUARD_TICKS = 400;

	private static void removeOurs(ServerPlayer player, net.minecraft.core.Holder<net.minecraft.world.effect.MobEffect> effect, int amplifier) {
		MobEffectInstance current = player.getEffect(effect);
		if (current != null && current.getAmplifier() == amplifier && current.getDuration() <= GUARD_TICKS) {
			player.removeEffect(effect);
		}
	}

	public static boolean hasFullSet(Player player) {
		return player.getItemBySlot(EquipmentSlot.HEAD).is(Items.TURTLE_HELMET)
			&& player.getItemBySlot(EquipmentSlot.CHEST).is(DDItems.TURTLE_SHELL_CHESTPLATE)
			&& player.getItemBySlot(EquipmentSlot.LEGS).is(DDItems.TURTLE_SHELL_LEGGINGS)
			&& player.getItemBySlot(EquipmentSlot.FEET).is(DDItems.TURTLE_SHELL_BOOTS);
	}

	public static void tick(ServerPlayer player) {
		boolean guarding = player.isShiftKeyDown() && !player.isSpectator() && hasFullSet(player);
		if (guarding) {
			// Long durations keep the HUD icons steady; they are taken off as soon as you stand up.
			player.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, GUARD_TICKS, 2, false, false, true));
			player.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, GUARD_TICKS, 3, false, false, true));
			if (GUARDING.add(player.getUUID())) {
				player.level().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ARMOR_EQUIP_TURTLE.value(), SoundSource.PLAYERS, 1.0F, 0.7F);
			}
		} else if (GUARDING.remove(player.getUUID())) {
			removeOurs(player, MobEffects.RESISTANCE, 2);
			removeOurs(player, MobEffects.SLOWNESS, 3);
		}
	}
}
