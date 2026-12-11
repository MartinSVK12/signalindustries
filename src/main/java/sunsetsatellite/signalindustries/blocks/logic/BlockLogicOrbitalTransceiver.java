package sunsetsatellite.signalindustries.blocks.logic;

import net.minecraft.core.block.Block;
import net.minecraft.core.block.entity.TileEntity;
import net.minecraft.core.block.material.Material;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePosc;
import org.jetbrains.annotations.NotNull;
import sunsetsatellite.signalindustries.blocks.logic.base.BlockLogicMachine;
import sunsetsatellite.signalindustries.tiles.TileEntityOrbitalTransceiver;
import sunsetsatellite.signalindustries.util.Tier;
import turniplabs.halplibe.helper.EnvironmentHelper;

import java.util.function.Supplier;

public class BlockLogicOrbitalTransceiver extends BlockLogicMachine {

	public BlockLogicOrbitalTransceiver(Block<?> block, Material material, Tier tier, Supplier<TileEntity> tileEntitySupplier, String guiId) {
		super(block, material, tier, tileEntitySupplier, guiId);
		setNonSolid();
	}

	@Override
	public void onRemoved(@NotNull World world, @NotNull TilePosc tilePos, int data) {
		super.onRemoved(world, tilePos, data);
		if(!EnvironmentHelper.isMultiplayerClient()) {
			TileEntity tile = world.getTileEntity(tilePos);
			if(tile instanceof TileEntityOrbitalTransceiver transceiver) {
				if(transceiver.satellite != null) transceiver.satellite.disconnect(transceiver);
			}
		}
	}
}
