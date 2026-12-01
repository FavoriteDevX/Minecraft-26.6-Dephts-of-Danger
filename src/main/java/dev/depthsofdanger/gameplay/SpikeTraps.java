package dev.depthsofdanger.gameplay;

import dev.depthsofdanger.registry.DDDamageTypes;
import com.mojang.math.Transformation;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseItemBehavior;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * Spike traps: a spear inside a dispenser is not shot out — it stabs. Each redstone pulse thrusts
 * the spear two blocks out of the dispenser's face, hitting every creature there for the spear's
 * melee damage, then pulls it back in. The spear loses one durability per stab.
 */
public final class SpikeTraps {
	public static final DispenseItemBehavior BEHAVIOR = SpikeTraps::stab;
	public static final String DISPLAY_TAG = "depthsofdanger.spike";
	private static final int SHOW_TICKS = 8;
	private static final List<Shown> SHOWN = new ArrayList<>();

	private record Shown(Display.ItemDisplay display, long removeAt) {
	}

	private SpikeTraps() {}

	public static void init() {
		ServerTickEvents.END_LEVEL_TICK.register(level -> {
			for (Iterator<Shown> it = SHOWN.iterator(); it.hasNext(); ) {
				Shown shown = it.next();
				if (shown.display.isRemoved() || shown.display.level() == level && level.getGameTime() >= shown.removeAt) {
					shown.display.discard();
					it.remove();
				}
			}
		});
		ServerEntityEvents.ENTITY_LOAD.register((entity, level) -> {
			if (entity instanceof Display.ItemDisplay display && entity.entityTags().contains(DISPLAY_TAG)
				&& SHOWN.stream().noneMatch(shown -> shown.display == display)) {
				display.discard();
			}
		});
	}

	private static ItemStack stab(BlockSource source, ItemStack stack) {
		Direction facing = source.state().getValue(DispenserBlock.FACING);
		stab(source.level(), source.pos(), facing, stack);
		return stack;
	}

	/** Melee damage of the weapon, the same number its tooltip shows. */
	public static float damageOf(ItemStack weapon) {
		ItemAttributeModifiers modifiers = weapon.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY);
		return (float) modifiers.compute(Attributes.ATTACK_DAMAGE, 1.0, EquipmentSlot.MAINHAND);
	}

	public static int stab(ServerLevel level, BlockPos dispenser, Direction facing, ItemStack spear) {
		BlockPos front = dispenser.relative(facing);
		AABB reach = new AABB(front).expandTowards(facing.getStepX(), facing.getStepY(), facing.getStepZ());
		float damage = damageOf(spear);
		int hit = 0;
		for (LivingEntity victim : level.getEntitiesOfClass(LivingEntity.class, reach, LivingEntity::isAlive)) {
			if (victim.hurtServer(level, level.damageSources().source(DDDamageTypes.SPIKE_TRAP), damage)) {
				Knockback.apply(victim, 0.4, -facing.getStepX(), -facing.getStepZ());
				hit++;
			}
		}
		level.playSound(null, dispenser, SoundEvents.PISTON_EXTEND, SoundSource.BLOCKS, 0.5F, 1.6F);
		level.playSound(null, front, hit > 0 ? SoundEvents.TRIDENT_HIT : SoundEvents.TRIDENT_THROW.value(), SoundSource.BLOCKS, 0.9F, 1.2F);
		spear.hurtAndBreak(1, level, null, item -> {});
		show(level, dispenser, facing, spear);
		return hit;
	}

	/** A short-lived item display of the spear poking out of the dispenser. */
	private static void show(ServerLevel level, BlockPos dispenser, Direction facing, ItemStack spear) {
		if (spear.isEmpty()) {
			return;
		}
		Display.ItemDisplay display = EntityTypes.ITEM_DISPLAY.create(level, EntitySpawnReason.TRIGGERED);
		if (display == null) {
			return;
		}
		Vec3 center = Vec3.atCenterOf(dispenser).add(facing.getStepX() * 1.0, facing.getStepY() * 1.0, facing.getStepZ() * 1.0);
		display.snapTo(center.x, center.y, center.z, 0.0F, 0.0F);
		display.setItemStack(spear.copyWithCount(1));
		display.setItemTransform(ItemDisplayContext.FIXED);
		// The icon is drawn tip-up-right: turn that diagonal to point where the dispenser faces.
		Vector3f tip = new Vector3f(1.0F, 1.0F, 0.0F).normalize();
		Quaternionf rotation = new Quaternionf().rotationTo(tip, new Vector3f(facing.getStepX(), facing.getStepY(), facing.getStepZ()));
		display.setTransformation(new Transformation(new Vector3f(), rotation, new Vector3f(2.0F, 2.0F, 2.0F), new Quaternionf()));
		display.addTag(DISPLAY_TAG);
		display.setBrightnessOverride(new net.minecraft.util.Brightness(15, 15));
		SHOWN.add(new Shown(display, level.getGameTime() + SHOW_TICKS)); // before it joins, or the load hook would discard it
		level.addFreshEntity(display);
	}
}
