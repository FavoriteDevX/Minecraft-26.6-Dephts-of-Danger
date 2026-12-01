package dev.depthsofdanger.gameplay;

import dev.depthsofdanger.registry.DDDamageTypes;
import dev.depthsofdanger.registry.DDEnchantments;
import dev.depthsofdanger.registry.DDTags;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;

/** Small dangers of the world itself. */
public final class Hazards {
	/** Friction of wet grass (normal blocks are 0.6, slime 0.8, ice 0.98). */
	public static final float WET_FRICTION = 0.85F;
	public static final float STONECUTTER_DAMAGE = 2.0F;

	private Hazards() {}

	/** Stonecutters bite: walking on one without sneaking cuts you, like magma burns. */
	public static void stonecutterStep(Level level, Entity entity) {
		if (level instanceof ServerLevel serverLevel && entity instanceof LivingEntity living && !entity.isSteppingCarefully()) {
			living.hurtServer(serverLevel, serverLevel.damageSources().source(DDDamageTypes.STONECUTTER), STONECUTTER_DAMAGE);
		}
	}

	/** Rain makes grass and dirt paths slippery (sneaking keeps your footing). */
	public static float friction(LivingEntity entity, BlockPos below, float original) {
		Level level = entity.level();
		if (original < WET_FRICTION && !entity.isSteppingCarefully() && level.isRaining()
			&& level.getBlockState(below).is(DDTags.Blocks.SLIPPERY_WHEN_WET) && level.isRainingAt(below.above())) {
			return WET_FRICTION;
		}
		return original;
	}

	/** Feather Falling boots let you land on farmland without trampling it. */
	public static boolean tramples(Entity entity) {
		return !(entity instanceof LivingEntity living)
			|| DDEnchantments.level(living, Enchantments.FEATHER_FALLING, living.getItemBySlot(EquipmentSlot.FEET)) <= 0;
	}
}
