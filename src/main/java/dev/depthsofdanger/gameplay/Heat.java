package dev.depthsofdanger.gameplay;

import dev.depthsofdanger.registry.DDAttachments;
import dev.depthsofdanger.registry.DDDamageTypes;
import dev.depthsofdanger.registry.DDEffects;
import dev.depthsofdanger.registry.DDItems;
import dev.depthsofdanger.registry.DDTags;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * Heatstroke: standing under the midday sun of a desert or badlands without a Sun Hat builds
 * up heat (one point per second). Shade, water and nightfall cool you down.
 *
 * <ul>
 *   <li>{@value #OVERHEATING_AT} s: <b>Overheating</b> (Heatstroke I) — hunger and thirst drain faster.</li>
 *   <li>{@value #HEATSTROKE_AT} s: <b>Heatstroke</b> (Heatstroke II) — waves of nausea, slow damage and
 *       <b>mirages</b>: creatures that are not really there (see {@link Mirages}).</li>
 *   <li>A water bottle cools you down instantly.</li>
 * </ul>
 */
public final class Heat {
	public static final int OVERHEATING_AT = 120;
	public static final int HEATSTROKE_AT = 240;
	public static final int MAX_HEAT = 300;
	public static final int COOLING_IN_SHADE = 3;
	public static final int COOLING_IN_WATER = 15;

	private Heat() {}

	public static void init() {}

	public static int get(Player player) {
		return player.getAttachedOrCreate(DDAttachments.HEAT);
	}

	public static boolean wearsSunHat(Player player) {
		return player.getItemBySlot(EquipmentSlot.HEAD).is(DDItems.SUN_HAT);
	}

	/** Under the open sky of a scorching biome, in daylight, with no storm. */
	public static boolean isExposed(Player player) {
		Level level = player.level();
		if (level.dimension() != Level.OVERWORLD || !level.isBrightOutside() || level.isRaining() || player.isInWater()) {
			return false;
		}
		BlockPos head = BlockPos.containing(player.getX(), player.getEyeY(), player.getZ());
		return level.canSeeSky(head) && level.getBiome(head).is(DDTags.Biomes.SCORCHING);
	}

	/** Runs once per second for every player. */
	public static void tickSecond(ServerPlayer player) {
		if (player.getAbilities().invulnerable || player.isSpectator()) {
			return;
		}
		update(player, isExposed(player) && !wearsSunHat(player));
	}

	/** One second of heat simulation; {@code baking} = in the sun without protection. */
	public static void update(ServerPlayer player, boolean baking) {
		int before = get(player);
		int heat = baking ? Math.min(MAX_HEAT, before + 1) : Math.max(0, before - (player.isInWater() ? COOLING_IN_WATER : COOLING_IN_SHADE));
		player.setAttached(DDAttachments.HEAT, heat);

		if (heat >= HEATSTROKE_AT) {
			player.addEffect(new MobEffectInstance(DDEffects.HEATSTROKE, 400, 1, false, false, true));
			if (before < HEATSTROKE_AT) {
				player.sendOverlayMessage(Component.translatable("message.depthsofdanger.heatstroke").withStyle(ChatFormatting.RED));
			}
			ServerLevel level = player.level();
			int seconds = player.tickCount / 20;
			if (seconds % 20 == 0) {
				player.addEffect(new MobEffectInstance(MobEffects.NAUSEA, 140, 0, false, false, true));
			}
			if (seconds % 10 == 5) {
				player.hurtServer(level, level.damageSources().source(DDDamageTypes.HEATSTROKE), 1.0F);
			}
			if (level.getRandom().nextInt(15) == 0) {
				Mirages.spawnAround(player);
			}
		} else if (heat >= OVERHEATING_AT) {
			if (before >= HEATSTROKE_AT) {
				player.removeEffect(DDEffects.HEATSTROKE);
			}
			player.addEffect(new MobEffectInstance(DDEffects.HEATSTROKE, 400, 0, false, false, true));
			if (before < OVERHEATING_AT) {
				player.sendOverlayMessage(Component.translatable("message.depthsofdanger.overheating").withStyle(ChatFormatting.GOLD));
			}
		} else if (before >= OVERHEATING_AT) {
			player.removeEffect(DDEffects.HEATSTROKE);
		}
	}

	/** A cold drink: all heat gone. */
	public static void coolDown(ServerPlayer player) {
		boolean wasHot = get(player) >= OVERHEATING_AT;
		player.setAttached(DDAttachments.HEAT, 0);
		player.removeEffect(DDEffects.HEATSTROKE);
		if (wasHot) {
			player.sendOverlayMessage(Component.translatable("message.depthsofdanger.cooled").withStyle(ChatFormatting.AQUA));
		}
	}
}
