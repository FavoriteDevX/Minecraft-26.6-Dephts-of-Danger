package dev.depthsofdanger.client;

import dev.depthsofdanger.DepthsOfDanger;
import dev.depthsofdanger.gameplay.Thirst;
import dev.depthsofdanger.gameplay.ThirstData;
import dev.depthsofdanger.registry.DDEffects;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudStatusBarHeightRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/**
 * The thirst bar: ten water droplets right above the hunger bar (air bubbles move up above it).
 * Like hunger, it empties from left to right, a half droplet is one point, it shakes when you
 * have no hydration left, and the droplets turn murky while you suffer heatstroke. Yellow
 * outlines show hydration (the thirst version of saturation).
 */
public final class ThirstHud {
	public static final Identifier ID = DepthsOfDanger.id("thirst_bar");
	private static final Identifier EMPTY = DepthsOfDanger.id("hud/thirst_empty");
	private static final Identifier HALF = DepthsOfDanger.id("hud/thirst_half");
	private static final Identifier FULL = DepthsOfDanger.id("hud/thirst_full");
	private static final Identifier HALF_HOT = DepthsOfDanger.id("hud/thirst_half_heatstroke");
	private static final Identifier FULL_HOT = DepthsOfDanger.id("hud/thirst_full_heatstroke");
	private static final Identifier HYDRATION = DepthsOfDanger.id("hud/thirst_hydration");
	private static final Identifier HYDRATION_HALF = DepthsOfDanger.id("hud/thirst_hydration_half");
	private static final RandomSource RANDOM = RandomSource.create();

	private ThirstHud() {}

	public static void init() {
		HudElementRegistry.attachElementAfter(VanillaHudElements.FOOD_BAR, ID, ThirstHud::extract);
		HudStatusBarHeightRegistry.addRight(ID, player -> visible(player) ? 10 : 0);
	}

	private static boolean visible(Player player) {
		Minecraft minecraft = Minecraft.getInstance();
		return minecraft.gameMode != null && minecraft.gameMode.canHurtPlayer() && player == minecraft.getCameraEntity()
			&& !(player.getVehicle() instanceof LivingEntity vehicle && vehicle.showVehicleHealth());
	}

	private static void extract(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
		Minecraft minecraft = Minecraft.getInstance();
		if (!(minecraft.getCameraEntity() instanceof Player player) || !visible(player)) {
			return;
		}
		ThirstData thirst = Thirst.get(player);
		int level = thirst.level();
		float hydration = thirst.hydration();
		boolean hot = player.hasEffect(DDEffects.HEATSTROKE);
		int right = graphics.guiWidth() / 2 + 91;
		int y = graphics.guiHeight() - HudStatusBarHeightRegistry.getHeight(ID);
		int ticks = player.tickCount;
		for (int i = 0; i < 10; i++) {
			int yo = y;
			if (hydration <= 0.0F && ticks % (level * 3 + 1) == 0) {
				yo += RANDOM.nextInt(3) - 1;
			}
			int x = right - i * 8 - 9;
			graphics.blitSprite(RenderPipelines.GUI_TEXTURED, EMPTY, x, yo, 9, 9);
			if (i * 2 + 1 < level) {
				graphics.blitSprite(RenderPipelines.GUI_TEXTURED, hot ? FULL_HOT : FULL, x, yo, 9, 9);
			} else if (i * 2 + 1 == level) {
				graphics.blitSprite(RenderPipelines.GUI_TEXTURED, hot ? HALF_HOT : HALF, x, yo, 9, 9);
			}
			float outline = hydration - i * 2;
			if (outline >= 2.0F) {
				graphics.blitSprite(RenderPipelines.GUI_TEXTURED, HYDRATION, x, yo, 9, 9);
			} else if (outline > 0.0F) {
				graphics.blitSprite(RenderPipelines.GUI_TEXTURED, HYDRATION_HALF, x, yo, 9, 9);
			}
		}
	}
}
