package dev.depthsofdanger.item;

import dev.depthsofdanger.registry.DDComponents;
import dev.depthsofdanger.registry.DDDamageTypes;
import dev.depthsofdanger.registry.DDItems;
import dev.depthsofdanger.registry.DDTags;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * A craftable firearm. Shots are instant (hitscan): the bullet travels along your aim up to
 * the gun's range, hits the first creature or block and leaves a smoke trail. Aiming at the
 * head deals 50% more. Each gun holds a magazine of {@link DDItems#BULLET}s; using an empty
 * gun reloads it from your inventory. Bullets shatter glass and ice.
 */
public class GunItem extends Item {
	/** How many ticks a full-auto gun can be held (effectively forever). */
	private static final int HOLD_DURATION = 72000;
	public static final float HEADSHOT_MULTIPLIER = 1.5F;

	private final Spec spec;

	public GunItem(Spec spec, Item.Properties properties) {
		super(properties.component(DDComponents.LOADED_AMMO, 0));
		this.spec = spec;
	}

	public Spec spec() {
		return this.spec;
	}

	/** Everything that makes one gun different from another. */
	public record Spec(int capacity, float damage, int fireDelay, int reloadTicks, double range, float spread, float recoil,
		boolean automatic, SoundEvent sound, float volume, float pitch) {
	}

	// ------------------------------------------------------------------ using

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (this.spec.automatic) {
			if (ammo(stack) == 0) {
				return this.trigger(level, player, stack, hand) ? InteractionResult.CONSUME : InteractionResult.FAIL;
			}
			player.startUsingItem(hand);
			this.trigger(level, player, stack, hand);
			return InteractionResult.CONSUME;
		}
		return this.trigger(level, player, stack, hand) ? InteractionResult.SUCCESS : InteractionResult.FAIL;
	}

	@Override
	public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int ticksRemaining) {
		if (this.spec.automatic && entity instanceof Player player && (HOLD_DURATION - ticksRemaining) % this.spec.fireDelay == 0) {
			if (ammo(stack) == 0) {
				player.stopUsingItem();
				return;
			}
			this.trigger(level, player, stack, player.getUsedItemHand());
		}
	}

	@Override
	public int getUseDuration(ItemStack stack, LivingEntity user) {
		return this.spec.automatic ? HOLD_DURATION : 0;
	}

	@Override
	public ItemUseAnimation getUseAnimation(ItemStack stack) {
		return ItemUseAnimation.NONE;
	}

	/** Fires if loaded, reloads if empty. Returns whether anything happened. */
	public boolean trigger(Level level, Player player, ItemStack stack, InteractionHand hand) {
		if (player.getCooldowns().isOnCooldown(stack)) {
			return false;
		}
		if (ammo(stack) <= 0) {
			return this.reload(level, player, stack);
		}
		this.fire(level, player, stack, hand);
		return true;
	}

	public boolean reload(Level level, Player player, ItemStack stack) {
		int needed = this.spec.capacity - ammo(stack);
		if (needed <= 0) {
			return false;
		}
		int taken = player.getAbilities().instabuild ? needed : takeBullets(player, needed);
		if (taken == 0) {
			level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.DISPENSER_FAIL, SoundSource.PLAYERS, 0.6F, 1.6F);
			player.sendOverlayMessage(Component.translatable("item.depthsofdanger.gun.no_ammo").withStyle(ChatFormatting.RED));
			return false;
		}
		stack.set(DDComponents.LOADED_AMMO, ammo(stack) + taken);
		player.getCooldowns().addCooldown(stack, this.spec.reloadTicks);
		level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.CROSSBOW_LOADING_END.value(), SoundSource.PLAYERS, 1.0F, 1.3F);
		level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.IRON_TRAPDOOR_CLOSE, SoundSource.PLAYERS, 0.5F, 1.6F);
		player.sendOverlayMessage(Component.translatable("item.depthsofdanger.gun.reloading", ammo(stack), this.spec.capacity));
		return true;
	}

	private static int takeBullets(Player player, int wanted) {
		int taken = 0;
		var inventory = player.getInventory();
		for (int i = 0; i < inventory.getContainerSize() && taken < wanted; i++) {
			ItemStack slot = inventory.getItem(i);
			if (slot.is(DDItems.BULLET)) {
				int take = Math.min(wanted - taken, slot.getCount());
				slot.shrink(take);
				taken += take;
			}
		}
		return taken;
	}

	public void fire(Level level, Player player, ItemStack stack, InteractionHand hand) {
		stack.set(DDComponents.LOADED_AMMO, ammo(stack) - 1);
		if (!this.spec.automatic) {
			player.getCooldowns().addCooldown(stack, this.spec.fireDelay);
		}
		if (level.isClientSide()) {
			// Recoil: the client owns the camera.
			player.setXRot(player.getXRot() - this.spec.recoil);
			player.setYRot(player.getYRot() + (player.getRandom().nextFloat() - 0.5F) * this.spec.recoil * 0.4F);
			return;
		}
		ServerLevel serverLevel = (ServerLevel) level;
		level.playSound(null, player.getX(), player.getEyeY(), player.getZ(), this.spec.sound, SoundSource.PLAYERS, this.spec.volume,
			this.spec.pitch + (level.getRandom().nextFloat() - 0.5F) * 0.1F);
		shoot(serverLevel, player, this.spec);
		stack.hurtAndBreak(1, player, hand.asEquipmentSlot());
		if (ammo(stack) == 0) {
			player.sendOverlayMessage(Component.translatable("item.depthsofdanger.gun.empty").withStyle(ChatFormatting.GOLD));
		}
	}

	/** One hitscan bullet from the player's eyes. Returns what it hit. */
	public static HitResult shoot(ServerLevel level, Player shooter, Spec spec) {
		Vec3 eye = shooter.getEyePosition();
		Vec3 aim = shooter.getViewVector(1.0F);
		if (spec.spread > 0.0F && !shooter.isScoping()) {
			var random = shooter.getRandom();
			aim = aim.add(random.triangle(0.0, spec.spread), random.triangle(0.0, spec.spread), random.triangle(0.0, spec.spread)).normalize();
		}
		Vec3 end = eye.add(aim.scale(spec.range));
		BlockHitResult blockHit = level.clip(new ClipContext(eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, shooter));
		Vec3 stop = blockHit.getType() == HitResult.Type.MISS ? end : blockHit.getLocation();
		AABB area = shooter.getBoundingBox().expandTowards(stop.subtract(eye)).inflate(1.0);
		EntityHitResult entityHit = ProjectileUtil.getEntityHitResult(shooter, eye, stop, area,
			entity -> !entity.isSpectator() && entity.isPickable() && entity != shooter && !entity.isPassengerOfSameVehicle(shooter), eye.distanceToSqr(stop));

		HitResult result;
		if (entityHit != null) {
			result = entityHit;
			stop = entityHit.getLocation();
			Entity target = entityHit.getEntity();
			float damage = spec.damage;
			boolean headshot = target instanceof LivingEntity living && stop.y >= living.getEyeY() - 0.3;
			if (headshot) {
				damage *= HEADSHOT_MULTIPLIER;
				level.sendParticles(ParticleTypes.CRIT, stop.x, stop.y, stop.z, 8, 0.1, 0.1, 0.1, 0.3);
			}
			if (target instanceof LivingEntity living) {
				living.setInvulnerableTime(0); // rapid fire must not be swallowed by hurt immunity
			}
			target.hurtServer(level, level.damageSources().source(DDDamageTypes.BULLET, shooter), damage);
			if (target instanceof LivingEntity living) {
				dev.depthsofdanger.gameplay.Knockback.apply(living, 0.15 + damage * 0.01, -aim.x, -aim.z);
			}
		} else {
			result = blockHit;
			if (blockHit.getType() == HitResult.Type.BLOCK) {
				BlockPos pos = blockHit.getBlockPos();
				BlockState state = level.getBlockState(pos);
				level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, state), stop.x, stop.y, stop.z, 6, 0.05, 0.05, 0.05, 0.1);
				if (state.is(DDTags.Blocks.BULLET_BREAKABLE)) {
					level.destroyBlock(pos, false, shooter);
				}
			}
		}
		// Muzzle flash out at the barrel's end (right of and below the eyes), then a thin tracer.
		Vec3 right = aim.cross(new Vec3(0.0, 1.0, 0.0)).normalize();
		Vec3 muzzle = eye.add(aim.scale(1.6)).add(right.scale(0.45)).add(0.0, -0.35, 0.0);
		level.sendParticles(ParticleTypes.SMALL_FLAME, muzzle.x, muzzle.y, muzzle.z, 2, 0.01, 0.01, 0.01, 0.0);
		level.sendParticles(ParticleTypes.SMOKE, muzzle.x, muzzle.y, muzzle.z, 1, 0.01, 0.01, 0.01, 0.005);
		Vec3 path = stop.subtract(muzzle);
		double length = path.length();
		for (double d = 2.5; d < length; d += 2.0) {
			Vec3 p = muzzle.add(path.scale(d / length));
			level.sendParticles(ParticleTypes.SMOKE, p.x, p.y, p.z, 1, 0.0, 0.0, 0.0, 0.0);
		}
		return result;
	}

	public static int ammo(ItemStack stack) {
		return stack.getOrDefault(DDComponents.LOADED_AMMO, 0);
	}

	@Override
	@SuppressWarnings("deprecation")
	public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> builder, TooltipFlag flag) {
		builder.accept(Component.translatable("item.depthsofdanger.gun.ammo", ammo(stack), this.spec.capacity).withStyle(ChatFormatting.GRAY));
		builder.accept(Component.translatable("item.depthsofdanger.gun.damage", formatted(this.spec.damage)).withStyle(ChatFormatting.DARK_GREEN));
		builder.accept(Component.translatable(this.spec.automatic ? "item.depthsofdanger.gun.automatic" : "item.depthsofdanger.gun.fire_rate",
			formatted(20.0F / this.spec.fireDelay)).withStyle(ChatFormatting.DARK_GREEN));
		builder.accept(Component.translatable("item.depthsofdanger.gun.range", (int) this.spec.range).withStyle(ChatFormatting.DARK_GREEN));
		if (this == DDItems.SNIPER_RIFLE) {
			builder.accept(Component.translatable("item.depthsofdanger.sniper_rifle.scope").withStyle(ChatFormatting.BLUE));
		}
		builder.accept(Component.translatable("item.depthsofdanger.gun.reload_hint").withStyle(ChatFormatting.DARK_GRAY));
	}

	private static String formatted(float value) {
		return value == (int) value ? Integer.toString((int) value) : String.format(java.util.Locale.ROOT, "%.1f", value);
	}
}
