package dev.depthsofdanger.registry;

import dev.depthsofdanger.DepthsOfDanger;
import dev.depthsofdanger.block.GunpowderTrailBlock;
import java.util.function.Function;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

public final class DDBlocks {
	/** Gunpowder poured on the ground. Placed by using gunpowder on a block; it has no item of its own. */
	public static final Block GUNPOWDER_TRAIL = register("gunpowder_trail", GunpowderTrailBlock::new,
		BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).noCollision().instabreak().sound(SoundType.SAND)
			.lightLevel(state -> state.getValue(GunpowderTrailBlock.LIT) ? 9 : 0).pushReaction(PushReaction.POPPED));

	private DDBlocks() {}

	private static Block register(String name, Function<BlockBehaviour.Properties, Block> factory, BlockBehaviour.Properties properties) {
		ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, DepthsOfDanger.id(name));
		return Registry.register(BuiltInRegistries.BLOCK, key, factory.apply(properties.setId(key)));
	}

	public static void init() {}
}
