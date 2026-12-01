package dev.depthsofdanger.gameplay;

import dev.depthsofdanger.registry.DDEffects;
import dev.depthsofdanger.registry.DDItems;
import dev.depthsofdanger.registry.DDTags;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * Sandstorms: deserts and badlands never get rain — when the rest of the world gets a storm,
 * they get a sandstorm. Outdoors, sand whips past sideways, the horizon disappears into a
 * thick tan fog and you walk 15% slower ({@code Sandblind}). <b>Dust Goggles</b> keep your
 * eyes clear: no fog, no slowdown.
 */
public final class Sandstorms {
	private Sandstorms() {}

	/** Shared by server (effect) and client (particles): is there a sandstorm at this spot? */
	public static boolean isSandstormAt(Level level, BlockPos pos) {
		return level.dimension() == Level.OVERWORLD && level.isRaining() && level.canSeeSky(pos) && level.getBiome(pos).is(DDTags.Biomes.HAS_SANDSTORMS);
	}

	public static boolean wearsGoggles(Player player) {
		return player.getItemBySlot(EquipmentSlot.HEAD).is(DDItems.DUST_GOGGLES);
	}

	/** Every 10 ticks for every player. */
	public static void tick(ServerPlayer player) {
		if (player.isSpectator() || player.getAbilities().invulnerable) {
			return;
		}
		BlockPos head = BlockPos.containing(player.getX(), player.getEyeY(), player.getZ());
		apply(player, isSandstormAt(player.level(), head));
	}

	/** Effect length while in the storm (long, so the HUD icon stays steady) and the fade-out once you leave it. */
	public static final int IN_STORM_TICKS = 400;
	public static final int FADE_TICKS = 30;

	public static void apply(ServerPlayer player, boolean inStorm) {
		if (inStorm && !wearsGoggles(player)) {
			player.addEffect(new MobEffectInstance(DDEffects.SANDBLIND, IN_STORM_TICKS, 0, false, false, true));
			return;
		}
		// Out of the storm (or goggles on): let the fog lift over a second and a half.
		MobEffectInstance current = player.getEffect(DDEffects.SANDBLIND);
		if (current != null && current.getDuration() > FADE_TICKS) {
			player.removeEffect(DDEffects.SANDBLIND);
			player.addEffect(new MobEffectInstance(DDEffects.SANDBLIND, FADE_TICKS, 0, false, false, true));
		}
	}
}
