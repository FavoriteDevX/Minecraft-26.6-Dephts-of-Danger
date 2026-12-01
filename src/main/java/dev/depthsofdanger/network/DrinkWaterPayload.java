package dev.depthsofdanger.network;

import dev.depthsofdanger.DepthsOfDanger;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Client → server: "I sneak-used an empty hand on water; let me drink". The server re-checks everything. */
public record DrinkWaterPayload() implements CustomPacketPayload {
	public static final DrinkWaterPayload INSTANCE = new DrinkWaterPayload();
	public static final CustomPacketPayload.Type<DrinkWaterPayload> TYPE = new CustomPacketPayload.Type<>(DepthsOfDanger.id("drink_water"));
	public static final StreamCodec<ByteBuf, DrinkWaterPayload> CODEC = StreamCodec.unit(INSTANCE);

	@Override
	public CustomPacketPayload.Type<DrinkWaterPayload> type() {
		return TYPE;
	}
}
