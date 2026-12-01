package dev.depthsofdanger.gameplay;

import dev.depthsofdanger.registry.DDEnchantments;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileDeflection;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BlocksAttacks;

/**
 * Parry (shield enchantment, I–II): block an attack within the first moments of raising your
 * shield ({@value #BASE_WINDOW} ticks, +{@value #WINDOW_PER_LEVEL} per level) and you parry it.
 * Melee attackers are thrown back and staggered (Slowness III and Weakness for 3 s);
 * arrows and other projectiles fly back where you are looking.
 */
public final class Parry {
	public static final int BASE_WINDOW = 4;
	public static final int WINDOW_PER_LEVEL = 3;

	private Parry() {}

	public static int window(int level) {
		return level <= 0 ? -1 : BASE_WINDOW + WINDOW_PER_LEVEL * level;
	}

	/** Ticks since the shield actually started blocking. */
	public static int ticksBlocking(Player player, ItemStack shield) {
		BlocksAttacks blocks = shield.get(DataComponents.BLOCKS_ATTACKS);
		int delay = blocks == null ? 0 : Math.round(blocks.blockDelaySeconds() * 20.0F);
		return player.getTicksUsingItem() - delay;
	}

	/** Called after a shield blocked {@code blocked} damage. Returns true if it was a parry. */
	public static boolean onBlocked(ServerLevel level, LivingEntity defender, DamageSource source, float blocked) {
		if (!(defender instanceof Player player) || blocked <= 0.0F) {
			return false;
		}
		ItemStack shield = player.getItemBlockingWith();
		if (shield == null) {
			return false;
		}
		int enchantmentLevel = DDEnchantments.level(player, DDEnchantments.PARRY, shield);
		if (enchantmentLevel <= 0 || ticksBlocking(player, shield) > window(enchantmentLevel)) {
			return false;
		}
		Entity direct = source.getDirectEntity();
		if (direct instanceof Projectile projectile) {
			projectile.deflect(ProjectileDeflection.AIM_DEFLECT, player, EntityReference.of(player), false, 1.6);
		} else if (source.getEntity() instanceof LivingEntity attacker && direct == attacker) {
			stagger(player, attacker);
		} else {
			return false;
		}
		level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, 0.5F, 1.8F);
		level.sendParticles(ParticleTypes.CRIT, player.getX(), player.getEyeY() - 0.3, player.getZ(), 12, 0.4, 0.3, 0.4, 0.3);
		return true;
	}

	public static void stagger(Player player, LivingEntity attacker) {
		Knockback.apply(attacker, 1.4, player.getX() - attacker.getX(), player.getZ() - attacker.getZ());
		attacker.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 2), player);
		attacker.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 0), player);
	}
}
