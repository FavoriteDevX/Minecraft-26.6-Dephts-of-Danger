package dev.depthsofdanger.registry;

import com.mojang.serialization.Codec;
import dev.depthsofdanger.DepthsOfDanger;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.codec.ByteBufCodecs;

/** Data components owned by the new items. */
public final class DDComponents {
	/** The spot a set of Demolition Orders points at (where a tamed creeper will march and explode). */
	public static final DataComponentType<GlobalPos> DEMOLITION_TARGET = register("demolition_target",
		DataComponentType.<GlobalPos>builder().persistent(GlobalPos.CODEC).networkSynchronized(GlobalPos.STREAM_CODEC).build());

	/** Rounds currently in a gun's magazine. */
	public static final DataComponentType<Integer> LOADED_AMMO = register("loaded_ammo",
		DataComponentType.<Integer>builder().persistent(Codec.intRange(0, 256)).networkSynchronized(ByteBufCodecs.VAR_INT).build());

	/** How weathered a piece of copper armor is: 1 exposed, 2 weathered, 3 oxidized (absent = fresh). */
	public static final DataComponentType<Integer> OXIDATION = register("oxidation",
		DataComponentType.<Integer>builder().persistent(Codec.intRange(0, 3)).networkSynchronized(ByteBufCodecs.VAR_INT).build());
	/** Waxed copper armor never oxidizes further. */
	public static final DataComponentType<Boolean> WAXED = register("waxed",
		DataComponentType.<Boolean>builder().persistent(Codec.BOOL).networkSynchronized(ByteBufCodecs.BOOL).build());

	private DDComponents() {}

	private static <T> DataComponentType<T> register(String name, DataComponentType<T> type) {
		return Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, DepthsOfDanger.id(name), type);
	}

	public static void init() {}
}
