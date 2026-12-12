package sunsetsatellite.signalindustries.items.blocks;

import net.minecraft.core.block.Block;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.item.block.ItemBlock;
import net.minecraft.core.util.helper.Side;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.core.world.pos.TilePosc;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import sunsetsatellite.signalindustries.blocks.logic.BlockLogicOrbitalTransceiver;
import sunsetsatellite.signalindustries.blocks.logic.BlockLogicSatellite;
import sunsetsatellite.signalindustries.tiles.TileEntityOrbitalTransceiver;
import sunsetsatellite.signalindustries.tiles.TileEntitySatellite;
import turniplabs.halplibe.helper.EnvironmentHelper;

public class ItemBlockOrbitalTransceiver extends ItemBlock<BlockLogicOrbitalTransceiver> {
	public ItemBlockOrbitalTransceiver(@NotNull Block<BlockLogicOrbitalTransceiver> block) {
		super(block);
	}

	@Override
	public boolean onUseOnBlock(@NotNull ItemStack selfStack, @NotNull World world, @Nullable Player player, @NotNull TilePosc blockPos, @NotNull Side side, double xHit, double yHit) {
		boolean b = super.onUseOnBlock(selfStack, world, player, blockPos, side, xHit, yHit);
		if(!EnvironmentHelper.isMultiplayerClient() && b){
			if (!world.canPlaceInsideBlock(blockPos)) {
				blockPos = blockPos.add(side.direction(), new TilePos());
			}
			if(player != null){
				if(world.getTileEntity(blockPos) instanceof TileEntityOrbitalTransceiver transceiver){
					transceiver.setOwner(player);
				}
			}
		}
		return b;
	}
}
