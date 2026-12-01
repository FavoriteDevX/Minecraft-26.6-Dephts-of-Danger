package dev.depthsofdanger.network;

import dev.depthsofdanger.gameplay.Drinks;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

public final class DDNetworking {
	private DDNetworking() {}

	public static void init() {
		PayloadTypeRegistry.serverboundPlay().register(DrinkWaterPayload.TYPE, DrinkWaterPayload.CODEC);
		ServerPlayNetworking.registerGlobalReceiver(DrinkWaterPayload.TYPE, (payload, context) -> Drinks.drinkFromWorld(context.player()));
	}
}
