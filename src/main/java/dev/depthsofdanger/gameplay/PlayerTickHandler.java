package dev.depthsofdanger.gameplay;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.level.ServerPlayer;

/** Server logic that runs every tick for every player. */
public final class PlayerTickHandler {
	private PlayerTickHandler() {}

	public static void init() {
		ServerTickEvents.END_LEVEL_TICK.register(level -> {
			for (ServerPlayer player : level.players()) {
				Thirst.tick(player);
				TurtleShell.tick(player);
				int age = player.tickCount;
				if (age % 4 == 0) {
					ChickenParachute.tick(player);
				}
				if (age % 10 == 0) {
					Sandstorms.tick(player);
				}
				if (age % 20 == 0) {
					Heat.tickSecond(player);
					Allergies.tickSecond(player);
				}
				if (age % 60 == 0) {
					Drinks.catchRain(player);
				}
				if (age % 1200 == 0) {
					CopperOxidation.tickMinute(player);
				}
			}
		});
	}
}
