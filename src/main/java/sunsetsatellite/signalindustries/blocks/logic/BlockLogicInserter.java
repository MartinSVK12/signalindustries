package sunsetsatellite.signalindustries.blocks.logic;

import net.minecraft.core.block.Block;
import net.minecraft.core.block.entity.TileEntity;
import net.minecraft.core.block.material.Material;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.util.helper.Side;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePosc;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import sunsetsatellite.signalindustries.blocks.logic.base.BlockLogicMachine;
import sunsetsatellite.signalindustries.items.ItemFilterChip;
import sunsetsatellite.signalindustries.tiles.TileEntityInserter;
import sunsetsatellite.signalindustries.util.Tier;

import java.util.function.Supplier;

public class BlockLogicInserter extends BlockLogicMachine {
	public BlockLogicInserter(Block<?> block, Material material, Tier tier, Supplier<TileEntity> tileEntitySupplier, String guiId) {
		super(block, material, tier, tileEntitySupplier, guiId);
	}

	@Override
	public boolean onInteracted(@NotNull World world, @NotNull TilePosc tilePos, @NotNull Player player, @Nullable Side side, double xHit, double yHit) {
		super.onInteracted(world, tilePos, player, side, xHit, yHit);
		ItemStack stack = player.getCurrentEquippedItem();
		if(stack != null && stack.getItem() instanceof ItemFilterChip){
			if(world.getTileEntity(tilePos) instanceof TileEntityInserter inserter){
				inserter.setFilter(stack);
				player.sendStatusMessage("Filter set!");
				return true;
			}
		} else if(stack == null && player.isSneaking()){
			if(world.getTileEntity(tilePos) instanceof TileEntityInserter inserter){
				inserter.removeFilter();
				player.sendStatusMessage("Filter removed!");
				return true;
			}
		}
		return false;
	}
}
