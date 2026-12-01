package dev.depthsofdanger.gameplay;

import dev.depthsofdanger.registry.DDEffects;
import dev.depthsofdanger.registry.DDItems;
import java.util.Map;
import net.fabricmc.fabric.api.entity.event.v1.EntitySleepEvents;
import net.fabricmc.fabric.api.util.EventResult;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Everything you can drink, and what it does to thirst and heat.
 *
 * <ul>
 *   <li>Water Bottle: +6 thirst, cools you down from heatstroke.</li>
 *   <li>Milk: +6 thirst, and a glass before bed makes you <b>Calm</b> (5 min): you can fall
 *       asleep even with monsters nearby.</li>
 *   <li>Any other potion, honey, stews, juicy fruit (melon, apples, the new Green Apple, berries):
 *       smaller amounts.</li>
 *   <li>Sneak + use with an empty hand while looking at water to drink straight from it
 *       (+2, but 15% chance of Hunger from murky water). Look up into the rain to catch drops.</li>
 * </ul>
 */
public final class Drinks {
	public static final int CALM_TICKS = 20 * 60 * 5;
	public static final float MURKY_CHANCE = 0.15F;

	/** Thirst points and hydration given by each drinkable/juicy item. */
	public record Quench(int thirst, float hydration) {
	}

	private static final Map<Item, Quench> QUENCH = Map.ofEntries(
		Map.entry(Items.MILK_BUCKET, new Quench(6, 3.0F)),
		Map.entry(Items.HONEY_BOTTLE, new Quench(3, 1.0F)),
		Map.entry(Items.MUSHROOM_STEW, new Quench(4, 1.0F)),
		Map.entry(Items.BEETROOT_SOUP, new Quench(4, 1.0F)),
		Map.entry(Items.RABBIT_STEW, new Quench(4, 1.0F)),
		Map.entry(Items.SUSPICIOUS_STEW, new Quench(4, 1.0F)),
		Map.entry(Items.MELON_SLICE, new Quench(2, 1.0F)),
		Map.entry(Items.APPLE, new Quench(2, 0.5F)),
		Map.entry(Items.GOLDEN_APPLE, new Quench(2, 0.5F)),
		Map.entry(Items.SWEET_BERRIES, new Quench(1, 0.0F)),
		Map.entry(Items.GLOW_BERRIES, new Quench(1, 0.0F)),
		Map.entry(Items.OMINOUS_BOTTLE, new Quench(2, 0.0F)),
		Map.entry(DDItems.GREEN_APPLE, new Quench(3, 1.0F)));

	private Drinks() {}

	public static void init() {
		EntitySleepEvents.ALLOW_NEARBY_MONSTERS.register((player, pos, vanillaResult) ->
			player.hasEffect(DDEffects.CALM) ? EventResult.ALLOW : EventResult.PASS);
	}

	public static boolean isWater(ItemStack stack) {
		PotionContents contents = stack.get(DataComponents.POTION_CONTENTS);
		return stack.is(Items.POTION) && contents != null && contents.is(Potions.WATER);
	}

	public static @Nullable Quench quench(ItemStack stack) {
		if (isWater(stack)) {
			return new Quench(6, 2.0F);
		}
		if (stack.is(Items.POTION)) {
			return new Quench(4, 1.0F);
		}
		return QUENCH.get(stack.getItem());
	}

	/** Before an item is finished being used (eaten/drunk). */
	public static void beforeFinish(LivingEntity entity, ItemStack stack) {
		if (!(entity instanceof ServerPlayer player)) {
			return;
		}
		Quench quench = quench(stack);
		if (quench != null) {
			Thirst.drink(player, quench.thirst(), quench.hydration());
		}
		if (isWater(stack)) {
			Heat.coolDown(player);
		}
		if (stack.is(Items.HONEY_BOTTLE)) {
			player.removeEffect(DDEffects.ALLERGIES);
		}
	}

	/** After it was used: milk has just cleared every effect, so Calm goes on now. */
	public static void afterFinish(LivingEntity entity, ItemStack usedCopy) {
		if (entity instanceof ServerPlayer player && usedCopy.is(Items.MILK_BUCKET)) {
			player.addEffect(new MobEffectInstance(DDEffects.CALM, CALM_TICKS, 0, false, false, true));
		}
	}

	/** Sip straight from a water block the player is looking at. Returns whether they drank. */
	public static boolean drinkFromWorld(ServerPlayer player) {
		if (player.isSpectator() || !player.getMainHandItem().isEmpty() || Thirst.get(player).level() >= ThirstData.MAX) {
			return false;
		}
		Vec3 eye = player.getEyePosition();
		Vec3 end = eye.add(player.getViewVector(1.0F).scale(player.blockInteractionRange()));
		BlockHitResult hit = player.level().clip(new ClipContext(eye, end, ClipContext.Block.OUTLINE, ClipContext.Fluid.SOURCE_ONLY, player));
		if (hit.getType() != HitResult.Type.BLOCK) {
			return false;
		}
		FluidState fluid = player.level().getFluidState(hit.getBlockPos());
		if (!fluid.is(Fluids.WATER)) {
			return false;
		}
		Thirst.drink(player, 2, 0.5F);
		player.level().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.GENERIC_DRINK.value(), SoundSource.PLAYERS, 0.7F, 1.0F);
		Vec3 at = hit.getLocation();
		player.level().sendParticles(ParticleTypes.SPLASH, at.x, at.y + 0.1, at.z, 8, 0.2, 0.0, 0.2, 0.0);
		if (player.getRandom().nextFloat() < MURKY_CHANCE) {
			player.addEffect(new MobEffectInstance(MobEffects.HUNGER, 200, 0));
		}
		return true;
	}

	/** Catch raindrops: looking straight up while standing in the rain, one point every 3 s. */
	public static void catchRain(ServerPlayer player) {
		if (player.getXRot() < -60.0F && player.level().isRainingAt(player.blockPosition().above())
			&& Thirst.get(player).level() < ThirstData.MAX) {
			Thirst.drink(player, 1, 0.0F);
			player.level().sendParticles(ParticleTypes.FALLING_WATER, player.getX(), player.getEyeY() + 0.2, player.getZ(), 4, 0.2, 0.1, 0.2, 0.0);
		}
	}
}
