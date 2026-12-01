package dev.depthsofdanger.block;

import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.TntBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

/**
 * Gunpowder poured on the ground. It links up with neighboring trails (also one block up or
 * down, like redstone) and with TNT. Light it with flint and steel, a fire charge, a flaming
 * arrow, fire, lava or a redstone signal: the flame runs along the trail one block every
 * {@value #BURN_DELAY} ticks and primes every TNT it reaches. Break the trail to cut the fuse.
 */
public class GunpowderTrailBlock extends Block {
	public static final BooleanProperty NORTH = BlockStateProperties.NORTH;
	public static final BooleanProperty EAST = BlockStateProperties.EAST;
	public static final BooleanProperty SOUTH = BlockStateProperties.SOUTH;
	public static final BooleanProperty WEST = BlockStateProperties.WEST;
	public static final BooleanProperty LIT = BlockStateProperties.LIT;
	public static final Map<Direction, BooleanProperty> BY_DIRECTION = Map.of(
		Direction.NORTH, NORTH, Direction.EAST, EAST, Direction.SOUTH, SOUTH, Direction.WEST, WEST);
	/** Ticks the flame needs to cross one block (≈ 7 blocks per second). */
	public static final int BURN_DELAY = 3;
	private static final VoxelShape SHAPE = Block.box(0.0, 0.0, 0.0, 16.0, 1.0, 16.0);

	public GunpowderTrailBlock(BlockBehaviour.Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any()
			.setValue(NORTH, false).setValue(EAST, false).setValue(SOUTH, false).setValue(WEST, false).setValue(LIT, false));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(NORTH, EAST, SOUTH, WEST, LIT);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}

	// ------------------------------------------------------------------ connections and support

	/** The state this trail should have at {@code pos}, with its connections recomputed. */
	public BlockState connected(BlockGetter level, BlockPos pos, BlockState state) {
		for (Map.Entry<Direction, BooleanProperty> side : BY_DIRECTION.entrySet()) {
			state = state.setValue(side.getValue(), connectsTo(level, pos, side.getKey()));
		}
		return state;
	}

	private boolean connectsTo(BlockGetter level, BlockPos pos, Direction direction) {
		BlockPos side = pos.relative(direction);
		BlockState sideState = level.getBlockState(side);
		if (sideState.is(this) || sideState.is(Blocks.TNT)) {
			return true;
		}
		// Down a step: the trail continues one block lower if nothing solid is in the way.
		if (!sideState.isRedstoneConductor(level, side) && level.getBlockState(side.below()).is(this)) {
			return true;
		}
		// Up a step: needs room above this trail to climb.
		BlockPos above = pos.above();
		return !level.getBlockState(above).isRedstoneConductor(level, above) && level.getBlockState(side.above()).is(this);
	}

	@Override
	protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
		BlockPos below = pos.below();
		return level.getBlockState(below).isFaceSturdy(level, below, Direction.UP);
	}

	@Override
	protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction directionToNeighbour,
		BlockPos neighbourPos, BlockState neighbourState, RandomSource random) {
		if (directionToNeighbour == Direction.DOWN && !this.canSurvive(state, level, pos)) {
			return Blocks.AIR.defaultBlockState();
		}
		return this.connected(level, pos, state);
	}

	@Override
	protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, @Nullable Orientation orientation, boolean movedByPiston) {
		if (level.isClientSide() || state.getValue(LIT)) {
			return;
		}
		if (level.hasNeighborSignal(pos) || touchesFire(level, pos)) {
			ignite(level, pos);
		}
	}

	@Override
	protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
		if (!level.isClientSide() && !state.getValue(LIT) && !oldState.is(this) && (level.hasNeighborSignal(pos) || touchesFire(level, pos))) {
			ignite(level, pos);
		}
	}

	private static boolean touchesFire(Level level, BlockPos pos) {
		for (Direction direction : Direction.values()) {
			BlockState state = level.getBlockState(pos.relative(direction));
			if (state.is(Blocks.FIRE) || state.is(Blocks.SOUL_FIRE) || state.is(Blocks.LAVA)
				|| (state.hasProperty(BlockStateProperties.LIT) && state.getValue(BlockStateProperties.LIT) && state.is(Blocks.CAMPFIRE))) {
				return true;
			}
		}
		return false;
	}

	// ------------------------------------------------------------------ lighting the fuse

	@Override
	protected InteractionResult useItemOn(ItemStack itemStack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand,
		BlockHitResult hitResult) {
		if (!itemStack.is(Items.FLINT_AND_STEEL) && !itemStack.is(Items.FIRE_CHARGE)) {
			return super.useItemOn(itemStack, state, level, pos, player, hand, hitResult);
		}
		if (!state.getValue(LIT)) {
			ignite(level, pos);
			if (itemStack.is(Items.FLINT_AND_STEEL)) {
				level.playSound(player, pos, SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS, 1.0F, 1.0F);
				itemStack.hurtAndBreak(1, player, hand.asEquipmentSlot());
			} else {
				itemStack.consume(1, player);
			}
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	protected void onProjectileHit(Level level, BlockState state, BlockHitResult blockHit, Projectile projectile) {
		if (!level.isClientSide() && projectile.isOnFire()) {
			ignite(level, blockHit.getBlockPos());
		}
	}

	/** Lights the trail at {@code pos} (if there is an unlit one there). */
	public static boolean ignite(Level level, BlockPos pos) {
		BlockState state = level.getBlockState(pos);
		if (!(state.getBlock() instanceof GunpowderTrailBlock) || state.getValue(LIT)) {
			return false;
		}
		level.setBlock(pos, state.setValue(LIT, true), Block.UPDATE_ALL);
		level.playSound(null, pos, SoundEvents.FIRE_AMBIENT, SoundSource.BLOCKS, 0.7F, 1.6F + level.getRandom().nextFloat() * 0.3F);
		level.gameEvent(null, GameEvent.BLOCK_CHANGE, pos);
		level.scheduleTick(pos, state.getBlock(), BURN_DELAY);
		return true;
	}

	/** The flame reached the end of this block: spread to every connected trail and TNT, then burn out. */
	@Override
	protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		if (!state.getValue(LIT)) {
			return;
		}
		for (Direction direction : Direction.Plane.HORIZONTAL) {
			BlockPos side = pos.relative(direction);
			for (BlockPos target : new BlockPos[]{side, side.above(), side.below()}) {
				spreadTo(level, target);
			}
		}
		spreadTo(level, pos.above());
		spreadTo(level, pos.below());
		level.sendParticles(ParticleTypes.LARGE_SMOKE, pos.getX() + 0.5, pos.getY() + 0.15, pos.getZ() + 0.5, 4, 0.25, 0.05, 0.25, 0.01);
		level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.25F, 1.8F);
		level.removeBlock(pos, false);
	}

	private static void spreadTo(ServerLevel level, BlockPos target) {
		BlockState state = level.getBlockState(target);
		if (state.getBlock() instanceof GunpowderTrailBlock) {
			ignite(level, target);
		} else if (state.is(Blocks.TNT)) {
			if (TntBlock.prime(level, target)) {
				level.removeBlock(target, false);
			}
		}
	}

	@Override
	public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
		if (!state.getValue(LIT)) {
			return;
		}
		for (int i = 0; i < 3; i++) {
			double x = pos.getX() + 0.3 + random.nextDouble() * 0.4;
			double z = pos.getZ() + 0.3 + random.nextDouble() * 0.4;
			level.addParticle(ParticleTypes.FLAME, x, pos.getY() + 0.1, z, 0.0, 0.02, 0.0);
			level.addParticle(ParticleTypes.SMOKE, x, pos.getY() + 0.2, z, 0.0, 0.03, 0.0);
		}
		if (random.nextInt(2) == 0) {
			level.addParticle(ParticleTypes.LAVA, pos.getX() + 0.5, pos.getY() + 0.1, pos.getZ() + 0.5, 0.0, 0.0, 0.0);
		}
	}

	@Override
	protected ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state, boolean includeData) {
		return new ItemStack(Items.GUNPOWDER);
	}
}
