package dev.depthsofdanger.registry;

import com.mojang.serialization.Codec;
import dev.depthsofdanger.DepthsOfDanger;
import dev.depthsofdanger.gameplay.AnimalsFightBack;
import dev.depthsofdanger.gameplay.TamedCreepers;
import dev.depthsofdanger.gameplay.ThirstData;
import java.util.List;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.world.item.ItemStack;

/** Data stored on players and mobs (survives relogs and server restarts where it should). */
public final class DDAttachments {
	/** Thirst bar (0..20) and hydration. Synced to its own player so the HUD can draw it. Resets to full on respawn. */
	public static final AttachmentType<ThirstData> THIRST = AttachmentRegistry.create(DepthsOfDanger.id("thirst"),
		builder -> builder.persistent(ThirstData.CODEC).initializer(() -> ThirstData.FULL)
			.syncWith(ThirstData.STREAM_CODEC, AttachmentSyncPredicate.targetOnly()));

	/** Server-only thirst exhaustion accumulator (changes every tick, so it is kept apart from the synced bar). */
	public static final AttachmentType<Float> THIRST_EXHAUSTION = AttachmentRegistry.create(DepthsOfDanger.id("thirst_exhaustion"),
		builder -> builder.persistent(Codec.FLOAT).initializer(() -> 0.0F));

	/** Seconds of accumulated sun exposure in scorching biomes. */
	public static final AttachmentType<Integer> HEAT = AttachmentRegistry.create(DepthsOfDanger.id("heat"),
		builder -> builder.persistent(Codec.INT).initializer(() -> 0));

	/** Soulbound bundles held back from the death drop, returned on respawn. */
	public static final AttachmentType<List<ItemStack>> SOULBOUND_ITEMS = AttachmentRegistry.create(DepthsOfDanger.id("soulbound_items"),
		builder -> builder.persistent(ItemStack.CODEC.listOf()).copyOnDeath());

	/** A creeper that was tamed with gunpowder: its owner, whether it stays put, and where it was ordered to blow up. */
	public static final AttachmentType<TamedCreepers.Tamed> TAMED_CREEPER = AttachmentRegistry.create(DepthsOfDanger.id("tamed_creeper"),
		builder -> builder.persistent(TamedCreepers.Tamed.CODEC));

	/** A farm animal that decided to fight back (not saved: animals calm down after a reload). */
	public static final AttachmentType<AnimalsFightBack.Rage> ENRAGED = AttachmentRegistry.create(DepthsOfDanger.id("enraged"));

	private DDAttachments() {}

	public static void init() {}
}
