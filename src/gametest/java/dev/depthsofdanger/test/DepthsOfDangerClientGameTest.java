package dev.depthsofdanger.test;

import com.mojang.blaze3d.platform.InputConstants;
import dev.depthsofdanger.DepthsOfDanger;
import dev.depthsofdanger.block.GunpowderTrailBlock;
import dev.depthsofdanger.gameplay.AnimalsFightBack;
import dev.depthsofdanger.gameplay.CopperOxidation;
import dev.depthsofdanger.gameplay.Heat;
import dev.depthsofdanger.gameplay.Mirages;
import dev.depthsofdanger.gameplay.TamedCreepers;
import dev.depthsofdanger.gameplay.Thirst;
import dev.depthsofdanger.gameplay.ThirstData;
import dev.depthsofdanger.registry.DDAttachments;
import dev.depthsofdanger.registry.DDCreativeTab;
import dev.depthsofdanger.registry.DDItems;
import dev.depthsofdanger.world.TrappedVaultPiece;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.fabricmc.fabric.api.client.creativetab.v1.FabricCreativeModeInventoryScreen;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.CameraType;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.ChatVisiblity;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.entity.animal.cow.Cow;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * Test with the REAL client (window, rendering, textures, keyboard and mouse input).
 *
 * <p>Opens the game, creates a world and plays every feature of the update like a player would,
 * saving screenshots taken by the game itself to {@code build/depths-of-danger-screenshots/}.
 * Run with {@code ./gradlew runClientGameTest} (headless: {@code xvfb-run ./gradlew runClientGameTest}).
 */
public class DepthsOfDangerClientGameTest implements FabricClientGameTest {
	private static final int MOUSE_RIGHT = InputConstants.MOUSE_BUTTON_RIGHT;
	private static final int CHUNK_TIMEOUT = 12_000;

	private final List<String> failures = new ArrayList<>();
	private ClientGameTestContext context;
	private TestSingleplayerContext world;
	private TestServerContext server;
	private BlockPos stage;
	private BlockPos desert;

	@Override
	public void runTest(ClientGameTestContext context) {
		this.context = context;
		context.getInput().resizeWindow(1280, 720);
		context.waitTicks(20);
		context.runOnClient(minecraft -> {
			minecraft.options.renderDistance().set(6);
			minecraft.options.gamma().set(1.0);
			minecraft.options.languageCode = "en_us";
			minecraft.getLanguageManager().setSelected("en_us");
			minecraft.reloadResourcePacks();
		});
		context.waitTicks(5);
		context.waitFor(minecraft -> minecraft.gui.overlay() == null, 6000);
		context.waitTicks(20);
		scene("00_title_screen", () -> save("00_title_screen"));

		try (TestSingleplayerContext world = context.worldBuilder().setUseConsistentSettings(false).adjustSettings(s -> {
			s.setSeed("26062026");
			s.setGenerateStructures(false);
		}).create()) {
			this.world = world;
			this.server = world.getServer();
			world.getConnection().waitForChunksRender(CHUNK_TIMEOUT);
			for (String command : new String[]{"difficulty easy", "gamerule spawn_mobs false", "gamerule spawn_phantoms false",
				"gamerule advance_time false", "gamerule advance_weather false", "gamerule show_advancement_messages false",
				"gamerule fall_damage false", "gamerule mob_griefing false", "time set noon", "weather clear"}) {
				run(command);
			}
			context.runOnClient(minecraft -> minecraft.options.chatVisibility().set(ChatVisiblity.HIDDEN));
			this.stage = this.server.computeOnServer(s -> {
				ServerLevel level = s.overworld();
				BlockPos spawn = level.getRespawnData().pos();
				return level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, spawn);
			});
			this.desert = this.server.computeOnServer(s -> {
				ServerLevel level = s.overworld();
				// Ask the biome generator directly for the middle of a big desert (a 5x5 sample all desert), nearest first.
				var generator = level.getChunkSource().getGenerator();
				var resolver = generator.getBiomeSource().createUncachedResolver(level.getChunkSource().randomState());
				java.util.function.BiPredicate<Integer, Integer> desertAt = (x, z) -> resolver.getNoiseBiome(
					net.minecraft.core.QuartPos.fromBlock(x), net.minecraft.core.QuartPos.fromBlock(72), net.minecraft.core.QuartPos.fromBlock(z))
					.is(Biomes.DESERT);
				for (int r = 0; r <= 6000; r += 64) {
					for (int i = -r; i <= r; i += 64) {
						int[][] ring = {{i, -r}, {i, r}, {-r, i}, {r, i}};
						for (int[] p : ring) {
							int x = this.stage.getX() + p[0];
							int z = this.stage.getZ() + p[1];
							boolean deep = true;
							for (int ox = -64; ox <= 64 && deep; ox += 32) {
								for (int oz = -64; oz <= 64 && deep; oz += 32) {
									deep = desertAt.test(x + ox, z + oz);
								}
							}
							if (deep) {
								level.getChunk(x >> 4, z >> 4);
								BlockPos top = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, new BlockPos(x, 0, z));
								if (level.getFluidState(top).isEmpty() && level.getFluidState(top.below()).isEmpty()) {
									return top;
								}
							}
						}
					}
				}
				return this.stage;
			});
			DepthsOfDanger.LOGGER.info("[client-gametest] stage {} desert {}", this.stage, this.desert);
			// A flat grass clearing around spawn, so every scene has room and a clean background.
			BlockPos s0 = this.stage;
			run("fill " + (s0.getX() - 15) + " " + (s0.getY() - 2) + " " + (s0.getZ() - 15) + " " + (s0.getX() + 15) + " " + (s0.getY() - 2) + " "
				+ (s0.getZ() + 15) + " minecraft:dirt");
			run("fill " + (s0.getX() - 15) + " " + (s0.getY() - 1) + " " + (s0.getZ() - 15) + " " + (s0.getX() + 15) + " " + (s0.getY() - 1) + " "
				+ (s0.getZ() + 15) + " minecraft:grass_block");
			run("fill " + (s0.getX() - 15) + " " + s0.getY() + " " + (s0.getZ() - 15) + " " + (s0.getX() + 15) + " " + (s0.getY() + 14) + " "
				+ (s0.getZ() + 15) + " minecraft:air");

			teleport(this.stage, 0, 10);
			scene("01_inventory", this::inventory);
			scene("02_creative_tab", this::creativeTab);
			scene("03_thirst_bar", this::thirstBar);
			scene("04_sandstorm", this::sandstorm);
			scene("05_dust_goggles", this::dustGoggles);
			scene("06_heatstroke_mirage", this::heatstroke);
			scene("07_turtle_shell_guard", this::turtleShell);
			scene("08_sun_hat_oxidized_copper", this::sunHatAndCopper);
			scene("09_gunpowder_fuse", this::gunpowderFuse);
			scene("10_spike_trap", this::spikeTrap);
			scene("11_phantom_bomber", this::phantomBomber);
			scene("12_animals_fight_back", this::animalsFightBack);
			scene("13_mob_head_disguise", this::disguise);
			scene("14_tamed_creeper", this::tamedCreeper);
			scene("15_revolver", this::revolver);
			scene("16_assault_rifle", this::assaultRifle);
			scene("17_sniper_scope", this::sniperScope);
			scene("18_chicken_parachute", this::chickenParachute);
			scene("19_trapped_vault", this::trappedVault);
			scene("20_guns_third_person", this::gunsThirdPerson);
		}

		if (!this.failures.isEmpty()) {
			throw new AssertionError("Scenes that failed: " + this.failures);
		}
	}

	// ------------------------------------------------------------------ scenes

	private void inventory() {
		survival();
		for (Item item : DDItems.CREATIVE_ORDER) {
			run("give @a " + BuiltInRegistries.ITEM.getKey(item));
		}
		run("give @a minecraft:enchanted_book[stored_enchantments={\"depthsofdanger:parry\":2}]");
		run("give @a minecraft:enchanted_book[stored_enchantments={\"depthsofdanger:soulbound\":1}]");
		run("give @a minecraft:copper_chestplate[depthsofdanger:oxidation=3]");
		run("give @a minecraft:gunpowder 16");
		onPlayer(player -> Thirst.set(player, new ThirstData(14, 4.0F)));
		this.context.waitTicks(10);
		this.context.getInput().pressKey(options -> options.keyInventory);
		this.context.waitTicks(10);
		this.context.getInput().setCursorPos(8, 8);
		this.context.waitTicks(2);
		save("01_inventory");
		closeScreen();
	}

	private void creativeTab() {
		run("gamemode creative @a");
		this.context.waitTicks(10);
		this.context.runOnClient(minecraft -> minecraft.gui.setScreen(
			new CreativeModeInventoryScreen(minecraft.player, minecraft.player.connection.enabledFeatures(), false)));
		this.context.waitTicks(5);
		this.context.runOnClient(minecraft -> {
			if (minecraft.gui.screen() instanceof FabricCreativeModeInventoryScreen screen) {
				screen.setSelectedTab(DDCreativeTab.DEPTHS_OF_DANGER);
			}
		});
		this.context.getInput().setCursorPos(8, 8);
		this.context.waitTicks(10);
		save("02_creative_tab");
		closeScreen();
	}

	private void thirstBar() {
		survival();
		run("item replace entity @a hotbar.0 with minecraft:potion[potion_contents={potion:\"minecraft:water\"}]");
		run("item replace entity @a hotbar.1 with depthsofdanger:green_apple 6");
		run("item replace entity @a hotbar.2 with depthsofdanger:fried_egg 8");
		hotbar(0);
		teleport(this.stage, 30, 5);
		onPlayer(player -> {
			Thirst.set(player, new ThirstData(13, 3.0F));
			player.getFoodData().setFoodLevel(17);
		});
		this.context.waitTicks(20);
		save("03_thirst_bar");
	}

	private void sandstorm() {
		survival();
		teleport(this.desert, 45, 0);
		run("weather rain");
		this.context.waitTicks(100);
		save("04_sandstorm");
	}

	private void dustGoggles() {
		run("item replace entity @a armor.head with depthsofdanger:dust_goggles");
		this.context.waitTicks(80); // Sandblind wears off and the fog lifts
		hud(false);
		camera(CameraType.THIRD_PERSON_BACK);
		this.context.waitTicks(10);
		save("05_dust_goggles");
		camera(CameraType.FIRST_PERSON);
		hud(true);
		run("weather clear");
		this.context.waitTicks(60);
	}

	private void heatstroke() {
		survival();
		teleport(this.desert, 45, 8);
		onPlayer(player -> {
			player.setAttached(DDAttachments.HEAT, Heat.HEATSTROKE_AT + 20);
			Heat.update(player, true);
			Thirst.set(player, new ThirstData(7, 0.0F));
			ServerLevel level = player.level();
			double yaw = Math.toRadians(45.0);
			BlockPos spot = BlockPos.containing(player.getX() - Math.sin(yaw) * 7, player.getY(), player.getZ() + Math.cos(yaw) * 7);
			var mirage = Mirages.spawn(level, player, level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, spot), EntityTypes.HUSK);
			mirage.setNoAi(true);
			mirage.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, player.getEyePosition());
		});
		run("effect clear @a minecraft:nausea");
		this.context.waitTicks(30);
		run("effect clear @a minecraft:nausea");
		this.context.waitTicks(5);
		save("06_heatstroke_mirage");
		onPlayer(player -> {
			player.setAttached(DDAttachments.HEAT, 0);
			Heat.coolDown(player);
		});
		run("kill @e[type=minecraft:husk]");
	}

	private void turtleShell() {
		survival();
		teleport(this.stage, 0, 10);
		run("item replace entity @a armor.head with minecraft:turtle_helmet");
		run("item replace entity @a armor.chest with depthsofdanger:turtle_shell_chestplate");
		run("item replace entity @a armor.legs with depthsofdanger:turtle_shell_leggings");
		run("item replace entity @a armor.feet with depthsofdanger:turtle_shell_boots");
		camera(CameraType.THIRD_PERSON_FRONT);
		this.context.getInput().holdKey(options -> options.keyShift);
		this.context.waitTicks(20);
		save("07_turtle_shell_guard");
		this.context.getInput().releaseKey(options -> options.keyShift);
		camera(CameraType.FIRST_PERSON);
	}

	private void sunHatAndCopper() {
		survival();
		run("item replace entity @a armor.head with depthsofdanger:sun_hat");
		run("item replace entity @a armor.chest with minecraft:copper_chestplate");
		run("item replace entity @a armor.legs with minecraft:copper_leggings");
		run("item replace entity @a armor.feet with minecraft:copper_boots");
		onPlayer(player -> {
			CopperOxidation.setStage(player.getItemBySlot(EquipmentSlot.CHEST), 3);
			CopperOxidation.setStage(player.getItemBySlot(EquipmentSlot.LEGS), 2);
			CopperOxidation.setStage(player.getItemBySlot(EquipmentSlot.FEET), 1);
		});
		hud(false);
		camera(CameraType.THIRD_PERSON_FRONT);
		this.context.waitTicks(20);
		save("08_sun_hat_oxidized_copper");
		camera(CameraType.FIRST_PERSON);
		hud(true);
	}

	private void gunpowderFuse() {
		survival();
		BlockPos start = this.stage.offset(2, 0, 0);
		run("fill " + (start.getX()) + " " + (start.getY() - 1) + " " + (start.getZ() - 2) + " " + (start.getX() + 10) + " " + (start.getY() - 1)
			+ " " + (start.getZ() + 2) + " minecraft:stone");
		run("fill " + start.getX() + " " + start.getY() + " " + (start.getZ() - 2) + " " + (start.getX() + 10) + " " + (start.getY() + 3) + " "
			+ (start.getZ() + 2) + " minecraft:air");
		for (int i = 0; i < 8; i++) {
			setBlock(start.offset(i, 0, 0), "depthsofdanger:gunpowder_trail");
		}
		setBlock(start.offset(8, 0, 0), "minecraft:tnt");
		setBlock(start.offset(8, 1, 0), "minecraft:tnt");
		run("tp @a " + (start.getX() + 2) + " " + (start.getY() + 3) + " " + (start.getZ() + 5) + " facing " + (start.getX() + 5) + " " + start.getY() + " "
			+ start.getZ());
		this.world.getConnection().waitForChunksRender(CHUNK_TIMEOUT);
		this.context.waitTicks(20);
		this.server.runOnServer(s -> GunpowderTrailBlock.ignite(s.overworld(), start));
		this.context.waitTicks(10);
		save("09_gunpowder_fuse");
		this.context.waitTicks(20);
		run("kill @e[type=minecraft:tnt]");
		run("fill " + start.getX() + " " + start.getY() + " " + (start.getZ() - 2) + " " + (start.getX() + 10) + " " + (start.getY() + 3) + " "
			+ (start.getZ() + 2) + " minecraft:air");
	}

	private void spikeTrap() {
		survival();
		BlockPos dispenser = this.stage.offset(-6, 0, 2);
		run("fill " + (dispenser.getX() - 1) + " " + (dispenser.getY() - 1) + " " + (dispenser.getZ() - 1) + " " + (dispenser.getX() + 4) + " "
			+ (dispenser.getY() - 1) + " " + (dispenser.getZ() + 1) + " minecraft:polished_deepslate");
		run("fill " + (dispenser.getX() - 1) + " " + dispenser.getY() + " " + (dispenser.getZ() - 1) + " " + (dispenser.getX() + 4) + " "
			+ (dispenser.getY() + 3) + " " + (dispenser.getZ() + 1) + " minecraft:air");
		setBlock(dispenser, "minecraft:dispenser[facing=east]");
		run("item replace block " + xyz(dispenser) + " container.4 with minecraft:iron_spear");
		run("summon minecraft:husk " + (dispenser.getX() + 1.5) + " " + dispenser.getY() + " " + (dispenser.getZ() + 0.5)
			+ " {NoAI:1b,Rotation:[90f,0f],PersistenceRequired:1b}");
		run("tp @a " + (dispenser.getX() + 2.5) + " " + (dispenser.getY() + 1) + " " + (dispenser.getZ() + 4.5) + " facing "
			+ (dispenser.getX() + 1) + " " + (dispenser.getY() + 0.6) + " " + (dispenser.getZ() + 0.5));
		this.world.getConnection().waitForChunksRender(CHUNK_TIMEOUT);
		this.context.waitTicks(20);
		setBlock(dispenser.above(), "minecraft:redstone_block");
		this.context.waitTicks(6);
		save("10_spike_trap");
		run("kill @e[type=minecraft:husk]");
		setBlock(dispenser.above(), "minecraft:air");
		setBlock(dispenser, "minecraft:air");
	}

	private void phantomBomber() {
		survival();
		teleport(this.stage, 0, -32);
		run("time set 13800");
		BlockPos sky = this.stage.offset(0, 6, 5);
		run("summon minecraft:phantom " + xyz(sky) + " {NoAI:1b,Size:2,Rotation:[180f,0f],Passengers:[{id:\"minecraft:creeper\",NoAI:1b}]}");
		this.context.waitTicks(30);
		save("11_phantom_bomber");
		run("kill @e[type=minecraft:phantom]");
		run("kill @e[type=minecraft:creeper]");
		run("time set noon");
	}

	private void animalsFightBack() {
		survival();
		teleport(this.stage, 0, 15);
		BlockPos spot = this.stage.offset(0, 0, 7);
		run("summon minecraft:cow " + xyz(spot) + " {Rotation:[180f,0f]}");
		this.context.waitTicks(10);
		onPlayer(player -> {
			for (Cow cow : player.level().getEntitiesOfClass(Cow.class, player.getBoundingBox().inflate(12))) {
				AnimalsFightBack.enrage(cow, player);
			}
		});
		this.context.waitTicks(18);
		save("12_animals_fight_back");
		run("kill @e[type=minecraft:cow]");
	}

	private void disguise() {
		survival();
		teleport(this.stage, 0, 10);
		run("item replace entity @a armor.head with minecraft:zombie_head");
		for (int[] offset : new int[][]{{3, 4}, {-3, 4}, {0, 6}, {2, 7}}) {
			run("summon minecraft:husk " + xyz(this.stage.offset(offset[0], 0, offset[1])) + " {PersistenceRequired:1b,Rotation:[180f,0f]}");
		}
		hud(false);
		camera(CameraType.THIRD_PERSON_BACK);
		this.context.waitTicks(60);
		save("13_mob_head_disguise");
		boolean attacked = this.server.computeOnServer(s -> s.getPlayerList().getPlayers().getFirst().getHealth() < 20.0F);
		camera(CameraType.FIRST_PERSON);
		hud(true);
		run("kill @e[type=minecraft:husk]");
		if (attacked) {
			throw new IllegalStateException("Husks attacked a player wearing a zombie head");
		}
	}

	private void tamedCreeper() {
		survival();
		teleport(this.stage, 0, 20);
		run("item replace entity @a hotbar.0 with depthsofdanger:demolition_orders");
		run("item replace entity @a hotbar.1 with minecraft:gunpowder 16");
		hotbar(0);
		run("summon minecraft:creeper " + xyz(this.stage.offset(0, 0, 3)) + " {Rotation:[180f,0f]}");
		this.context.waitTicks(5);
		onPlayer(player -> {
			for (Creeper creeper : player.level().getEntitiesOfClass(Creeper.class, player.getBoundingBox().inflate(8))) {
				TamedCreepers.tame(creeper, player);
			}
		});
		this.context.waitTicks(4);
		save("14_tamed_creeper");
		run("kill @e[type=minecraft:creeper]");
	}

	private void gunRange(String gun) {
		survival();
		BlockPos spot = this.stage.offset(0, 0, 9);
		run("summon minecraft:husk " + xyz(spot) + " {NoAI:1b,Rotation:[180f,0f],PersistenceRequired:1b,"
			+ "active_effects:[{id:\"minecraft:resistance\",duration:-1,amplifier:4,show_particles:0b}]}");
		run("item replace entity @a hotbar.0 with depthsofdanger:" + gun + "[depthsofdanger:loaded_ammo=30]");
		run("give @a depthsofdanger:bullet 64");
		hotbar(0);
		run("tp @a " + this.stage.getX() + ".5 " + this.stage.getY() + " " + this.stage.getZ() + ".5 facing " + spot.getX() + ".5 " + (spot.getY() + 1.2) + " "
			+ spot.getZ() + ".5");
		this.world.getConnection().waitForChunksRender(CHUNK_TIMEOUT);
		this.context.waitTicks(15);
	}

	private void revolver() {
		gunRange("revolver");
		this.context.getInput().pressMouse(MOUSE_RIGHT);
		this.context.waitTicks(2);
		save("15_revolver");
		run("kill @e[type=minecraft:husk]");
	}

	private void assaultRifle() {
		gunRange("assault_rifle");
		this.context.getInput().holdMouse(MOUSE_RIGHT);
		this.context.waitTicks(10);
		save("16_assault_rifle");
		this.context.getInput().releaseMouse(MOUSE_RIGHT);
		run("kill @e[type=minecraft:husk]");
	}

	private void sniperScope() {
		gunRange("sniper_rifle");
		this.context.getInput().holdKey(options -> options.keyShift);
		this.context.waitTicks(15);
		save("17_sniper_scope");
		this.context.getInput().releaseKey(options -> options.keyShift);
		run("kill @e[type=minecraft:husk]");
	}

	private void gunsThirdPerson() {
		survival();
		teleport(this.stage, 200, 5);
		run("item replace entity @a weapon.mainhand with depthsofdanger:assault_rifle[depthsofdanger:loaded_ammo=30]");
		run("item replace entity @a weapon.offhand with depthsofdanger:revolver[depthsofdanger:loaded_ammo=6]");
		run("item replace entity @a armor.head with depthsofdanger:dust_goggles");
		hud(false);
		camera(CameraType.THIRD_PERSON_FRONT);
		this.context.waitTicks(15);
		save("20_guns_third_person");
		camera(CameraType.FIRST_PERSON);
		hud(true);
	}

	private void chickenParachute() {
		survival();
		teleport(this.stage, 0, 10);
		BlockPos high = this.stage.above(24);
		run("tp @a " + high.getX() + ".5 " + high.getY() + " " + high.getZ() + ".5 0 10");
		onPlayer(player -> {
			for (int i = 0; i < 4; i++) {
				Chicken chicken = EntityTypes.CHICKEN.create(player.level(), net.minecraft.world.entity.EntitySpawnReason.COMMAND);
				chicken.snapTo(player.getX() + (i % 2 == 0 ? -1.2 : 1.2), player.getY() + 2.0 + i * 0.4, player.getZ() + 0.8 + (i / 2) * 1.2, 0.0F, 0.0F);
				player.level().addFreshEntity(chicken);
				chicken.setLeashedTo(player, true);
			}
		});
		hud(false);
		camera(CameraType.THIRD_PERSON_BACK);
		this.context.waitTicks(18);
		save("18_chicken_parachute");
		camera(CameraType.FIRST_PERSON);
		hud(true);
		run("kill @e[type=minecraft:chicken]");
	}

	private void trappedVault() {
		hud(false);
		run("gamemode spectator @a");
		BlockPos[] view = this.server.computeOnServer(s -> {
			ServerLevel level = s.overworld();
			BlockPos start = this.stage.offset(40, -26, 0);
			TrappedVaultPiece piece = new TrappedVaultPiece(net.minecraft.util.RandomSource.create(7), start);
			var box = piece.getBoundingBox();
			for (int cx = box.minX() >> 4; cx <= box.maxX() >> 4; cx++) {
				for (int cz = box.minZ() >> 4; cz <= box.maxZ() >> 4; cz++) {
					level.getChunk(cx, cz);
				}
			}
			piece.postProcess(level, level.structureManager(), level.getChunkSource().getGenerator(), level.getRandom(), box,
				net.minecraft.world.level.ChunkPos.containing(start), start);
			return new BlockPos[]{piece.worldPos(TrappedVaultPiece.CENTER, 3, 12), piece.worldPos(TrappedVaultPiece.CENTER, 1, TrappedVaultPiece.CHEST_Z)};
		});
		run("tp @a " + view[0].getX() + ".5 " + view[0].getY() + " " + view[0].getZ() + ".5 facing " + view[1].getX() + ".5 " + view[1].getY() + " "
			+ view[1].getZ() + ".5");
		this.world.getConnection().waitForChunksRender(CHUNK_TIMEOUT);
		this.context.waitTicks(60);
		save("19_trapped_vault");
		hud(true);
		run("gamemode survival @a");
	}

	// ------------------------------------------------------------------ utilities

	private interface Scene {
		void run() throws Exception;
	}

	private static final String ONLY = System.getenv().getOrDefault("DOD_SCENES", "");

	private void scene(String name, Scene scene) {
		if (!ONLY.isBlank() && !name.startsWith("00") && java.util.Arrays.stream(ONLY.split(",")).noneMatch(name::startsWith)) {
			return;
		}
		closeScreen();
		try {
			scene.run();
		} catch (Throwable t) {
			DepthsOfDanger.LOGGER.error("[client-gametest] scene {} failed", name, t);
			this.failures.add(name + ": " + t.getMessage());
			this.context.runOnClient(minecraft -> {
				if (minecraft.gui.screen() != null) {
					minecraft.gui.setScreen(null);
				}
			});
		}
		boolean dead = this.context.computeOnClient(minecraft -> minecraft.player != null && minecraft.player.isDeadOrDying());
		if (dead) {
			this.failures.add(name + ": the player died");
			this.context.runOnClient(minecraft -> minecraft.player.respawn());
			this.context.waitTicks(20);
		}
	}

	private void survival() {
		run("gamemode survival @a");
		run("clear @a");
		run("effect clear @a");
		run("effect give @a minecraft:regeneration infinite 4 true");
		run("kill @e[type=minecraft:item]");
		run("kill @e[type=minecraft:experience_orb]");
		this.context.waitTicks(40); // let death puffs and leftover particles settle
		this.context.runOnClient(minecraft -> minecraft.gui.hud.setOverlayMessage(net.minecraft.network.chat.Component.empty(), false));
		onPlayer(player -> {
			player.setHealth(player.getMaxHealth());
			player.setAirSupply(player.getMaxAirSupply());
			player.clearFire();
			Thirst.set(player, ThirstData.FULL);
		});
	}

	private void onPlayer(Consumer<ServerPlayer> action) {
		this.server.runOnServer(s -> action.accept(s.getPlayerList().getPlayers().getFirst()));
	}

	private void closeScreen() {
		this.context.runOnClient(minecraft -> {
			if (minecraft.gui.screen() != null) {
				minecraft.gui.setScreen(null);
			}
		});
		this.context.waitTicks(3);
	}

	private void run(String command) {
		this.server.runCommand(command);
	}

	private static String xyz(BlockPos pos) {
		return pos.getX() + " " + pos.getY() + " " + pos.getZ();
	}

	private void setBlock(BlockPos pos, String block) {
		run("setblock " + xyz(pos) + " " + block);
	}

	private void hotbar(int slot) {
		this.context.getInput().pressKey(options -> options.keyHotbarSlots[slot]);
		this.context.waitTicks(2);
	}

	private void hud(boolean visible) {
		this.context.runOnClient(minecraft -> {
			if (minecraft.gui.hud.isHidden() == visible) {
				minecraft.gui.hud.toggle();
			}
		});
	}

	private void camera(CameraType type) {
		this.context.runOnClient(minecraft -> minecraft.options.setCameraType(type));
	}

	private void teleport(BlockPos pos, float yaw, float pitch) {
		run("tp @a " + pos.getX() + ".5 " + pos.getY() + " " + pos.getZ() + ".5 " + yaw + " " + pitch);
		this.world.getConnection().waitForChunksRender(CHUNK_TIMEOUT);
	}

	private void save(String name) {
		this.context.runOnClient(minecraft -> minecraft.gui.toastManager().clear());
		this.context.waitTicks(1);
		Path shot = this.context.takeScreenshot(name);
		try {
			Path out = Path.of("build/depths-of-danger-screenshots").toAbsolutePath();
			Files.createDirectories(out);
			Files.copy(shot, out.resolve(name + ".png"), StandardCopyOption.REPLACE_EXISTING);
			DepthsOfDanger.LOGGER.info("[client-gametest] screenshot {} -> {}", name, out.resolve(name + ".png"));
		} catch (Exception e) {
			DepthsOfDanger.LOGGER.warn("[client-gametest] could not copy {}: {}", shot, e.toString());
		}
	}
}
