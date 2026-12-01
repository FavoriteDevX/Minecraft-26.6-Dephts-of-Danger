package dev.depthsofdanger.gameplay;

import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.throwableitemprojectile.Snowball;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Throwable slime balls: use a slime ball to throw it. Whatever it hits is gummed up with
 * Slowness II for {@value #SLOW_TICKS} ticks (3 s). Great for slowing a charging mob or a
 * fleeing player.
 */
public final class SlimeBalls {
	public static final int SLOW_TICKS = 60;

	private SlimeBalls() {}

	public static void init() {
		UseItemCallback.EVENT.register((player, level, hand) -> {
			ItemStack stack = player.getItemInHand(hand);
			if (!stack.is(Items.SLIME_BALL) || player.getCooldowns().isOnCooldown(stack)) {
				return InteractionResult.PASS;
			}
			level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.SLIME_SQUISH_SMALL, SoundSource.PLAYERS, 0.6F,
				0.6F + level.getRandom().nextFloat() * 0.3F);
			if (level instanceof ServerLevel serverLevel) {
				Projectile.spawnProjectileFromRotation(Snowball::new, serverLevel, stack.copyWithCount(1), player, 0.0F, 1.3F, 1.0F);
			}
			player.getCooldowns().addCooldown(stack, 8);
			stack.consume(1, player);
			return InteractionResult.SUCCESS;
		});
	}

	/** Called when a thrown slime ball hits a creature. */
	public static void onHit(LivingEntity victim) {
		victim.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, SLOW_TICKS, 1));
		victim.playSound(SoundEvents.SLIME_SQUISH_SMALL, 1.0F, 0.8F);
	}
}
