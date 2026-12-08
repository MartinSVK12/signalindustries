package sunsetsatellite.signalindustries.blocks.models;

import net.minecraft.client.render.block.model.BlockModelStandard;
import net.minecraft.client.render.block.model.BlockModelTransparent;
import net.minecraft.client.render.tessellator.TessellatorGeneral;
import net.minecraft.client.render.texture.stitcher.IconCoordinate;
import net.minecraft.client.render.texture.stitcher.TextureRegistry;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.BlockLogic;
import net.minecraft.core.util.helper.Side;
import net.minecraft.core.world.WorldSource;
import net.minecraft.core.world.pos.TilePosc;
import org.jetbrains.annotations.NotNull;
import org.joml.primitives.AABBdc;
import sunsetsatellite.catalyst.core.util.Direction;
import sunsetsatellite.catalyst.core.util.vector.Vec3f;
import sunsetsatellite.signalindustries.SIBlocks;

public class BlockModelSolidifiedEnergy<T extends BlockLogic> extends BlockModelTransparent<T> {

	public BlockModelSolidifiedEnergy(Block<T> block) {
		super(block, false);
		setAllTextures(SIBlocks.blockTextures.get(SIBlocks.solidifiedEnergy).defaultTextures.get(Side.TOP))
		.onRenderLayer(1);
	}

	@Override
	public boolean render(@NotNull TessellatorGeneral tessellator, @NotNull WorldSource world, @NotNull TilePosc tilePos) {
		int meta = world.getBlockData(tilePos);
		if(meta == 0) return super.render(tessellator, world, tilePos);
		AABBdc bounds = this.block.getBoundsFromState(world, tilePos);
		for (Direction dir : Direction.values()) {
			Vec3f vec = new Vec3f(tilePos).add(dir.getVecF().divide(100));
			IconCoordinate tex = TextureRegistry.getTexture("minecraft:block/breaking/"+(meta-1));
			switch (dir.getSide()) {
				case BOTTOM -> {
					renderBlocks.renderBottomFace(tessellator, bounds, vec.x, vec.y, vec.z, tex);
				}
				case TOP -> {
					renderBlocks.renderTopFace(tessellator, bounds, vec.x, vec.y, vec.z, tex);
				}
				case NORTH -> {
					renderBlocks.renderNorthFace(tessellator, bounds, vec.x, vec.y, vec.z, tex);
				}
				case SOUTH -> {
					renderBlocks.renderSouthFace(tessellator, bounds, vec.x, vec.y, vec.z, tex);
				}
				case WEST -> {
					renderBlocks.renderWestFace(tessellator, bounds, vec.x, vec.y, vec.z, tex);
				}
				case EAST -> {
					renderBlocks.renderEastFace(tessellator, bounds, vec.x, vec.y, vec.z, tex);
				}
			}
		}
		return super.render(tessellator, world, tilePos);
	}
}
