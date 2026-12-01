package dev.depthsofdanger.gameplay;

import dev.depthsofdanger.mixin.MobAccessor;
import dev.depthsofdanger.registry.DDAttachments;
import dev.depthsofdanger.registry.DDTags;
import java.util.EnumSet;
import java.util.UUID;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;

/**
 * Animals fight back: hit a cow, pig, sheep, chicken, rabbit or mooshroom and there is a
 * {@value #CHANCE_PERCENT}% chance it charges back at you instead of running. An enraged animal
 * chases you for up to 10 s and lands up to {@value #MAX_HITS} hits (cows hit hardest,
 * chickens peck), then calms down. Babies never fight back.
 */
public final class AnimalsFightBack {
	public static final int CHANCE_PERCENT = 40;
	public static final int RAGE_TICKS = 200;
	public static final int MAX_HITS = 2;

	/** Who the animal is angry at, until when, and how many hits it already landed. */
	public record Rage(UUID target, long until, int hits) {
	}

	private AnimalsFightBack() {}

	public static void init() {
		ServerLivingEntityEvents.AFTER_DAMAGE.register((entity, source, baseDamage, damageTaken, blocked) -> {
			if (entity instanceof Animal animal && fightsBack(animal) && animal.isAlive() && damageTaken > 0.0F
				&& source.getEntity() instanceof ServerPlayer player && !player.getAbilities().invulnerable && !player.isSpectator()
				&& animal.getRandom().nextInt(100) < CHANCE_PERCENT) {
				enrage(animal, player);
			}
		});
		ServerEntityEvents.ENTITY_LOAD.register((entity, level) -> {
			if (entity instanceof Animal animal && animal.is(DDTags.Entities.FIGHTS_BACK)) {
				((MobAccessor) animal).depthsofdanger$goalSelector().addGoal(0, new RetaliateGoal(animal));
			}
		});
	}

	public static boolean fightsBack(Animal animal) {
		return animal.is(DDTags.Entities.FIGHTS_BACK) && !animal.isBaby();
	}

	public static void enrage(Animal animal, Player player) {
		animal.setAttached(DDAttachments.ENRAGED, new Rage(player.getUUID(), animal.level().getGameTime() + RAGE_TICKS, 0));
		if (animal.level() instanceof ServerLevel level) {
			level.sendParticles(ParticleTypes.ANGRY_VILLAGER, animal.getX(), animal.getEyeY() + 0.4, animal.getZ(), 3, 0.3, 0.2, 0.3, 0.0);
			level.playSound(null, animal.getX(), animal.getY(), animal.getZ(), SoundEvents.GOAT_SCREAMING_PREPARE_RAM, SoundSource.NEUTRAL, 0.8F, 1.3F);
		}
	}

	public static boolean isEnraged(Animal animal) {
		Rage rage = animal.getAttached(DDAttachments.ENRAGED);
		return rage != null && rage.until() > animal.level().getGameTime();
	}

	public static float damageOf(Animal animal) {
		if (animal.getType() == EntityTypes.COW || animal.getType() == EntityTypes.MOOSHROOM) {
			return 3.0F;
		}
		if (animal.getType() == EntityTypes.CHICKEN || animal.getType() == EntityTypes.RABBIT) {
			return 1.0F;
		}
		return 2.0F;
	}

	/** Chase the player who hurt us and headbutt them. Outranks panicking (priority 0). */
	public static class RetaliateGoal extends Goal {
		private final Animal animal;
		private int attackCooldown;
		private int repath;

		public RetaliateGoal(Animal animal) {
			this.animal = animal;
			this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
		}

		private Player target() {
			Rage rage = this.animal.getAttached(DDAttachments.ENRAGED);
			if (rage == null || rage.until() <= this.animal.level().getGameTime()) {
				return null;
			}
			Player player = this.animal.level().getPlayerByUUID(rage.target());
			return player != null && player.isAlive() && !player.isSpectator() && !player.getAbilities().invulnerable && player.distanceToSqr(this.animal) < 24 * 24 ? player : null;
		}

		@Override
		public boolean canUse() {
			return this.target() != null;
		}

		@Override
		public boolean canContinueToUse() {
			return this.target() != null;
		}

		@Override
		public void start() {
			this.repath = 0;
		}

		@Override
		public void stop() {
			this.animal.getNavigation().stop();
		}

		@Override
		public boolean requiresUpdateEveryTick() {
			return true;
		}

		@Override
		public void tick() {
			Player player = this.target();
			if (player == null || !(this.animal.level() instanceof ServerLevel level)) {
				return;
			}
			this.animal.getLookControl().setLookAt(player, 30.0F, 30.0F);
			if (--this.repath <= 0) {
				this.repath = 8;
				this.animal.getNavigation().moveTo(player, 1.6);
			}
			if (this.attackCooldown > 0) {
				this.attackCooldown--;
				return;
			}
			double reach = this.animal.getBbWidth() * 0.5 + 1.4;
			if (this.animal.distanceToSqr(player) <= reach * reach) {
				this.attackCooldown = 20;
				if (player.hurtServer(level, level.damageSources().mobAttack(this.animal), damageOf(this.animal))) {
					Knockback.apply(player, 0.6, this.animal.getX() - player.getX(), this.animal.getZ() - player.getZ());
				}
				Rage rage = this.animal.getAttached(DDAttachments.ENRAGED);
				if (rage != null) {
					if (rage.hits() + 1 >= MAX_HITS) {
						this.animal.removeAttached(DDAttachments.ENRAGED);
					} else {
						this.animal.setAttached(DDAttachments.ENRAGED, new Rage(rage.target(), rage.until(), rage.hits() + 1));
					}
				}
			}
		}
	}
}
