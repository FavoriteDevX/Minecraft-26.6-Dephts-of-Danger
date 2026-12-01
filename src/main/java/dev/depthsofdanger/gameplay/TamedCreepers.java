package dev.depthsofdanger.gameplay;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.depthsofdanger.mixin.MobAccessor;
import dev.depthsofdanger.registry.DDAttachments;
import java.util.EnumSet;
import java.util.Optional;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Tamed creepers. Creepers love gunpowder: feed one gunpowder and there is a 1 in
 * {@value #TAME_ODDS} chance it becomes yours (hearts). A tamed creeper never targets players,
 * never despawns and follows you around. Sneak + use it with an empty hand to make it stay or
 * follow again. Mark a spot with <b>Demolition Orders</b> and use the orders on your creeper:
 * it marches there — even far away, as long as the way is loaded — and blows up on arrival.
 */
public final class TamedCreepers {
	public static final int TAME_ODDS = 3;
	public static final double ARRIVAL_DISTANCE = 2.5;
	/** If the march makes no progress for this long, the creeper gives up and waits. */
	public static final int STUCK_TICKS = 400;

	/** Owner, whether it was told to stay, and where it was ordered to explode. */
	public record Tamed(UUID owner, boolean staying, Optional<BlockPos> target) {
		public static final Codec<Tamed> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			UUIDUtil.CODEC.fieldOf("owner").forGetter(Tamed::owner),
			Codec.BOOL.optionalFieldOf("staying", false).forGetter(Tamed::staying),
			BlockPos.CODEC.optionalFieldOf("target").forGetter(Tamed::target)
		).apply(instance, Tamed::new));
	}

	private TamedCreepers() {}

	public static void init() {
		UseEntityCallback.EVENT.register((player, level, hand, entity, hit) -> {
			if (!(entity instanceof Creeper creeper) || hand != InteractionHand.MAIN_HAND || Mirages.isMirage(creeper)) {
				return InteractionResult.PASS;
			}
			ItemStack stack = player.getItemInHand(hand);
			Tamed tamed = get(creeper);
			if (tamed == null && stack.is(Items.GUNPOWDER)) {
				if (!level.isClientSide()) {
					feed(creeper, player, stack);
				}
				return InteractionResult.SUCCESS;
			}
			if (tamed != null && tamed.owner().equals(player.getUUID()) && stack.isEmpty() && player.isSecondaryUseActive()) {
				if (!level.isClientSide()) {
					boolean staying = !tamed.staying();
					creeper.setAttached(DDAttachments.TAMED_CREEPER, new Tamed(tamed.owner(), staying, Optional.empty()));
					creeper.getNavigation().stop();
					player.sendOverlayMessage(Component.translatable(staying ? "message.depthsofdanger.creeper_stays" : "message.depthsofdanger.creeper_follows"));
				}
				return InteractionResult.SUCCESS;
			}
			return InteractionResult.PASS;
		});
		ServerEntityEvents.ENTITY_LOAD.register((entity, level) -> {
			if (entity instanceof Creeper creeper) {
				var goals = ((MobAccessor) creeper).depthsofdanger$goalSelector();
				goals.addGoal(1, new MarchGoal(creeper));
				goals.addGoal(4, new FollowOwnerGoal(creeper));
			}
		});
	}

	public static @Nullable Tamed get(Creeper creeper) {
		return creeper.getAttached(DDAttachments.TAMED_CREEPER);
	}

	public static boolean isTamed(Mob mob) {
		return mob instanceof Creeper creeper && get(creeper) != null;
	}

	public static boolean isOwnedBy(Creeper creeper, Player player) {
		Tamed tamed = get(creeper);
		return tamed != null && tamed.owner().equals(player.getUUID());
	}

	/** Tamed creepers never pick a player as a target (their owner included). */
	public static boolean refusesTarget(Mob mob, @Nullable LivingEntity target) {
		return target instanceof Player && isTamed(mob);
	}

	public static void feed(Creeper creeper, Player player, ItemStack gunpowder) {
		ServerLevel level = (ServerLevel) creeper.level();
		gunpowder.consume(1, player);
		boolean success = player.getAbilities().instabuild || level.getRandom().nextInt(TAME_ODDS) == 0;
		if (success) {
			tame(creeper, player);
		} else {
			level.sendParticles(ParticleTypes.SMOKE, creeper.getX(), creeper.getEyeY(), creeper.getZ(), 7, 0.3, 0.3, 0.3, 0.02);
			level.playSound(null, creeper.getX(), creeper.getY(), creeper.getZ(), SoundEvents.CREEPER_HURT, SoundSource.HOSTILE, 0.6F, 1.6F);
		}
	}

	public static void tame(Creeper creeper, Player owner) {
		creeper.setAttached(DDAttachments.TAMED_CREEPER, new Tamed(owner.getUUID(), false, Optional.empty()));
		creeper.setPersistenceRequired();
		creeper.setTarget(null);
		creeper.setSwellDir(-1);
		if (creeper.level() instanceof ServerLevel level) {
			level.sendParticles(ParticleTypes.HEART, creeper.getX(), creeper.getEyeY() + 0.3, creeper.getZ(), 7, 0.3, 0.3, 0.3, 0.02);
			level.playSound(null, creeper.getX(), creeper.getY(), creeper.getZ(), SoundEvents.PLAYER_LEVELUP, SoundSource.NEUTRAL, 0.5F, 1.8F);
		}
		owner.sendOverlayMessage(Component.translatable("message.depthsofdanger.creeper_tamed").withStyle(ChatFormatting.GREEN));
	}

	public static void dispatch(Creeper creeper, BlockPos target) {
		Tamed tamed = get(creeper);
		if (tamed != null) {
			creeper.setAttached(DDAttachments.TAMED_CREEPER, new Tamed(tamed.owner(), false, Optional.of(target)));
		}
	}

	private static @Nullable Player owner(Creeper creeper) {
		Tamed tamed = get(creeper);
		return tamed == null ? null : creeper.level().getPlayerByUUID(tamed.owner());
	}

	/** Walk to the marked spot (in legs of up to 24 blocks) and explode there. */
	public static class MarchGoal extends Goal {
		private final Creeper creeper;
		private int repath;
		private double bestDistance;
		private int stuck;

		public MarchGoal(Creeper creeper) {
			this.creeper = creeper;
			this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
		}

		private @Nullable BlockPos target() {
			Tamed tamed = get(this.creeper);
			return tamed == null ? null : tamed.target().orElse(null);
		}

		@Override
		public boolean canUse() {
			return this.target() != null && !this.creeper.isIgnited();
		}

		@Override
		public boolean canContinueToUse() {
			return this.canUse();
		}

		@Override
		public void start() {
			this.repath = 0;
			this.stuck = 0;
			this.bestDistance = Double.MAX_VALUE;
		}

		@Override
		public boolean requiresUpdateEveryTick() {
			return true;
		}

		@Override
		public void tick() {
			BlockPos target = this.target();
			if (target == null) {
				return;
			}
			Vec3 goal = Vec3.atBottomCenterOf(target);
			double dx = goal.x - this.creeper.getX();
			double dz = goal.z - this.creeper.getZ();
			double horizontal = Math.sqrt(dx * dx + dz * dz);
			if (horizontal <= ARRIVAL_DISTANCE && Math.abs(goal.y - this.creeper.getY()) < 4.0) {
				this.creeper.getNavigation().stop();
				Tamed tamed = get(this.creeper);
				if (tamed != null) {
					this.creeper.setAttached(DDAttachments.TAMED_CREEPER, new Tamed(tamed.owner(), true, Optional.empty()));
				}
				this.creeper.ignite();
				return;
			}
			if (horizontal < this.bestDistance - 1.0) {
				this.bestDistance = horizontal;
				this.stuck = 0;
			} else if (++this.stuck > STUCK_TICKS) {
				Tamed tamed = get(this.creeper);
				if (tamed != null) {
					this.creeper.setAttached(DDAttachments.TAMED_CREEPER, new Tamed(tamed.owner(), true, Optional.empty()));
				}
				return;
			}
			this.creeper.getLookControl().setLookAt(goal.x, goal.y + 1.0, goal.z);
			if (--this.repath <= 0) {
				this.repath = 20;
				if (horizontal <= 24.0) {
					this.creeper.getNavigation().moveTo(goal.x, goal.y, goal.z, 1.15);
				} else {
					double step = 24.0 / horizontal;
					int x = (int) Math.floor(this.creeper.getX() + dx * step);
					int z = (int) Math.floor(this.creeper.getZ() + dz * step);
					if (this.creeper.level().hasChunkAt(new BlockPos(x, 0, z))) {
						int y = this.creeper.level().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
						this.creeper.getNavigation().moveTo(x + 0.5, y, z + 0.5, 1.15);
					}
				}
			}
		}
	}

	/** Stay close to the owner like a pet. */
	public static class FollowOwnerGoal extends Goal {
		private final Creeper creeper;
		private int repath;

		public FollowOwnerGoal(Creeper creeper) {
			this.creeper = creeper;
			this.setFlags(EnumSet.of(Goal.Flag.MOVE));
		}

		private boolean wants() {
			Tamed tamed = get(this.creeper);
			return tamed != null && !tamed.staying() && tamed.target().isEmpty();
		}

		@Override
		public boolean canUse() {
			Player owner = owner(this.creeper);
			if (!this.wants() || owner == null || owner.isSpectator()) {
				return false;
			}
			double distance = this.creeper.distanceToSqr(owner);
			return distance > 36.0 && distance < 48.0 * 48.0;
		}

		@Override
		public boolean canContinueToUse() {
			Player owner = owner(this.creeper);
			return this.wants() && owner != null && this.creeper.distanceToSqr(owner) > 9.0 && !this.creeper.getNavigation().isDone();
		}

		@Override
		public void start() {
			this.repath = 0;
		}

		@Override
		public void tick() {
			Player owner = owner(this.creeper);
			if (owner != null && --this.repath <= 0) {
				this.repath = 10;
				this.creeper.getNavigation().moveTo(owner, 1.1);
			}
		}

		@Override
		public void stop() {
			this.creeper.getNavigation().stop();
		}
	}
}
