package dev.depthsofdanger.gameplay;

import dev.depthsofdanger.registry.DDAttachments;
import dev.depthsofdanger.registry.DDDamageTypes;
import dev.depthsofdanger.registry.DDEffects;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.player.Player;

/**
 * Thirst: a second survival bar above the hunger bar.
 *
 * <ul>
 *   <li>Every action that makes you hungry (sprinting, jumping, fighting, mining) also makes you
 *       thirsty, and thirst also drains slowly on its own — twice as fast under a scorching sun.</li>
 *   <li>Every {@value #EXHAUSTION_PER_POINT} points of exhaustion cost one point of hydration,
 *       then one point of thirst.</li>
 *   <li>At 3 droplets or less you cannot sprint. At 0 you take dehydration damage like
 *       starvation (stops at 5 hearts on Easy, at half a heart on Normal, kills on Hard).</li>
 *   <li>Drinks refill it (see {@link Drinks}): water bottles, milk, potions, juicy food, rain.</li>
 * </ul>
 */
public final class Thirst {
	public static final float EXHAUSTION_PER_POINT = 4.0F;
	/** Passive drain per tick: one point of thirst every ~40 s with no hydration left. */
	public static final float PASSIVE_PER_TICK = 0.005F;
	/** Share of every food exhaustion point that also goes to thirst. */
	public static final float FROM_FOOD_EXHAUSTION = 0.75F;
	/** At this level or below you cannot sprint (same rule as hunger). */
	public static final int SPRINT_THRESHOLD = 6;
	public static final int DAMAGE_INTERVAL = 80;

	private Thirst() {}

	public static ThirstData get(Player player) {
		return player.getAttachedOrCreate(DDAttachments.THIRST);
	}

	public static void set(Player player, ThirstData data) {
		if (!data.equals(player.getAttached(DDAttachments.THIRST))) {
			player.setAttached(DDAttachments.THIRST, data);
		}
	}

	public static boolean canSprint(Player player) {
		return player.getAbilities().mayfly || get(player).level() > SPRINT_THRESHOLD;
	}

	public static void addExhaustion(Player player, float amount) {
		if (player.level().isClientSide() || player.getAbilities().invulnerable || amount <= 0.0F) {
			return;
		}
		float exhaustion = player.getAttachedOrCreate(DDAttachments.THIRST_EXHAUSTION) + amount;
		ThirstData data = get(player);
		while (exhaustion >= EXHAUSTION_PER_POINT) {
			exhaustion -= EXHAUSTION_PER_POINT;
			data = data.hydration() > 0.0F
				? new ThirstData(data.level(), Math.max(0.0F, data.hydration() - 1.0F))
				: new ThirstData(data.level() - 1, 0.0F);
		}
		player.setAttached(DDAttachments.THIRST_EXHAUSTION, exhaustion);
		set(player, data);
	}

	public static void drink(Player player, int amount, float hydration) {
		set(player, get(player).drink(amount, hydration));
	}

	/** Runs every server tick for each player. */
	public static void tick(ServerPlayer player) {
		if (player.getAbilities().invulnerable || player.isSpectator()) {
			return;
		}
		ServerLevel level = player.level();
		if (level.getDifficulty() == Difficulty.PEACEFUL) {
			if (player.tickCount % 20 == 0) {
				drink(player, 1, 0.0F);
			}
			return;
		}
		float drain = PASSIVE_PER_TICK;
		if (Heat.isExposed(player)) {
			drain *= 2.0F;
		}
		if (player.hasEffect(DDEffects.HEATSTROKE)) {
			drain *= 1.5F;
		}
		addExhaustion(player, drain);

		ThirstData data = get(player);
		if (data.level() <= 0 && player.tickCount % DAMAGE_INTERVAL == 0) {
			Difficulty difficulty = level.getDifficulty();
			if (player.getHealth() > 10.0F || difficulty == Difficulty.HARD || player.getHealth() > 1.0F && difficulty == Difficulty.NORMAL) {
				player.hurtServer(level, level.damageSources().source(DDDamageTypes.DEHYDRATION), 1.0F);
			}
		}
	}
}
