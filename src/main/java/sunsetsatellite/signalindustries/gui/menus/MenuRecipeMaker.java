package sunsetsatellite.signalindustries.gui.menus;

import net.minecraft.core.player.inventory.container.ContainerInventory;
import net.minecraft.core.player.inventory.slot.Slot;
import net.minecraft.core.player.inventory.slot.SlotResult;
import sunsetsatellite.catalyst.fluids.impl.tile.TileEntityFluidItemContainer;
import sunsetsatellite.catalyst.fluids.util.SlotFluid;
import sunsetsatellite.signalindustries.tiles.TileEntityRecipeMaker;
import sunsetsatellite.signalindustries.tiles.machines.TileEntityAssembler;

public class MenuRecipeMaker extends MenuMachine {

	public MenuRecipeMaker(ContainerInventory inv, TileEntityFluidItemContainer tile) {
        super(inv, tile);
		initialized = true;

		addSlot(new Slot(tile, 0, 124, 35));

		for (int y = 0; y < 3; y++) {
			for (int x = 0; x < 3; x++) {
				addSlot(new Slot(tile, x + y * 3 + 1, 30 + x * 18, 17 + y * 18));
			}
		}

		for (int y = 0; y < (ContainerInventory.MAIN_INVENTORY_SIZE - ContainerInventory.HOTBAR_SIZE) / NUM_COLUMNS; y++) {
			for (int x = 0; x < 9; x++) {
				addSlot(new Slot(inv, x + y * NUM_COLUMNS + ContainerInventory.HOTBAR_SIZE, 8 + x * 18, 84 + y * 18));
			}

		}

		for (int i = 0; i < ContainerInventory.HOTBAR_SIZE; i++) {
			addSlot(new Slot(inv, i, 8 + i * 18, 142));
		}
    }
}
