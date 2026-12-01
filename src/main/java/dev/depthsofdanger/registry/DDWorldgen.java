package dev.depthsofdanger.registry;

import dev.depthsofdanger.DepthsOfDanger;
import dev.depthsofdanger.world.TrappedVaultPiece;
import dev.depthsofdanger.world.TrappedVaultStructure;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;

/** The Trapped Vault structure (its placement and biomes are data in {@code data/depthsofdanger/worldgen}). */
public final class DDWorldgen {
	public static final StructurePieceType TRAPPED_VAULT_PIECE = Registry.register(BuiltInRegistries.STRUCTURE_PIECE,
		DepthsOfDanger.id("trapped_vault"), (StructurePieceType.ContextlessType) TrappedVaultPiece::new);
	public static final StructureType<TrappedVaultStructure> TRAPPED_VAULT_TYPE = Registry.register(BuiltInRegistries.STRUCTURE_TYPE,
		DepthsOfDanger.id("trapped_vault"), () -> TrappedVaultStructure.CODEC);

	private DDWorldgen() {}

	public static void init() {}
}
