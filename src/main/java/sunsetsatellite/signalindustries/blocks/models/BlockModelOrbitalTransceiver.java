package sunsetsatellite.signalindustries.blocks.models;

import net.minecraft.client.render.block.model.BlockModelDispatcher;
import net.minecraft.client.render.block.model.generic.BlockModelGenericFullyRotatable;
import net.minecraft.client.render.tessellator.TessellatorGeneral;
import net.minecraft.client.render.texture.stitcher.IconCoordinate;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.BlockLogic;
import net.minecraft.core.block.BlockLogicFullyRotatable;
import net.minecraft.core.block.entity.TileEntity;
import net.minecraft.core.util.helper.Direction;
import net.minecraft.core.world.WorldSource;
import net.minecraft.core.world.pos.TilePosc;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.useless.dragonfly.data.block.BlockModelData;
import org.useless.dragonfly.data.block.mojang.BlockModelMojangData;
import org.useless.dragonfly.models.block.StaticBlockModel;
import sunsetsatellite.signalindustries.tiles.TileEntityOrbitalTransceiver;

public class BlockModelOrbitalTransceiver<T extends BlockLogic> extends BlockModelGenericFullyRotatable<T> {

	public @NotNull BlockModelData inactive;
	public @NotNull BlockModelData active;

	public BlockModelOrbitalTransceiver(Block<T> block) {
		super(block, BlockModelDispatcher.loadDataModel("signalindustries:block/orbital_transceiver"));
		inactive = BlockModelDispatcher.loadDataModel("signalindustries:block/orbital_transceiver");
		active = BlockModelDispatcher.loadDataModel("signalindustries:block/orbital_transceiver_active");
	}

	@Override
	public @NotNull StaticBlockModel getModel(@NotNull WorldSource source, @NotNull TilePosc tilePosc) {
		TileEntity tile = source.getTileEntity(tilePosc);
		if(tile instanceof TileEntityOrbitalTransceiver transceiver){
			if (transceiver.satellite != null && transceiver.attached != null && !transceiver.disabled) {
				return active.asModel();
			}
		}
		return super.getModel(source, tilePosc);
	}

	@Override
	public boolean renderAttached(@NotNull TessellatorGeneral tessellator, @NotNull WorldSource worldSource, @NotNull TilePosc tilePos, boolean cullFaces, @Nullable IconCoordinate overrideTexture) {
		final Direction dir = BlockLogicFullyRotatable.metaToDirection(worldSource.getBlockData(tilePos));
		switch (dir) {
			case UP -> {
				return getModel(worldSource, tilePos).renderAttached(this, tessellator, worldSource, tilePos, 0, 0, 0, 0, 0, 0, false, cullFaces, overrideTexture);
			}
			case DOWN -> {
				return getModel(worldSource, tilePos).renderAttached(this, tessellator, worldSource, tilePos, 2, 0, 0, 0, 0, 0, false, cullFaces, overrideTexture);
			}
			case NORTH -> {
				return getModel(worldSource, tilePos).renderAttached(this, tessellator, worldSource, tilePos, -1, 0, 2, 0, 0, 0, false, cullFaces, overrideTexture);
			}
			case SOUTH -> {
				return getModel(worldSource, tilePos).renderAttached(this, tessellator, worldSource, tilePos, 1, 0, 0, 0, 0, 0, false, cullFaces, overrideTexture);
			}
			case WEST -> {
				return getModel(worldSource, tilePos).renderAttached(this, tessellator, worldSource, tilePos, 0, 0, 1, 0, 0, 0, false, cullFaces, overrideTexture);
			}
			case EAST -> {
				return getModel(worldSource, tilePos).renderAttached(this, tessellator, worldSource, tilePos, 0, 0, -1, 0, 0, 0, false, cullFaces, overrideTexture);
			}
		}
		return false;
	}
}
