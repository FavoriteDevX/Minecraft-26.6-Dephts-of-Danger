package dev.depthsofdanger.registry;

import dev.depthsofdanger.DepthsOfDanger;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;

public final class DDTags {
	private DDTags() {}

	public static final class Items {
		/** Shields that can carry the Parry enchantment. */
		public static final TagKey<Item> ENCHANTABLE_SHIELD = TagKey.create(Registries.ITEM, DepthsOfDanger.id("enchantable/shield"));
		/** Spears that turn a dispenser into a spike trap. */
		public static final TagKey<Item> SPIKE_TRAP_WEAPONS = TagKey.create(Registries.ITEM, DepthsOfDanger.id("spike_trap_weapons"));
		public static final TagKey<Item> REPAIRS_SUN_HAT = TagKey.create(Registries.ITEM, DepthsOfDanger.id("repairs_sun_hat"));

		private Items() {}
	}

	public static final class Blocks {
		/** Blocks a bullet shatters (glass, panes, ice). */
		public static final TagKey<Block> BULLET_BREAKABLE = TagKey.create(Registries.BLOCK, DepthsOfDanger.id("bullet_breakable"));
		/** Blocks that get slippery while it rains on them. */
		public static final TagKey<Block> SLIPPERY_WHEN_WET = TagKey.create(Registries.BLOCK, DepthsOfDanger.id("slippery_when_wet"));

		private Blocks() {}
	}

	public static final class Entities {
		/** Farm animals that may fight back when a player hurts them. */
		public static final TagKey<EntityType<?>> FIGHTS_BACK = TagKey.create(Registries.ENTITY_TYPE, DepthsOfDanger.id("fights_back"));
		/** Mobs fooled by a player wearing the matching head. */
		public static final TagKey<EntityType<?>> FOOLED_BY_ZOMBIE_HEAD = TagKey.create(Registries.ENTITY_TYPE, DepthsOfDanger.id("fooled_by/zombie_head"));
		public static final TagKey<EntityType<?>> FOOLED_BY_SKELETON_SKULL = TagKey.create(Registries.ENTITY_TYPE, DepthsOfDanger.id("fooled_by/skeleton_skull"));
		public static final TagKey<EntityType<?>> FOOLED_BY_CREEPER_HEAD = TagKey.create(Registries.ENTITY_TYPE, DepthsOfDanger.id("fooled_by/creeper_head"));
		public static final TagKey<EntityType<?>> FOOLED_BY_WITHER_SKELETON_SKULL = TagKey.create(Registries.ENTITY_TYPE, DepthsOfDanger.id("fooled_by/wither_skeleton_skull"));

		private Entities() {}
	}

	public static final class Biomes {
		/** Where the sun builds up heat during the day. */
		public static final TagKey<Biome> SCORCHING = TagKey.create(Registries.BIOME, DepthsOfDanger.id("scorching"));
		/** Where rain turns into a sandstorm. */
		public static final TagKey<Biome> HAS_SANDSTORMS = TagKey.create(Registries.BIOME, DepthsOfDanger.id("has_sandstorms"));
		public static final TagKey<Biome> HAS_TRAPPED_VAULT = TagKey.create(Registries.BIOME, DepthsOfDanger.id("has_structure/trapped_vault"));

		private Biomes() {}
	}
}
