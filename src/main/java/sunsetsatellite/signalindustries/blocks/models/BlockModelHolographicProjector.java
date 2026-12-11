package sunsetsatellite.signalindustries.blocks.models;

import net.minecraft.client.render.block.model.BlockModelDispatcher;
import net.minecraft.client.render.block.model.generic.BlockModelGeneric;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.BlockLogic;
import org.jetbrains.annotations.NotNull;

public class BlockModelHolographicProjector<T extends BlockLogic> extends BlockModelGeneric<T> {
	public BlockModelHolographicProjector(@NotNull Block<T> block) {
		super(block, BlockModelDispatcher.loadDataModel("signalindustries:block/holographic_projector"));
	}
}
