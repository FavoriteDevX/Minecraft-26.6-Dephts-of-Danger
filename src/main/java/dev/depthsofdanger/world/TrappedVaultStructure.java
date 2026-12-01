package dev.depthsofdanger.world;

import com.mojang.serialization.MapCodec;
import dev.depthsofdanger.registry.DDWorldgen;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;

/**
 * Trapped Vault: a buried deepslate vault, found by caving and mining. A one-block corridor of
 * pressure plates sets off spear spike traps from both walls; inside, the treasure chest sits behind
 * a pressure plate wired to gunpowder fuses that run to TNT hidden in the walls — cut the fuse or run.
 */
public class TrappedVaultStructure extends Structure {
	public static final MapCodec<TrappedVaultStructure> CODEC = simpleCodec(TrappedVaultStructure::new);
	public static final int MIN_Y = -40;
	public static final int MAX_Y = 16;

	public TrappedVaultStructure(Structure.StructureSettings settings) {
		super(settings);
	}

	@Override
	protected Optional<Structure.GenerationStub> findGenerationPoint(Structure.GenerationContext context) {
		ChunkPos chunk = context.chunkPos();
		int x = chunk.getMinBlockX();
		int z = chunk.getMinBlockZ();
		int surface = context.chunkGenerator().getFirstOccupiedHeight(x + 8, z + 8, Heightmap.Types.OCEAN_FLOOR_WG,
			context.heightAccessor(), context.randomState());
		int top = Math.min(MAX_Y, surface - TrappedVaultPiece.HEIGHT - 12);
		int bottom = Math.max(MIN_Y, context.heightAccessor().getMinY() + 12);
		if (top <= bottom) {
			return Optional.empty();
		}
		int y = bottom + context.random().nextInt(top - bottom + 1);
		BlockPos start = new BlockPos(x, y, z);
		return Optional.of(new Structure.GenerationStub(start, builder -> builder.addPiece(new TrappedVaultPiece(context.random(), start))));
	}

	@Override
	public StructureType<?> type() {
		return DDWorldgen.TRAPPED_VAULT_TYPE;
	}
}
