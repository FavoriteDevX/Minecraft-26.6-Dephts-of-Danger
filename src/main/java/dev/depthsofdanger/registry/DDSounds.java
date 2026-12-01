package dev.depthsofdanger.registry;

import dev.depthsofdanger.DepthsOfDanger;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.SoundType;

public final class DDSounds {
	/** A short sob played on every pickaxe hit while mining Crying Obsidian (see {@code sounds.json}). */
	public static final SoundEvent CRYING_OBSIDIAN_SOB = register("block.crying_obsidian.sob");

	/** Stone sounds for Crying Obsidian, except that hitting it makes it cry. */
	public static final SoundType CRYING_OBSIDIAN = new SoundType(1.0F, 1.0F,
		SoundEvents.STONE_BREAK, SoundEvents.STONE_STEP, SoundEvents.STONE_PLACE, CRYING_OBSIDIAN_SOB, SoundEvents.STONE_FALL);

	private DDSounds() {}

	private static SoundEvent register(String name) {
		return Registry.register(BuiltInRegistries.SOUND_EVENT, DepthsOfDanger.id(name), SoundEvent.createVariableRangeEvent(DepthsOfDanger.id(name)));
	}

	public static void init() {}
}
