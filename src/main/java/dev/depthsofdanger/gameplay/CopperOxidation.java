package dev.depthsofdanger.gameplay;

import dev.depthsofdanger.DepthsOfDanger;
import dev.depthsofdanger.registry.DDComponents;
import java.util.List;
import java.util.Optional;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.item.equipment.Equippable;

/**
 * Copper armor weathers like copper blocks: every minute you wear a piece there is a
 * {@value #CHANCE_PERCENT}% chance it oxidizes one stage (×3 in rain or water): fresh → exposed →
 * weathered → oxidized. Weathered pieces lose half an armor point, oxidized ones a full point.
 * Hold the piece in your off hand and use an <b>axe</b> to scrape a stage off, or a
 * <b>honeycomb</b> to wax it so it never changes again (the axe also scrapes the wax off).
 */
public final class CopperOxidation {
	public static final List<Item> PIECES = List.of(Items.COPPER_HELMET, Items.COPPER_CHESTPLATE, Items.COPPER_LEGGINGS, Items.COPPER_BOOTS);
	public static final int MAX_STAGE = 3;
	public static final int CHANCE_PERCENT = 10;
	public static final String[] STAGE_NAMES = {"fresh", "exposed", "weathered", "oxidized"};

	private CopperOxidation() {}

	public static void init() {
		UseItemCallback.EVENT.register((player, level, hand) -> {
			if (hand != InteractionHand.MAIN_HAND) {
				return InteractionResult.PASS;
			}
			ItemStack tool = player.getMainHandItem();
			ItemStack armor = player.getOffhandItem();
			if (!isCopperArmor(armor)) {
				return InteractionResult.PASS;
			}
			if (tool.is(Items.HONEYCOMB) && !isWaxed(armor)) {
				if (!level.isClientSide()) {
					armor.set(DDComponents.WAXED, true);
					tool.consume(1, player);
					effects(player, true);
				}
				return InteractionResult.SUCCESS;
			}
			if (tool.is(ItemTags.AXES) && (isWaxed(armor) || stage(armor) > 0)) {
				if (!level.isClientSide()) {
					if (isWaxed(armor)) {
						armor.remove(DDComponents.WAXED);
					} else {
						setStage(armor, stage(armor) - 1);
					}
					tool.hurtAndBreak(1, player, EquipmentSlot.MAINHAND);
					effects(player, false);
				}
				return InteractionResult.SUCCESS;
			}
			return InteractionResult.PASS;
		});
	}

	private static void effects(Player player, boolean wax) {
		player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
			wax ? SoundEvents.HONEYCOMB_WAX_ON : SoundEvents.AXE_SCRAPE.value(), SoundSource.PLAYERS, 1.0F, 1.0F);
		if (player.level() instanceof ServerLevel level) {
			level.sendParticles(wax ? ParticleTypes.WAX_ON : ParticleTypes.SCRAPE, player.getX(), player.getY() + 1.0, player.getZ(), 10, 0.4, 0.4, 0.4, 0.5);
		}
	}

	public static boolean isCopperArmor(ItemStack stack) {
		return PIECES.contains(stack.getItem());
	}

	public static int stage(ItemStack stack) {
		return stack.getOrDefault(DDComponents.OXIDATION, 0);
	}

	public static boolean isWaxed(ItemStack stack) {
		return stack.getOrDefault(DDComponents.WAXED, false);
	}

	public static ResourceKey<EquipmentAsset> assetFor(int stage) {
		return stage <= 0 ? EquipmentAssets.COPPER : ResourceKey.create(EquipmentAssets.ROOT_ID, DepthsOfDanger.id("copper_" + STAGE_NAMES[stage]));
	}

	public static float armorPenalty(int stage) {
		return stage >= 2 ? 0.5F * (stage - 1) : 0.0F;
	}

	/** Changes the oxidation stage: look (item and worn texture) and protection follow. */
	public static void setStage(ItemStack stack, int stage) {
		stage = Math.clamp(stage, 0, MAX_STAGE);
		Equippable base = stack.getItem().components().get(DataComponents.EQUIPPABLE);
		ItemAttributeModifiers attributes = stack.getItem().components().getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY);
		if (stage == 0) {
			stack.remove(DDComponents.OXIDATION);
			stack.set(DataComponents.EQUIPPABLE, base);
			stack.set(DataComponents.ATTRIBUTE_MODIFIERS, attributes);
			return;
		}
		stack.set(DDComponents.OXIDATION, stage);
		if (base != null) {
			stack.set(DataComponents.EQUIPPABLE, new Equippable(base.slot(), base.equipSound(), Optional.of(assetFor(stage)), base.cameraOverlay(),
				base.allowedEntities(), base.dispensable(), base.swappable(), base.damageOnHurt(), base.equipOnInteract(), base.canBeSheared(),
				base.shearingSound()));
			float penalty = armorPenalty(stage);
			if (penalty > 0.0F) {
				attributes = attributes.withModifierAdded(Attributes.ARMOR, new AttributeModifier(DepthsOfDanger.id("oxidation"), -penalty,
					AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.bySlot(base.slot()));
			}
		}
		stack.set(DataComponents.ATTRIBUTE_MODIFIERS, attributes);
	}

	/** Once a minute for every player. */
	public static void tickMinute(ServerPlayer player) {
		int chance = player.isInWaterOrRain() ? CHANCE_PERCENT * 3 : CHANCE_PERCENT;
		for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
			ItemStack stack = player.getItemBySlot(slot);
			if (isCopperArmor(stack) && !isWaxed(stack) && stage(stack) < MAX_STAGE && player.getRandom().nextInt(100) < chance) {
				setStage(stack, stage(stack) + 1);
			}
		}
	}
}
