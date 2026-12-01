package dev.depthsofdanger.client;

import dev.depthsofdanger.client.mixin.FogRendererAccessor;
import dev.depthsofdanger.gameplay.CopperOxidation;
import dev.depthsofdanger.gameplay.Drinks;
import dev.depthsofdanger.gameplay.Sandstorms;
import dev.depthsofdanger.network.DrinkWaterPayload;
import dev.depthsofdanger.registry.DDComponents;
import dev.depthsofdanger.registry.DDParticles;
import java.util.List;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.fog.environment.FogEnvironment;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

public final class DepthsOfDangerClient implements ClientModInitializer {
	private static boolean useWasDown;
	private static int drinkCooldown;

	@Override
	public void onInitializeClient() {
		ParticleProviderRegistry.getInstance().register(DDParticles.SAND_GUST, SandGustParticle.Provider::new);
		List<FogEnvironment> fogs = FogRendererAccessor.depthsofdanger$environments();
		// After lava and powder snow, before blindness/darkness/water/atmosphere.
		fogs.add(Math.min(2, fogs.size()), new SandstormFogEnvironment());
		ThirstHud.init();
		ClientTickEvents.END_CLIENT_TICK.register(DepthsOfDangerClient::tick);
		ItemTooltipCallback.EVENT.register((stack, context, flag, lines) -> {
			Drinks.Quench quench = Drinks.quench(stack);
			if (quench != null) {
				lines.add(1, Component.translatable("tooltip.depthsofdanger.quenches", quench.thirst()).withStyle(ChatFormatting.AQUA));
			}
			if (CopperOxidation.isCopperArmor(stack)) {
				int stage = CopperOxidation.stage(stack);
				lines.add(1, Component.translatable("tooltip.depthsofdanger.oxidation." + CopperOxidation.STAGE_NAMES[stage])
					.withStyle(stage == 0 ? ChatFormatting.GOLD : ChatFormatting.DARK_AQUA));
				if (stack.getOrDefault(DDComponents.WAXED, false)) {
					lines.add(2, Component.translatable("tooltip.depthsofdanger.waxed").withStyle(ChatFormatting.YELLOW));
				}
			}
		});
	}

	private static void tick(Minecraft minecraft) {
		LocalPlayer player = minecraft.player;
		ClientLevel level = minecraft.level;
		if (player == null || level == null || minecraft.isPaused()) {
			useWasDown = false;
			return;
		}
		tickSandstorm(minecraft, player, level);

		// Sneak + use with an empty hand on water: take a sip.
		boolean useDown = minecraft.options.keyUse.isDown();
		if (drinkCooldown > 0) {
			drinkCooldown--;
		}
		if (useDown && !useWasDown && drinkCooldown == 0 && player.isShiftKeyDown() && player.getMainHandItem().isEmpty() && minecraft.gui.screen() == null) {
			HitResult hit = player.pick(player.blockInteractionRange(), 0.0F, true);
			if (hit instanceof BlockHitResult blockHit && hit.getType() == HitResult.Type.BLOCK
				&& level.getFluidState(blockHit.getBlockPos()).is(Fluids.WATER)) {
				ClientPlayNetworking.send(DrinkWaterPayload.INSTANCE);
				drinkCooldown = 15;
			}
		}
		useWasDown = useDown;
	}

	/** Sand gusts whipping past the camera while a sandstorm blows. */
	private static void tickSandstorm(Minecraft minecraft, LocalPlayer player, ClientLevel level) {
		BlockPos head = BlockPos.containing(player.getX(), player.getEyeY(), player.getZ());
		if (!Sandstorms.isSandstormAt(level, head)) {
			return;
		}
		RandomSource random = level.getRandom();
		float wind = (level.getGameTime() % 24000L) / 24000.0F * Mth.TWO_PI;
		double windX = Math.cos(wind) * 0.9;
		double windZ = Math.sin(wind) * 0.9;
		int count = Math.round(40 * level.getRainLevel(1.0F));
		for (int i = 0; i < count; i++) {
			double x = player.getX() + (random.nextDouble() - 0.5) * 28.0 - windX * 6.0;
			double y = player.getY() + random.nextDouble() * 6.0 - 1.0;
			double z = player.getZ() + (random.nextDouble() - 0.5) * 28.0 - windZ * 6.0;
			BlockPos pos = BlockPos.containing(x, y, z);
			if (level.canSeeSky(pos) && level.getBlockState(pos).isAir()) {
				level.addParticle(DDParticles.SAND_GUST, x, y, z, windX * (0.8 + random.nextDouble() * 0.6), (random.nextDouble() - 0.4) * 0.05,
					windZ * (0.8 + random.nextDouble() * 0.6));
			}
		}
	}
}
