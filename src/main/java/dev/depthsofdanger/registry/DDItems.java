package dev.depthsofdanger.registry;

import dev.depthsofdanger.DepthsOfDanger;
import dev.depthsofdanger.item.DemolitionOrdersItem;
import dev.depthsofdanger.item.GunItem;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;

/** Items and gear of the update. */
public final class DDItems {
	/** Display order in the creative tab. */
	public static final List<Item> CREATIVE_ORDER = new ArrayList<>();

	// ---------------------------------------------------------------- materials
	public static final ResourceKey<EquipmentAsset> TURTLE_SHELL_ASSET = asset("turtle_shell");
	public static final ResourceKey<EquipmentAsset> SUN_HAT_ASSET = asset("sun_hat");
	public static final ResourceKey<EquipmentAsset> DUST_GOGGLES_ASSET = asset("dust_goggles");

	/** Same numbers as the vanilla Turtle Shell (which becomes the set's helmet). */
	public static final ArmorMaterial TURTLE_SHELL = new ArmorMaterial(
		25, Map.of(ArmorType.BOOTS, 2, ArmorType.LEGGINGS, 5, ArmorType.CHESTPLATE, 6, ArmorType.HELMET, 2, ArmorType.BODY, 5),
		9, SoundEvents.ARMOR_EQUIP_TURTLE, 0.0F, 0.0F, ItemTags.REPAIRS_TURTLE_HELMET, TURTLE_SHELL_ASSET);
	public static final ArmorMaterial STRAW = new ArmorMaterial(
		7, Map.of(ArmorType.HELMET, 1), 12, SoundEvents.ARMOR_EQUIP_LEATHER, 0.0F, 0.0F, DDTags.Items.REPAIRS_SUN_HAT, SUN_HAT_ASSET);
	public static final ArmorMaterial GOGGLES = new ArmorMaterial(
		10, Map.of(ArmorType.HELMET, 1), 10, SoundEvents.ARMOR_EQUIP_LEATHER, 0.0F, 0.0F, ItemTags.REPAIRS_LEATHER_ARMOR, DUST_GOGGLES_ASSET);

	// ---------------------------------------------------------------- survival gear
	public static final Item SUN_HAT = register("sun_hat", Item::new, new Item.Properties().humanoidArmor(STRAW, ArmorType.HELMET));
	public static final Item DUST_GOGGLES = register("dust_goggles", Item::new, new Item.Properties().humanoidArmor(GOGGLES, ArmorType.HELMET));
	public static final Item TURTLE_SHELL_CHESTPLATE = register("turtle_shell_chestplate", Item::new, turtle(ArmorType.CHESTPLATE, 0.10, 1.0));
	public static final Item TURTLE_SHELL_LEGGINGS = register("turtle_shell_leggings", Item::new, turtle(ArmorType.LEGGINGS, 0.15, 0.0));
	public static final Item TURTLE_SHELL_BOOTS = register("turtle_shell_boots", Item::new, turtle(ArmorType.BOOTS, 0.25, 0.0));

	// ---------------------------------------------------------------- food and tools
	public static final Item FRIED_EGG = register("fried_egg", Item::new, new Item.Properties()
		.food(new FoodProperties.Builder().nutrition(4).saturationModifier(0.6F).build(), Consumables.defaultFood().consumeSeconds(0.8F).build()));
	public static final Item GREEN_APPLE = register("green_apple", Item::new, new Item.Properties()
		.food(new FoodProperties.Builder().nutrition(4).saturationModifier(0.4F).build()));
	public static final Item DEMOLITION_ORDERS = register("demolition_orders", DemolitionOrdersItem::new,
		new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON));

	// ---------------------------------------------------------------- firearms
	public static final Item BULLET = register("bullet", Item::new, new Item.Properties());
	public static final Item REVOLVER = register("revolver", p -> new GunItem(
		new GunItem.Spec(6, 8.0F, 12, 40, 48.0, 0.01F, 6.0F, false, SoundEvents.FIREWORK_ROCKET_LARGE_BLAST, 1.6F, 1.4F), p),
		gun(350));
	public static final Item PISTOL = register("pistol", p -> new GunItem(
		new GunItem.Spec(12, 5.0F, 6, 30, 40.0, 0.015F, 3.5F, false, SoundEvents.FIREWORK_ROCKET_BLAST, 1.4F, 1.7F), p),
		gun(500));
	public static final Item ASSAULT_RIFLE = register("assault_rifle", p -> new GunItem(
		new GunItem.Spec(30, 4.0F, 3, 50, 64.0, 0.03F, 1.6F, true, SoundEvents.FIREWORK_ROCKET_BLAST, 1.2F, 2.0F), p),
		gun(900).rarity(Rarity.UNCOMMON));
	public static final Item SNIPER_RIFLE = register("sniper_rifle", p -> new GunItem(
		new GunItem.Spec(5, 20.0F, 30, 60, 160.0, 0.0F, 12.0F, false, SoundEvents.GENERIC_EXPLODE.value(), 0.9F, 1.9F), p),
		gun(250).rarity(Rarity.RARE));

	private DDItems() {}

	/** Turtle Shell pieces: vanilla-turtle armor plus faster swimming and (chestplate) better breath. */
	private static Item.Properties turtle(ArmorType type, double swimBonus, double oxygenBonus) {
		EquipmentSlotGroup slot = EquipmentSlotGroup.bySlot(type.getSlot());
		ItemAttributeModifiers modifiers = TURTLE_SHELL.createAttributes(type).withModifierAdded(Attributes.WATER_MOVEMENT_EFFICIENCY,
			new AttributeModifier(DepthsOfDanger.id("turtle_shell." + type.getName()), swimBonus, AttributeModifier.Operation.ADD_VALUE), slot);
		if (oxygenBonus > 0.0) {
			modifiers = modifiers.withModifierAdded(Attributes.OXYGEN_BONUS,
				new AttributeModifier(DepthsOfDanger.id("turtle_shell." + type.getName() + ".breath"), oxygenBonus, AttributeModifier.Operation.ADD_VALUE), slot);
		}
		return new Item.Properties().humanoidArmor(TURTLE_SHELL, type).attributes(modifiers);
	}

	private static Item.Properties gun(int durability) {
		return new Item.Properties().durability(durability).repairable(net.minecraft.world.item.Items.IRON_INGOT);
	}

	private static ResourceKey<EquipmentAsset> asset(String name) {
		return ResourceKey.create(EquipmentAssets.ROOT_ID, DepthsOfDanger.id(name));
	}

	private static Item register(String name, Function<Item.Properties, Item> factory, Item.Properties properties) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, DepthsOfDanger.id(name));
		Item item = Registry.register(BuiltInRegistries.ITEM, key, factory.apply(properties.setId(key)));
		CREATIVE_ORDER.add(item);
		return item;
	}

	public static void init() {}
}
