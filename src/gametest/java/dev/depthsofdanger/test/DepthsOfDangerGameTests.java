package dev.depthsofdanger.test;

import dev.depthsofdanger.DepthsOfDanger;
import dev.depthsofdanger.block.GunpowderTrailBlock;
import dev.depthsofdanger.gameplay.Allergies;
import dev.depthsofdanger.gameplay.AnimalsFightBack;
import dev.depthsofdanger.gameplay.AnvilRepair;
import dev.depthsofdanger.gameplay.ChickenParachute;
import dev.depthsofdanger.gameplay.CopperOxidation;
import dev.depthsofdanger.gameplay.Disguises;
import dev.depthsofdanger.gameplay.Drinks;
import dev.depthsofdanger.gameplay.GunpowderFuses;
import dev.depthsofdanger.gameplay.Hazards;
import dev.depthsofdanger.gameplay.Heat;
import dev.depthsofdanger.gameplay.Mirages;
import dev.depthsofdanger.gameplay.Parry;
import dev.depthsofdanger.gameplay.PhantomBombers;
import dev.depthsofdanger.gameplay.QuickSnacks;
import dev.depthsofdanger.gameplay.Sandstorms;
import dev.depthsofdanger.gameplay.Soulbound;
import dev.depthsofdanger.gameplay.SpikeTraps;
import dev.depthsofdanger.gameplay.TamedCreepers;
import dev.depthsofdanger.gameplay.Thirst;
import dev.depthsofdanger.gameplay.ThirstData;
import dev.depthsofdanger.gameplay.TurtleShell;
import dev.depthsofdanger.item.GunItem;
import dev.depthsofdanger.registry.DDAttachments;
import dev.depthsofdanger.registry.DDBlocks;
import dev.depthsofdanger.registry.DDComponents;
import dev.depthsofdanger.registry.DDEffects;
import dev.depthsofdanger.registry.DDEnchantments;
import dev.depthsofdanger.registry.DDItems;
import dev.depthsofdanger.registry.DDSounds;
import dev.depthsofdanger.world.TrappedVaultPiece;
import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.entity.animal.cow.Cow;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.projectile.throwableitemprojectile.Snowball;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.entity.DispenserBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Tests that run inside a real Minecraft server ({@code ./gradlew runGameTest}). Each one checks a
 * promise made in the README: if one fails, the build fails.
 */
public class DepthsOfDangerGameTests {
	private static ServerPlayer player(GameTestHelper helper, BlockPos relative) {
		ServerPlayer player = helper.makeMockServerPlayerInLevel();
		player.setGameMode(GameType.SURVIVAL);
		// Mock players never send "client loaded", which keeps them invulnerable: do it for them.
		player.connection.handleAcceptPlayerLoad(new net.minecraft.network.protocol.game.ServerboundPlayerLoadedPacket());
		Vec3 pos = Vec3.atBottomCenterOf(helper.absolutePos(relative));
		player.snapTo(pos.x, pos.y, pos.z);
		return player;
	}

	private static void done(GameTestHelper helper, ServerPlayer... players) {
		for (ServerPlayer player : players) {
			helper.getLevel().getServer().getPlayerList().remove(player);
		}
		helper.succeed();
	}

	private static void floor(GameTestHelper helper, int size) {
		for (int x = 0; x < size; x++) {
			for (int z = 0; z < size; z++) {
				helper.setBlock(new BlockPos(x, 0, z), Blocks.STONE);
			}
		}
	}

	// ------------------------------------------------------------------ registries

	@GameTest
	public void registriesContainTheUpdate(GameTestHelper helper) {
		var access = helper.getLevel().registryAccess();
		helper.assertTrue(access.lookupOrThrow(Registries.ENCHANTMENT).get(DDEnchantments.PARRY).isPresent(), "Parry enchantment missing");
		helper.assertTrue(access.lookupOrThrow(Registries.ENCHANTMENT).get(DDEnchantments.SOULBOUND).isPresent(), "Soulbound enchantment missing");
		for (String id : List.of("stonecutter", "spike_trap", "heatstroke", "dehydration", "bullet")) {
			helper.assertTrue(access.lookupOrThrow(Registries.DAMAGE_TYPE).get(ResourceKey.create(Registries.DAMAGE_TYPE, DepthsOfDanger.id(id))).isPresent(),
				"Damage type missing: " + id);
		}
		helper.assertTrue(access.lookupOrThrow(Registries.STRUCTURE).get(ResourceKey.create(Registries.STRUCTURE, DepthsOfDanger.id("trapped_vault"))).isPresent(),
			"Trapped Vault structure missing");
		helper.assertTrue(DDItems.CREATIVE_ORDER.size() >= 13, "Every new item is registered");
		helper.succeed();
	}

	// ------------------------------------------------------------------ thirst, heat, storms

	@GameTest
	public void thirstDrainsWithExertionAndDrinksRefillIt(GameTestHelper helper) {
		ServerPlayer player = player(helper, new BlockPos(1, 1, 1));
		Thirst.set(player, new ThirstData(8, 1.0F));
		Thirst.addExhaustion(player, Thirst.EXHAUSTION_PER_POINT * 3);
		helper.assertTrue(Thirst.get(player).hydration() == 0.0F && Thirst.get(player).level() == 6,
			"Exhaustion drains hydration first, then thirst (got " + Thirst.get(player) + ")");
		helper.assertTrue(!Thirst.canSprint(player), "At 3 droplets you cannot sprint");
		ItemStack water = PotionContents.createItemStack(Items.POTION, Potions.WATER);
		Drinks.beforeFinish(player, water);
		helper.assertTrue(Thirst.get(player).level() == 12, "A water bottle gives 6 thirst (got " + Thirst.get(player) + ")");
		helper.assertTrue(Thirst.canSprint(player), "Enough water to sprint again");
		player.causeFoodExhaustion(Thirst.EXHAUSTION_PER_POINT * 4);
		helper.assertTrue(Thirst.get(player).level() < 12, "Hunger exhaustion also makes you thirsty");
		done(helper, player);
	}

	@GameTest
	public void heatBuildsIntoHeatstrokeAndWaterCoolsIt(GameTestHelper helper) {
		ServerPlayer player = player(helper, new BlockPos(1, 1, 1));
		for (int second = 0; second < Heat.OVERHEATING_AT; second++) {
			Heat.update(player, true);
		}
		helper.assertTrue(player.hasEffect(DDEffects.HEATSTROKE) && player.getEffect(DDEffects.HEATSTROKE).getAmplifier() == 0,
			"Two minutes in the sun: Overheating");
		for (int second = Heat.OVERHEATING_AT; second < Heat.HEATSTROKE_AT; second++) {
			Heat.update(player, true);
		}
		helper.assertTrue(player.getEffect(DDEffects.HEATSTROKE).getAmplifier() == 1, "Four minutes in the sun: Heatstroke");
		Drinks.beforeFinish(player, PotionContents.createItemStack(Items.POTION, Potions.WATER));
		helper.assertTrue(Heat.get(player) == 0 && !player.hasEffect(DDEffects.HEATSTROKE), "A water bottle cools you down");
		player.setItemSlot(EquipmentSlot.HEAD, new ItemStack(DDItems.SUN_HAT));
		helper.assertTrue(Heat.wearsSunHat(player), "The Sun Hat counts as protection");
		done(helper, player);
	}

	@GameTest
	public void miragesDealNoDamageAndVanish(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		floor(helper, 6);
		ServerPlayer player = player(helper, new BlockPos(1, 1, 1));
		var mirage = Mirages.spawn(level, player, helper.absolutePos(new BlockPos(4, 1, 4)), EntityTypes.HUSK);
		float health = player.getHealth();
		boolean hurt = player.hurtServer(level, level.damageSources().mobAttack(mirage), 6.0F);
		helper.assertTrue(!hurt && player.getHealth() == health, "A mirage cannot hurt you (hurt=" + hurt + ")");
		helper.assertTrue(mirage.isRemoved(), "A mirage that attacks vanishes");
		var second = Mirages.spawn(level, player, helper.absolutePos(new BlockPos(4, 1, 4)), EntityTypes.ZOMBIE);
		second.hurtServer(level, level.damageSources().playerAttack(player), 1.0F);
		helper.assertTrue(second.isRemoved(), "Hitting a mirage makes it vanish");
		done(helper, player);
	}

	@GameTest
	public void sandstormsBlindUnlessYouWearGoggles(GameTestHelper helper) {
		ServerPlayer player = player(helper, new BlockPos(1, 1, 1));
		Sandstorms.apply(player, true);
		helper.assertTrue(player.hasEffect(DDEffects.SANDBLIND), "No goggles: Sandblind");
		helper.assertTrue(player.getAttributeValue(Attributes.MOVEMENT_SPEED) < 0.1, "Sandblind slows you down");
		player.removeEffect(DDEffects.SANDBLIND);
		player.setItemSlot(EquipmentSlot.HEAD, new ItemStack(DDItems.DUST_GOGGLES));
		Sandstorms.apply(player, true);
		helper.assertTrue(!player.hasEffect(DDEffects.SANDBLIND), "Dust Goggles keep your eyes clear");
		done(helper, player);
	}

	@GameTest
	public void milkBeforeBedMakesYouCalm(GameTestHelper helper) {
		ServerPlayer player = player(helper, new BlockPos(1, 1, 1));
		Drinks.afterFinish(player, new ItemStack(Items.MILK_BUCKET));
		helper.assertTrue(player.hasEffect(DDEffects.CALM), "Milk leaves you Calm (sleep with monsters nearby)");
		done(helper, player);
	}

	@GameTest
	public void pollenTriggersAllergiesAndHoneyCuresThem(GameTestHelper helper) {
		ServerPlayer player = player(helper, new BlockPos(1, 1, 1));
		Allergies.trigger(player);
		helper.assertTrue(player.hasEffect(DDEffects.ALLERGIES), "Allergies applied");
		Allergies.sneeze(helper.getLevel(), player);
		Drinks.beforeFinish(player, new ItemStack(Items.HONEY_BOTTLE));
		helper.assertTrue(!player.hasEffect(DDEffects.ALLERGIES), "Honey clears allergies");
		done(helper, player);
	}

	// ------------------------------------------------------------------ hazards

	@GameTest
	public void stonecuttersCutUnlessYouSneak(GameTestHelper helper) {
		floor(helper, 4);
		helper.setBlock(new BlockPos(1, 1, 1), Blocks.STONECUTTER);
		Zombie zombie = helper.spawn(EntityTypes.ZOMBIE, new BlockPos(1, 2, 1));
		zombie.setNoAi(true);
		BlockPos cutter = helper.absolutePos(new BlockPos(1, 1, 1));
		BlockState state = helper.getLevel().getBlockState(cutter);
		state.getBlock().stepOn(helper.getLevel(), cutter, state, zombie);
		helper.assertTrue(zombie.getHealth() < zombie.getMaxHealth(), "Walking on a stonecutter hurts");
		ServerPlayer player = player(helper, new BlockPos(2, 1, 2));
		player.setShiftKeyDown(true);
		float health = player.getHealth();
		Hazards.stonecutterStep(helper.getLevel(), player);
		helper.assertTrue(player.getHealth() == health, "Sneaking over it is safe");
		zombie.discard();
		done(helper, player);
	}

	@GameTest
	public void featherFallingDoesNotTrampleCrops(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		helper.setBlock(new BlockPos(1, 1, 1), Blocks.FARMLAND);
		BlockPos farmland = helper.absolutePos(new BlockPos(1, 1, 1));
		ServerPlayer player = player(helper, new BlockPos(1, 2, 1));
		ItemStack boots = new ItemStack(Items.IRON_BOOTS);
		boots.enchant(level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.FEATHER_FALLING), 1);
		player.setItemSlot(EquipmentSlot.FEET, boots);
		level.getBlockState(farmland).getBlock().fallOn(level, level.getBlockState(farmland), farmland, player, 10.0);
		helper.assertTrue(level.getBlockState(farmland).is(Blocks.FARMLAND), "Feather Falling keeps the farmland");
		player.setItemSlot(EquipmentSlot.FEET, ItemStack.EMPTY);
		level.getBlockState(farmland).getBlock().fallOn(level, level.getBlockState(farmland), farmland, player, 10.0);
		helper.assertTrue(level.getBlockState(farmland).is(Blocks.DIRT), "Without it, the crops get trampled");
		done(helper, player);
	}

	@GameTest(maxTicks = 200)
	public void animalsFightBack(GameTestHelper helper) {
		floor(helper, 6);
		ServerPlayer player = player(helper, new BlockPos(1, 1, 1));
		Cow cow = helper.spawn(EntityTypes.COW, new BlockPos(3, 1, 3));
		AnimalsFightBack.enrage(cow, player);
		float health = player.getHealth();
		helper.succeedWhen(() -> {
			helper.assertTrue(player.getHealth() < health, "The enraged cow should headbutt the player");
			cow.discard();
			helper.getLevel().getServer().getPlayerList().remove(player);
		});
	}

	@GameTest
	public void phantomBombersDropTheirCreeper(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		ServerPlayer player = player(helper, new BlockPos(2, 1, 2));
		Phantom phantom = EntityTypes.PHANTOM.create(level, EntitySpawnReason.COMMAND);
		phantom.snapTo(player.getX(), player.getY() + 8, player.getZ());
		phantom.setNoAi(true);
		Creeper creeper = PhantomBombers.arm(phantom, level);
		level.addFreshEntityWithPassengers(phantom);
		helper.assertTrue(creeper.getVehicle() == phantom, "The phantom carries a creeper");
		// (Mock players count as creative, so mobs refuse to target them: check the drop rule directly.)
		helper.assertTrue(PhantomBombers.shouldDrop(phantom, player), "The phantom is right above its target");
		PhantomBombers.drop(phantom, creeper, level);
		helper.assertTrue(creeper.getVehicle() == null && creeper.isIgnited(), "Over its target it drops the creeper, already hissing");
		creeper.discard();
		phantom.discard();
		done(helper, player);
	}

	// ------------------------------------------------------------------ traps

	@GameTest(maxTicks = 100)
	public void gunpowderFuseBurnsAlongAndPrimesTnt(GameTestHelper helper) {
		floor(helper, 8);
		for (int x = 1; x <= 4; x++) {
			helper.setBlock(new BlockPos(x, 1, 1), DDBlocks.GUNPOWDER_TRAIL);
		}
		helper.setBlock(new BlockPos(5, 1, 1), Blocks.TNT);
		BlockState trail = helper.getBlockState(new BlockPos(2, 1, 1));
		helper.assertTrue(trail.getValue(GunpowderTrailBlock.EAST) && trail.getValue(GunpowderTrailBlock.WEST), "Trails connect to each other");
		GunpowderTrailBlock.ignite(helper.getLevel(), helper.absolutePos(new BlockPos(1, 1, 1)));
		helper.succeedWhen(() -> {
			List<PrimedTnt> primed = helper.getLevel().getEntitiesOfClass(PrimedTnt.class, new AABB(helper.absolutePos(new BlockPos(5, 1, 1))).inflate(2));
			helper.assertTrue(!primed.isEmpty(), "The flame reaches the TNT and primes it");
			helper.assertTrue(helper.getBlockState(new BlockPos(3, 1, 1)).isAir(), "The trail burns away");
			primed.forEach(PrimedTnt::discard);
		});
	}

	@GameTest(maxTicks = 60)
	public void redstoneLightsTheFuse(GameTestHelper helper) {
		floor(helper, 4);
		helper.setBlock(new BlockPos(1, 1, 1), DDBlocks.GUNPOWDER_TRAIL);
		helper.setBlock(new BlockPos(1, 1, 2), Blocks.REDSTONE_BLOCK);
		helper.succeedWhen(() -> helper.assertTrue(helper.getBlockState(new BlockPos(1, 1, 1)).isAir(), "A redstone signal lights the trail"));
	}

	@GameTest
	public void gunpowderCanBePoured(GameTestHelper helper) {
		floor(helper, 4);
		ServerPlayer player = player(helper, new BlockPos(2, 1, 2));
		player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.GUNPOWDER, 3));
		BlockPos ground = helper.absolutePos(new BlockPos(1, 0, 1));
		var context = new UseOnContext(player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(ground).add(0, 0.5, 0), Direction.UP, ground, false));
		Items.GUNPOWDER.useOn(context);
		helper.assertTrue(helper.getBlockState(new BlockPos(1, 1, 1)).is(DDBlocks.GUNPOWDER_TRAIL), "Using gunpowder on the ground pours a trail");
		helper.assertTrue(player.getMainHandItem().getCount() == 2, "One gunpowder is used");
		done(helper, player);
	}

	@GameTest(maxTicks = 60)
	public void spearsInDispensersStab(GameTestHelper helper) {
		floor(helper, 6);
		helper.setBlock(new BlockPos(1, 1, 1), Blocks.DISPENSER.defaultBlockState().setValue(DispenserBlock.FACING, Direction.EAST));
		DispenserBlockEntity dispenser = (DispenserBlockEntity) helper.getBlockEntity(new BlockPos(1, 1, 1), DispenserBlockEntity.class);
		dispenser.setItem(0, new ItemStack(Items.IRON_SPEAR));
		Zombie zombie = helper.spawn(EntityTypes.ZOMBIE, new BlockPos(2, 1, 1));
		zombie.setNoAi(true);
		helper.assertTrue(SpikeTraps.damageOf(new ItemStack(Items.IRON_SPEAR)) > 1.0F, "Spears have melee damage");
		helper.setBlock(new BlockPos(1, 2, 1), Blocks.REDSTONE_BLOCK);
		helper.succeedWhen(() -> {
			helper.assertTrue(zombie.getHealth() < zombie.getMaxHealth(), "The spear stabs whatever is in front");
			helper.assertTrue(dispenser.getItem(0).is(Items.IRON_SPEAR), "The spear stays in the dispenser");
			helper.assertTrue(dispenser.getItem(0).getDamageValue() > 0, "Each stab costs durability");
			zombie.discard();
		});
	}

	@GameTest(padding = 24, maxTicks = 100)
	public void trappedVaultBuildsItsTraps(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		BlockPos start = helper.absolutePos(new BlockPos(0, 1, 0));
		TrappedVaultPiece piece = new TrappedVaultPiece(level.getRandom(), start);
		piece.postProcess(level, level.structureManager(), level.getChunkSource().getGenerator(), level.getRandom(), piece.getBoundingBox(),
			net.minecraft.world.level.ChunkPos.containing(start), start);
		helper.assertTrue(level.getBlockState(piece.worldPos(TrappedVaultPiece.CENTER, 1, TrappedVaultPiece.CHEST_Z)).is(Blocks.CHEST), "Treasure chest on the dais");
		helper.assertTrue(level.getBlockState(piece.worldPos(TrappedVaultPiece.CENTER - 1, 1, TrappedVaultPiece.CORRIDOR_PLATES[0])).is(Blocks.DISPENSER),
			"Spike-trap dispensers line the corridor");
		helper.assertTrue(level.getBlockEntity(piece.worldPos(TrappedVaultPiece.CENTER - 1, 1, TrappedVaultPiece.CORRIDOR_PLATES[0])) instanceof DispenserBlockEntity d
			&& !d.isEmpty(), "Each dispenser holds a spear");
		helper.assertTrue(level.getBlockState(piece.worldPos(1, 1, TrappedVaultPiece.FUSE_Z)).is(DDBlocks.GUNPOWDER_TRAIL), "A fuse runs to the walls");
		helper.assertTrue(level.getBlockState(piece.worldPos(0, 1, TrappedVaultPiece.FUSE_Z)).is(Blocks.TNT), "TNT hides in the walls");
		helper.succeed();
	}

	// ------------------------------------------------------------------ gear

	@GameTest
	public void turtleShellGuardsWhenCrouching(GameTestHelper helper) {
		ServerPlayer player = player(helper, new BlockPos(1, 1, 1));
		player.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.TURTLE_HELMET));
		player.setItemSlot(EquipmentSlot.CHEST, new ItemStack(DDItems.TURTLE_SHELL_CHESTPLATE));
		player.setItemSlot(EquipmentSlot.LEGS, new ItemStack(DDItems.TURTLE_SHELL_LEGGINGS));
		player.setItemSlot(EquipmentSlot.FEET, new ItemStack(DDItems.TURTLE_SHELL_BOOTS));
		helper.assertTrue(TurtleShell.hasFullSet(player), "Full turtle set");
		double swim = 0.0;
		for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
			swim += player.getItemBySlot(slot).getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, net.minecraft.world.item.component.ItemAttributeModifiers.EMPTY)
				.compute(Attributes.WATER_MOVEMENT_EFFICIENCY, 0.0, slot);
		}
		helper.assertTrue(swim >= 0.49, "The shell pieces swim faster (+" + swim + ")");
		player.setShiftKeyDown(true);
		TurtleShell.tick(player);
		helper.assertTrue(player.hasEffect(MobEffects.RESISTANCE) && player.getEffect(MobEffects.RESISTANCE).getAmplifier() == 2, "Shell Guard: Resistance III");
		done(helper, player);
	}

	@GameTest
	public void chickensMakeAParachute(GameTestHelper helper) {
		ServerPlayer player = player(helper, new BlockPos(2, 5, 2));
		for (int i = 0; i < ChickenParachute.CHICKENS_NEEDED; i++) {
			Chicken chicken = helper.spawn(EntityTypes.CHICKEN, new BlockPos(1 + i % 2, 4, 1 + i / 2));
			chicken.setLeashedTo(player, true);
		}
		player.setOnGround(false);
		ChickenParachute.tick(player);
		helper.assertTrue(player.hasEffect(MobEffects.SLOW_FALLING), "Four leashed chickens slow your fall");
		ChickenParachute.leashedChickens(player).forEach(Chicken::discard);
		done(helper, player);
	}

	@GameTest
	public void mobHeadsAreDisguises(GameTestHelper helper) {
		floor(helper, 6);
		ServerPlayer player = player(helper, new BlockPos(1, 1, 1));
		Zombie zombie = helper.spawn(EntityTypes.ZOMBIE, new BlockPos(4, 1, 4));
		helper.assertTrue(!Disguises.fools(zombie, player), "Bare-headed players are prey");
		player.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.ZOMBIE_HEAD));
		helper.assertTrue(Disguises.fools(zombie, player), "A zombie head fools zombies");
		zombie.setTarget(player);
		helper.assertTrue(zombie.getTarget() == null, "So it will not target you");
		Creeper creeper = helper.spawn(EntityTypes.CREEPER, new BlockPos(4, 1, 1));
		helper.assertTrue(!Disguises.fools(creeper, player), "...but creepers are not zombies");
		zombie.setLastHurtByMob(player);
		helper.assertTrue(!Disguises.fools(zombie, player), "Hit it and it sees through the disguise");
		zombie.discard();
		creeper.discard();
		done(helper, player);
	}

	@GameTest
	public void soulboundBundlesStayOnDeath(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		ServerPlayer player = player(helper, new BlockPos(1, 1, 1));
		ItemStack bundle = new ItemStack(Items.BUNDLE);
		bundle.enchant(level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(DDEnchantments.SOULBOUND), 1);
		player.getInventory().add(bundle);
		player.getInventory().add(new ItemStack(Items.DIRT, 5));
		helper.assertTrue(Soulbound.isSoulbound(player, player.getInventory().getItem(0)), "The bundle is soulbound");
		Soulbound.stash(player);
		helper.assertTrue(!player.getInventory().contains(new ItemStack(Items.BUNDLE)), "Held back from the death drop");
		helper.assertTrue(player.getAttached(DDAttachments.SOULBOUND_ITEMS).size() == 1, "Kept for the respawn");
		Soulbound.restore(player);
		helper.assertTrue(player.getInventory().countItem(Items.BUNDLE) == 1, "Returned on respawn");
		done(helper, player);
	}

	@GameTest
	public void parryWindowAndStagger(GameTestHelper helper) {
		floor(helper, 4);
		ServerPlayer player = player(helper, new BlockPos(1, 1, 1));
		Zombie zombie = helper.spawn(EntityTypes.ZOMBIE, new BlockPos(2, 1, 2));
		helper.assertTrue(Parry.window(0) < 0 && Parry.window(1) == 7 && Parry.window(2) == 10, "Parry window grows with the level");
		Parry.stagger(player, zombie);
		helper.assertTrue(zombie.hasEffect(MobEffects.SLOWNESS) && zombie.hasEffect(MobEffects.WEAKNESS), "A parried attacker is staggered");
		ItemStack shield = new ItemStack(Items.SHIELD);
		shield.enchant(helper.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(DDEnchantments.PARRY), 2);
		helper.assertTrue(DDEnchantments.level(helper.getLevel(), DDEnchantments.PARRY, shield) == 2, "Shields take Parry");
		zombie.discard();
		done(helper, player);
	}

	@GameTest
	public void copperArmorOxidizesAndScrapesBack(GameTestHelper helper) {
		ItemStack helmet = new ItemStack(Items.COPPER_HELMET);
		double fresh = armor(helmet);
		CopperOxidation.setStage(helmet, 3);
		helper.assertTrue(helmet.get(DataComponents.EQUIPPABLE).assetId().orElseThrow().identifier().getPath().equals("copper_oxidized"),
			"Oxidized look when worn");
		helper.assertTrue(Math.abs(armor(helmet) - (fresh - 1.0)) < 1.0E-4, "Oxidized copper protects 1 point less");
		CopperOxidation.setStage(helmet, 0);
		helper.assertTrue(!helmet.has(DDComponents.OXIDATION) && Math.abs(armor(helmet) - fresh) < 1.0E-4, "Scraped back to fresh");
		helper.succeed();
	}

	private static double armor(ItemStack stack) {
		return stack.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, net.minecraft.world.item.component.ItemAttributeModifiers.EMPTY)
			.compute(Attributes.ARMOR, 0.0, EquipmentSlot.HEAD);
	}

	@GameTest
	public void anvilsCanBeRepairedWithIron(GameTestHelper helper) {
		helper.setBlock(new BlockPos(1, 1, 1), Blocks.DAMAGED_ANVIL);
		AnvilRepair.repair(helper.getLevel(), helper.absolutePos(new BlockPos(1, 1, 1)));
		helper.assertTrue(helper.getBlockState(new BlockPos(1, 1, 1)).is(Blocks.CHIPPED_ANVIL), "Damaged → chipped");
		AnvilRepair.repair(helper.getLevel(), helper.absolutePos(new BlockPos(1, 1, 1)));
		helper.assertTrue(helper.getBlockState(new BlockPos(1, 1, 1)).is(Blocks.ANVIL), "Chipped → anvil");
		helper.succeed();
	}

	@GameTest(maxTicks = 60)
	public void thrownSlimeBallsSlowMobs(GameTestHelper helper) {
		floor(helper, 6);
		Zombie zombie = helper.spawn(EntityTypes.ZOMBIE, new BlockPos(3, 1, 1));
		zombie.setNoAi(true);
		Vec3 from = Vec3.atCenterOf(helper.absolutePos(new BlockPos(1, 2, 1)));
		Snowball ball = new Snowball(helper.getLevel(), from.x, from.y, from.z, new ItemStack(Items.SLIME_BALL));
		ball.shoot(1.0, 0.0, 0.0, 1.0F, 0.0F);
		helper.getLevel().addFreshEntity(ball);
		helper.succeedWhen(() -> {
			helper.assertTrue(zombie.hasEffect(MobEffects.SLOWNESS), "A slime ball gums the zombie up");
			zombie.discard();
		});
	}

	@GameTest
	public void snacksAreQuickToEat(GameTestHelper helper) {
		Consumable berries = new ItemStack(Items.SWEET_BERRIES).get(DataComponents.CONSUMABLE);
		helper.assertTrue(berries != null && berries.consumeSeconds() == QuickSnacks.SNACK_SECONDS, "Berries are eaten like kelp");
		helper.assertTrue(new ItemStack(DDItems.GREEN_APPLE).has(DataComponents.FOOD), "Green apples are food");
		helper.assertTrue(Drinks.quench(new ItemStack(DDItems.GREEN_APPLE)) != null, "...juicy enough to quench thirst");
		helper.assertTrue(Blocks.CRYING_OBSIDIAN.defaultBlockState().getSoundType().getHitSound() == DDSounds.CRYING_OBSIDIAN_SOB, "Crying obsidian sobs");
		helper.succeed();
	}

	// ------------------------------------------------------------------ creepers and guns

	@GameTest(maxTicks = 300)
	public void tamedCreepersMarchToTheTarget(GameTestHelper helper) {
		floor(helper, 10);
		ServerPlayer player = player(helper, new BlockPos(1, 1, 1));
		Creeper creeper = helper.spawn(EntityTypes.CREEPER, new BlockPos(2, 1, 2));
		TamedCreepers.tame(creeper, player);
		helper.assertTrue(TamedCreepers.isOwnedBy(creeper, player), "Tamed");
		creeper.setTarget(player);
		helper.assertTrue(creeper.getTarget() == null, "A tamed creeper never targets players");
		TamedCreepers.dispatch(creeper, helper.absolutePos(new BlockPos(7, 1, 7)));
		helper.succeedWhen(() -> {
			helper.assertTrue(creeper.isIgnited(), "It marches to the target and lights up");
			creeper.discard();
			helper.getLevel().getServer().getPlayerList().remove(player);
		});
	}

	@GameTest
	public void gunsReloadAndShoot(GameTestHelper helper) {
		floor(helper, 8);
		ServerLevel level = helper.getLevel();
		ServerPlayer player = player(helper, new BlockPos(1, 1, 3));
		GunItem pistol = (GunItem) DDItems.PISTOL;
		ItemStack gun = new ItemStack(pistol);
		player.setItemInHand(InteractionHand.MAIN_HAND, gun);
		player.getInventory().add(new ItemStack(DDItems.BULLET, 20));
		helper.assertTrue(pistol.trigger(level, player, gun, InteractionHand.MAIN_HAND), "An empty gun reloads");
		helper.assertTrue(GunItem.ammo(gun) == pistol.spec().capacity(), "Magazine full");
		helper.assertTrue(player.getInventory().countItem(DDItems.BULLET) == 20 - pistol.spec().capacity(), "Bullets come from the inventory");
		Zombie zombie = helper.spawn(EntityTypes.ZOMBIE, new BlockPos(6, 1, 3));
		zombie.setNoAi(true);
		player.snapTo(player.getX(), player.getY(), player.getZ(), -90.0F, 0.0F);
		player.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, zombie.getEyePosition().add(0, -0.5, 0));
		HitResult hit = GunItem.shoot(level, player, pistol.spec());
		helper.assertTrue(hit instanceof EntityHitResult entityHit && entityHit.getEntity() == zombie, "The bullet hits the zombie (" + hit.getType() + ")");
		helper.assertTrue(zombie.getHealth() < zombie.getMaxHealth(), "...and hurts it");
		zombie.discard();
		done(helper, player);
	}
}
