package dev.depthsofdanger.gameplay;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/**
 * The thirst bar: {@code level} works like the food level (0..20, two points per droplet) and
 * {@code hydration} like saturation (drained first, shown as yellow outlines on the droplets).
 */
public record ThirstData(int level, float hydration) {
	public static final int MAX = 20;
	public static final ThirstData FULL = new ThirstData(MAX, 5.0F);

	public static final Codec<ThirstData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
		Codec.intRange(0, MAX).fieldOf("level").forGetter(ThirstData::level),
		Codec.floatRange(0.0F, MAX).fieldOf("hydration").forGetter(ThirstData::hydration)
	).apply(instance, ThirstData::new));

	public static final StreamCodec<ByteBuf, ThirstData> STREAM_CODEC = StreamCodec.composite(
		ByteBufCodecs.VAR_INT, ThirstData::level,
		ByteBufCodecs.FLOAT, ThirstData::hydration,
		ThirstData::new);

	public ThirstData {
		level = Math.clamp(level, 0, MAX);
		hydration = Math.clamp(hydration, 0.0F, level);
	}

	public ThirstData drink(int amount, float hydrationGain) {
		int newLevel = Math.min(MAX, this.level + amount);
		return new ThirstData(newLevel, Math.min(newLevel, this.hydration + hydrationGain));
	}
}
