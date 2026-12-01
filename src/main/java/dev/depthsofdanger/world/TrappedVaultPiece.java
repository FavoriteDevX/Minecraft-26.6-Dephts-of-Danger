package dev.depthsofdanger.world;

import dev.depthsofdanger.DepthsOfDanger;
import dev.depthsofdanger.block.GunpowderTrailBlock;
import dev.depthsofdanger.registry.DDBlocks;
import dev.depthsofdanger.registry.DDWorldgen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChainBlock;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.SkullBlock;
import net.minecraft.world.level.block.entity.DispenserBlockEntity;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.ScatteredFeaturePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.storage.loot.LootTable;

/**
 * The vault, 13 wide × 7 tall × 23 deep (local coordinates; z grows from the entrance inward).
 *
 * <pre>
 *  z 0..11  corridor (x=6), plates at z 3/6/9, spear dispensers in both walls
 *  z 12..21 vault room: spawner, pillars, lanterns, the chest on a dais at z=20
 *           plate at z=18 → gunpowder fuses along z=18 → TNT inside both side walls
 * </pre>
 */
public class TrappedVaultPiece extends ScatteredFeaturePiece {
	public static final int WIDTH = 13;
	public static final int HEIGHT = 7;
	public static final int DEPTH = 23;
	public static final int CENTER = 6;
	public static final int[] CORRIDOR_PLATES = {3, 6, 9};
	public static final int CHEST_Z = 20;
	public static final int FUSE_Z = 18;
	public static final ResourceKey<LootTable> CHEST_LOOT = ResourceKey.create(Registries.LOOT_TABLE, DepthsOfDanger.id("chests/trapped_vault"));

	private final long seed;

	public TrappedVaultPiece(RandomSource random, BlockPos start) {
		super(DDWorldgen.TRAPPED_VAULT_PIECE, start.getX(), start.getY(), start.getZ(), WIDTH, HEIGHT, DEPTH, getRandomHorizontalDirection(random));
		this.seed = random.nextLong();
	}

	public TrappedVaultPiece(CompoundTag tag) {
		super(DDWorldgen.TRAPPED_VAULT_PIECE, tag);
		this.seed = tag.getLongOr("Seed", 0L);
	}

	@Override
	protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
		super.addAdditionalSaveData(context, tag);
		tag.putLong("Seed", this.seed);
	}

	/** World position of a local point (for tests and screenshots). */
	public BlockPos worldPos(int x, int y, int z) {
		return this.getWorldPos(x, y, z).immutable();
	}

	@Override
	protected boolean canBeReplaced(LevelReader level, int x, int y, int z, BoundingBox chunkBB) {
		return true;
	}

	private BlockState brick(RandomSource random) {
		float roll = random.nextFloat();
		return (roll < 0.2F ? Blocks.CRACKED_DEEPSLATE_BRICKS : roll < 0.3F ? Blocks.DEEPSLATE_TILES : Blocks.DEEPSLATE_BRICKS).defaultBlockState();
	}

	@Override
	public void postProcess(WorldGenLevel level, StructureManager structureManager, ChunkGenerator generator, RandomSource ignored,
		BoundingBox chunkBB, ChunkPos chunkPos, BlockPos referencePos) {
		RandomSource random = RandomSource.create(this.seed);
		BlockState air = Blocks.CAVE_AIR.defaultBlockState();

		// Solid shell of deepslate bricks.
		for (int x = 0; x < WIDTH; x++) {
			for (int y = 0; y < HEIGHT; y++) {
				for (int z = 0; z < DEPTH; z++) {
					this.placeBlock(level, this.brick(random), x, y, z, chunkBB);
				}
			}
		}

		// ---------------------------------------------------------------- the corridor of spikes
		for (int z = 0; z <= 12; z++) {
			this.placeBlock(level, Blocks.POLISHED_DEEPSLATE.defaultBlockState(), CENTER, 0, z, chunkBB);
			this.placeBlock(level, air, CENTER, 1, z, chunkBB);
			this.placeBlock(level, air, CENTER, 2, z, chunkBB);
		}
		ItemStack[] spears = {new ItemStack(Items.STONE_SPEAR), new ItemStack(Items.COPPER_SPEAR), new ItemStack(Items.IRON_SPEAR)};
		for (int i = 0; i < CORRIDOR_PLATES.length; i++) {
			int z = CORRIDOR_PLATES[i];
			this.placeBlock(level, Blocks.POLISHED_BLACKSTONE_PRESSURE_PLATE.defaultBlockState(), CENTER, 1, z, chunkBB);
			this.dispenser(level, chunkBB, CENTER - 1, 1, z, Direction.EAST, spears[i].copy());
			this.dispenser(level, chunkBB, CENTER + 1, 1, z, Direction.WEST, spears[(i + 1) % spears.length].copy());
		}
		for (int z = 1; z <= 11; z++) {
			if (random.nextFloat() < 0.18F) {
				this.placeBlock(level, Blocks.COBWEB.defaultBlockState(), CENTER, 2, z, chunkBB);
			}
		}

		// ---------------------------------------------------------------- the vault room
		for (int x = 1; x < WIDTH - 1; x++) {
			for (int z = 12; z <= 21; z++) {
				BlockState floor = (x + z) % 2 == 0 ? Blocks.POLISHED_DEEPSLATE.defaultBlockState() : Blocks.DEEPSLATE_TILES.defaultBlockState();
				this.placeBlock(level, floor, x, 0, z, chunkBB);
				for (int y = 1; y < HEIGHT - 1; y++) {
					this.placeBlock(level, air, x, y, z, chunkBB);
				}
			}
		}
		this.placeBlock(level, air, CENTER, 1, 12, chunkBB);
		this.placeBlock(level, air, CENTER, 2, 12, chunkBB);
		int[][] pillars = {{2, 14}, {10, 14}, {2, 21}, {10, 21}};
		for (int[] p : pillars) {
			for (int y = 1; y < HEIGHT - 1; y++) {
				this.placeBlock(level, y == 3 ? Blocks.CHISELED_DEEPSLATE.defaultBlockState() : Blocks.CRACKED_DEEPSLATE_BRICKS.defaultBlockState(), p[0], y, p[1], chunkBB);
			}
		}
		// Hanging soul lanterns.
		for (int[] l : new int[][]{{4, 15}, {8, 15}, {CENTER, 19}}) {
			this.placeBlock(level, Blocks.IRON_CHAIN.defaultBlockState().setValue(ChainBlock.AXIS, Direction.Axis.Y), l[0], 5, l[1], chunkBB);
			this.placeBlock(level, Blocks.SOUL_LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true), l[0], 4, l[1], chunkBB);
		}
		// A zombie spawner guards the middle of the room.
		BlockPos spawnerPos = this.getWorldPos(CENTER, 1, 15);
		if (chunkBB.isInside(spawnerPos)) {
			level.setBlock(spawnerPos, Blocks.SPAWNER.defaultBlockState(), 2);
			if (level.getBlockEntity(spawnerPos) instanceof SpawnerBlockEntity spawner) {
				spawner.setEntityId(EntityTypes.ZOMBIE, random);
			}
		}
		// The dais and the treasure, with a hint on how to sneak past the guards.
		for (int x = CENTER - 2; x <= CENTER + 2; x++) {
			this.placeBlock(level, Blocks.CHISELED_DEEPSLATE.defaultBlockState(), x, 0, CHEST_Z, chunkBB);
		}
		this.placeBlock(level, Blocks.ZOMBIE_HEAD.defaultBlockState().setValue(SkullBlock.ROTATION, 8), CENTER - 2, 1, CHEST_Z, chunkBB);
		this.placeBlock(level, Blocks.SKELETON_SKULL.defaultBlockState().setValue(SkullBlock.ROTATION, 8), CENTER + 2, 1, CHEST_Z, chunkBB);
		this.createChest(level, chunkBB, random, this.getWorldPos(CENTER, 1, CHEST_Z),
			CHEST_LOOT, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.NORTH));

		// The fuse trap: plate in front of the chest, trails to TNT in both walls.
		this.placeBlock(level, Blocks.POLISHED_BLACKSTONE_PRESSURE_PLATE.defaultBlockState(), CENTER, 1, FUSE_Z, chunkBB);
		GunpowderTrailBlock trail = (GunpowderTrailBlock) DDBlocks.GUNPOWDER_TRAIL;
		for (int x = 1; x < WIDTH - 1; x++) {
			if (x != CENTER) {
				this.placeBlock(level, trail.defaultBlockState().setValue(GunpowderTrailBlock.EAST, true).setValue(GunpowderTrailBlock.WEST, true),
					x, 1, FUSE_Z, chunkBB);
			}
		}
		this.placeBlock(level, Blocks.TNT.defaultBlockState(), 0, 1, FUSE_Z, chunkBB);
		this.placeBlock(level, Blocks.TNT.defaultBlockState(), WIDTH - 1, 1, FUSE_Z, chunkBB);
		this.placeBlock(level, Blocks.TNT.defaultBlockState(), 0, 2, FUSE_Z, chunkBB);
		this.placeBlock(level, Blocks.TNT.defaultBlockState(), WIDTH - 1, 2, FUSE_Z, chunkBB);

		// Cobwebs in the corners and moss creeping in.
		for (int i = 0; i < 8; i++) {
			int x = 1 + random.nextInt(WIDTH - 2);
			int z = 13 + random.nextInt(8);
			int y = random.nextBoolean() ? 1 : 5;
			BlockPos pos = this.getWorldPos(x, y, z);
			if (chunkBB.isInside(pos) && level.getBlockState(pos).isAir() && z != FUSE_Z && x != CENTER) {
				this.placeBlock(level, random.nextBoolean() ? Blocks.COBWEB.defaultBlockState() : Blocks.MOSS_CARPET.defaultBlockState(), x, y == 5 ? 5 : 1, z, chunkBB);
			}
		}
	}

	private void dispenser(WorldGenLevel level, BoundingBox chunkBB, int x, int y, int z, Direction facing, ItemStack weapon) {
		this.placeBlock(level, Blocks.DISPENSER.defaultBlockState().setValue(DispenserBlock.FACING, facing), x, y, z, chunkBB);
		BlockPos pos = this.getWorldPos(x, y, z);
		if (chunkBB.isInside(pos) && level.getBlockEntity(pos) instanceof DispenserBlockEntity dispenser) {
			dispenser.setItem(4, weapon);
		}
	}
}
