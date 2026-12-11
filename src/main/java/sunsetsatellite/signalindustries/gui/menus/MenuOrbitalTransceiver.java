package sunsetsatellite.signalindustries.gui.menus;

import net.minecraft.core.player.inventory.container.ContainerInventory;
import sunsetsatellite.catalyst.fluids.impl.tile.TileEntityFluidItemContainer;
import sunsetsatellite.signalindustries.util.IO;
import sunsetsatellite.signalindustries.util.slot.SlotFilter;

public class MenuOrbitalTransceiver extends MenuMachine {
	public MenuOrbitalTransceiver(ContainerInventory playerInventory, TileEntityFluidItemContainer inventory) {
		super(playerInventory, inventory);
		addSlot(new SlotFilter(inventory, 0, 152, 61, IO.ITEM));
		addSlot(new SlotFilter(inventory, 1, 152, 37, IO.FLUID));
	}
}
