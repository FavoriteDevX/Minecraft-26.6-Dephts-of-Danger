package dev.depthsofdanger.gameplay;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * Mirages: heatstroke makes you see creatures that are not there. They look and sound real and
 * walk toward you, but they deal no damage, drop nothing, and vanish in a puff of hot air when
 * you hit them or get close. A mirage creeper fizzles out instead of exploding.
 */
public final class Mirages {
	public static final String TAG = "depthsofdanger.mirage";
	public static final int LIFETIME = 600;
	private static final List<EntityType<? extends Mob>> TYPES = List.of(EntityTypes.HUSK, EntityTypes.ZOMBIE, EntityTypes.SKELETON, EntityTypes.CREEPER);
	private static final Set<Mob> ACTIVE = Collections.newSetFromMap(new WeakHashMap<>());

	private Mirages() {}

	public static void init() {
		ServerTickEvents.END_LEVEL_TICK.register(Mirages::tick);
		ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) -> {
			if (isMirage(entity)) {
				vanish((Mob) entity);
				return false;
			}
			Entity attacker = source.getEntity();
			if (attacker instanceof Mob mob && isMirage(mob)) {
				vanish(mob);
				return false;
			}
			return true;
		});
		// Mirages are never real: one left behind by a restart disappears when its chunk loads.
		ServerEntityEvents.ENTITY_LOAD.register((entity, level) -> {
			if (entity instanceof Mob mob && entity.entityTags().contains(TAG) && !ACTIVE.contains(mob)) {
				mob.discard();
			}
		});
	}

	public static boolean isMirage(Entity entity) {
		return entity instanceof Mob && entity.entityTags().contains(TAG);
	}

	public static Mob spawnAround(ServerPlayer player) {
		ServerLevel level = player.level();
		RandomSource random = level.getRandom();
		double angle = random.nextDouble() * Math.PI * 2.0;
		double distance = 9.0 + random.nextDouble() * 6.0;
		int x = (int) Math.floor(player.getX() + Math.cos(angle) * distance);
		int z = (int) Math.floor(player.getZ() + Math.sin(angle) * distance);
		int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
		return spawn(level, player, new BlockPos(x, y, z), TYPES.get(random.nextInt(TYPES.size())));
	}

	public static Mob spawn(ServerLevel level, Player victim, BlockPos pos, EntityType<? extends Mob> type) {
		Mob mob = type.create(level, EntitySpawnReason.EVENT);
		if (mob == null) {
			return null;
		}
		mob.snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, level.getRandom().nextFloat() * 360.0F, 0.0F);
		mob.addTag(TAG);
		mob.setTarget(victim);
		ACTIVE.add(mob);
		level.addFreshEntity(mob);
		return mob;
	}

	private static void tick(ServerLevel level) {
		for (Mob mob : List.copyOf(ACTIVE)) {
			if (mob.isRemoved()) {
				ACTIVE.remove(mob);
				continue;
			}
			if (mob.level() != level) {
				continue;
			}
			Player nearest = level.getNearestPlayer(mob, 2.5);
			boolean fizzling = mob instanceof Creeper creeper && creeper.getSwellDir() > 0;
			if (nearest != null || fizzling || mob.tickCount > LIFETIME || mob.isOnFire()) {
				vanish(mob);
			}
		}
	}

	public static void vanish(Mob mob) {
		if (mob.level() instanceof ServerLevel level) {
			level.sendParticles(ParticleTypes.CLOUD, mob.getX(), mob.getY() + mob.getBbHeight() / 2.0, mob.getZ(), 16, 0.3, 0.6, 0.3, 0.02);
			level.sendParticles(ParticleTypes.WHITE_ASH, mob.getX(), mob.getY() + 1.0, mob.getZ(), 20, 0.4, 0.6, 0.4, 0.01);
			level.playSound(null, mob.getX(), mob.getY(), mob.getZ(), SoundEvents.ILLUSIONER_MIRROR_MOVE, SoundSource.HOSTILE, 0.8F, 1.4F);
		}
		ACTIVE.remove(mob);
		mob.discard();
	}

	public static int activeCount() {
		return (int) ACTIVE.stream().filter(mob -> !mob.isRemoved()).count();
	}
}
