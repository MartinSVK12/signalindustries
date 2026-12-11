package sunsetsatellite.signalindustries.blocks.logic;

import net.minecraft.core.block.Block;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.block.entity.TileEntity;
import net.minecraft.core.block.material.Material;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.util.helper.Side;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePosc;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import sunsetsatellite.signalindustries.SIAchievements;
import sunsetsatellite.signalindustries.blocks.logic.base.BlockLogicMachine;
import sunsetsatellite.signalindustries.entities.ProjectileSatellite;
import sunsetsatellite.signalindustries.tiles.TileEntitySatellite;
import sunsetsatellite.signalindustries.util.Tier;
import turniplabs.halplibe.helper.EnvironmentHelper;

import java.util.function.Supplier;

public class BlockLogicSatellite extends BlockLogicMachine {
	public BlockLogicSatellite(Block<?> block, Material material, Tier tier, Supplier<TileEntity> tileEntitySupplier) {
		super(block, material, tier, tileEntitySupplier, null);
	}

	@Override
	public void onRemoved(@NotNull World world, @NotNull TilePosc tilePos, int data) {
		super.onRemoved(world, tilePos, data);
		if(!EnvironmentHelper.isMultiplayerClient()) {
			TileEntity tile = world.getTileEntity(tilePos);
			if(tile instanceof TileEntitySatellite satellite) {
				satellite.disconnectAll();
			}
		}
	}

	@Override
	public boolean onInteracted(@NotNull World world, @NotNull TilePosc tilePos, @NotNull Player player, @Nullable Side side, double xHit, double yHit) {
		if(world.canBlockSeeSky(tilePos) && !world.isClientSide && tilePos.y() < world.getHeightBlocks()-1){
			if (world.getTileEntity(tilePos) instanceof TileEntitySatellite satellite) {
				ProjectileSatellite entity = new ProjectileSatellite(world, satellite);
				world.entityJoinedWorld(entity);
				world.setBlockTypeNotify(tilePos, Blocks.AIR);
				player.triggerAchievement(SIAchievements.SATELLITE);
				return true;
			}
		}
		return false;
	}
}
