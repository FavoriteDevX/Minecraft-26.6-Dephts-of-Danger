package dev.depthsofdanger.gameplay;

import java.util.List;
import net.fabricmc.fabric.api.item.v1.DefaultItemComponentEvents;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.Consumables;

/** Snack-sized foods: berries, cookies, melon and beetroot are eaten twice as fast, like dried kelp. */
public final class QuickSnacks {
	public static final float SNACK_SECONDS = 0.8F;
	public static final List<Item> SNACKS = List.of(Items.SWEET_BERRIES, Items.GLOW_BERRIES, Items.COOKIE, Items.MELON_SLICE, Items.BEETROOT);

	private QuickSnacks() {}

	public static void init() {
		DefaultItemComponentEvents.MODIFY.register(context -> context.modify(SNACKS,
			(builder, item) -> builder.set(DataComponents.CONSUMABLE, Consumables.defaultFood().consumeSeconds(SNACK_SECONDS).build())));
	}
}
