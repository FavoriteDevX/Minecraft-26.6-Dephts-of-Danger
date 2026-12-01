package dev.depthsofdanger.gameplay;

import dev.depthsofdanger.registry.DDItems;
import java.util.Set;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.EmptyLootItem;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;

/**
 * Where the new things turn up in vanilla loot: green apples fall from birch and cherry leaves,
 * desert temples hide Sun Hats and Dust Goggles, and bullets (and the odd revolver) wait in
 * dungeons, mineshafts and weaponsmiths' chests.
 */
public final class Loot {
	public static final float GREEN_APPLE_CHANCE = 0.01F;
	private static final Set<String> GREEN_APPLE_LEAVES = Set.of("blocks/birch_leaves", "blocks/cherry_leaves");

	private Loot() {}

	private static ResourceKey<LootTable> vanilla(String path) {
		return ResourceKey.create(Registries.LOOT_TABLE, Identifier.withDefaultNamespace(path));
	}

	public static void init() {
		LootTableEvents.MODIFY.register((key, builder, source, registries) -> {
			if (!source.isBuiltin()) {
				return;
			}
			String path = key.identifier().getNamespace().equals("minecraft") ? key.identifier().getPath() : "";
			if (GREEN_APPLE_LEAVES.contains(path)) {
				builder.withPool(LootPool.lootPool().setRolls(ContextIntProviders.exactly(1))
					.add(LootItem.lootTableItem(DDItems.GREEN_APPLE))
					.when(LootItemRandomChanceCondition.randomChance(GREEN_APPLE_CHANCE)));
			} else if (path.equals("chests/desert_pyramid")) {
				builder.withPool(pool(1, DDItems.SUN_HAT, 3, 1, DDItems.DUST_GOGGLES, 3, 1, DDItems.BULLET, 2, 6));
			} else if (path.equals("chests/simple_dungeon") || path.equals("chests/abandoned_mineshaft")) {
				builder.withPool(pool(1, DDItems.BULLET, 6, 8, DDItems.REVOLVER, 1, 1, DDItems.FRIED_EGG, 2, 3));
			} else if (path.equals("chests/village/village_weaponsmith")) {
				builder.withPool(pool(1, DDItems.BULLET, 4, 12, DDItems.PISTOL, 1, 1, DDItems.DUST_GOGGLES, 1, 1));
			}
		});
	}

	/** A one-roll pool: three weighted items with a max count each, plus a chance of nothing. */
	private static LootPool.Builder pool(int rolls, Item a, int weightA, int maxA, Item b, int weightB, int maxB, Item c, int weightC, int maxC) {
		return LootPool.lootPool().setRolls(ContextIntProviders.exactly(rolls))
			.add(entry(a, weightA, maxA)).add(entry(b, weightB, maxB)).add(entry(c, weightC, maxC))
			.add(EmptyLootItem.emptyItem().setWeight(6));
	}

	private static LootItem.Builder<?> entry(Item item, int weight, int max) {
		LootItem.Builder<?> entry = LootItem.lootTableItem(item).setWeight(weight);
		if (max > 1) {
			entry.apply(SetItemCountFunction.setCount(ContextIntProviders.between(1, max)));
		}
		return entry;
	}
}
