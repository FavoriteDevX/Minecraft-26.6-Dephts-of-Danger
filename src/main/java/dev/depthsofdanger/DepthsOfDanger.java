package dev.depthsofdanger;

import dev.depthsofdanger.gameplay.AnimalsFightBack;
import dev.depthsofdanger.gameplay.AnvilRepair;
import dev.depthsofdanger.gameplay.CopperOxidation;
import dev.depthsofdanger.gameplay.Drinks;
import dev.depthsofdanger.gameplay.GunpowderFuses;
import dev.depthsofdanger.gameplay.Heat;
import dev.depthsofdanger.gameplay.Loot;
import dev.depthsofdanger.gameplay.Mirages;
import dev.depthsofdanger.gameplay.PlayerTickHandler;
import dev.depthsofdanger.gameplay.QuickSnacks;
import dev.depthsofdanger.gameplay.SlimeBalls;
import dev.depthsofdanger.gameplay.Soulbound;
import dev.depthsofdanger.gameplay.SpikeTraps;
import dev.depthsofdanger.gameplay.TamedCreepers;
import dev.depthsofdanger.network.DDNetworking;
import dev.depthsofdanger.registry.DDAttachments;
import dev.depthsofdanger.registry.DDBlocks;
import dev.depthsofdanger.registry.DDComponents;
import dev.depthsofdanger.registry.DDCreativeTab;
import dev.depthsofdanger.registry.DDEffects;
import dev.depthsofdanger.registry.DDItems;
import dev.depthsofdanger.registry.DDParticles;
import dev.depthsofdanger.registry.DDSounds;
import dev.depthsofdanger.registry.DDWorldgen;
import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Depths of Danger — the survival &amp; challenge update.
 *
 * <p>Common entry point (server and client). Order matters: components, attachments,
 * effects and particles before blocks, blocks before items, items before the creative
 * tab, and gameplay hooks last (they reference everything above).
 */
public final class DepthsOfDanger implements ModInitializer {
	public static final String MOD_ID = "depthsofdanger";
	public static final Logger LOGGER = LoggerFactory.getLogger("Depths of Danger");

	@Override
	public void onInitialize() {
		DDComponents.init();
		DDAttachments.init();
		DDSounds.init();
		DDEffects.init();
		DDParticles.init();
		DDBlocks.init();
		DDItems.init();
		DDCreativeTab.init();
		DDWorldgen.init();
		DDNetworking.init();

		PlayerTickHandler.init();
		Drinks.init();
		Heat.init();
		Mirages.init();
		AnimalsFightBack.init();
		TamedCreepers.init();
		SpikeTraps.init();
		GunpowderFuses.init();
		AnvilRepair.init();
		SlimeBalls.init();
		CopperOxidation.init();
		Soulbound.init();
		QuickSnacks.init();
		Loot.init();
		LOGGER.info("Depths of Danger loaded: the world fights back.");
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
