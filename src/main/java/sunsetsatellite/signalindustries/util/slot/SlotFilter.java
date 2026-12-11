package sunsetsatellite.signalindustries.util.slot;

import net.minecraft.core.item.ItemStack;
import net.minecraft.core.player.inventory.container.Container;
import net.minecraft.core.player.inventory.slot.Slot;
import sunsetsatellite.signalindustries.items.ItemFilterChip;
import sunsetsatellite.signalindustries.items.ItemFluidFilterChip;
import sunsetsatellite.signalindustries.util.IO;

public class SlotFilter extends Slot {

	public IO type;

	public SlotFilter(Container container, int index, int x, int y, IO type) {
		super(container, index, x, y);
		this.type = type;
	}

	@Override
	public boolean mayPlace(ItemStack itemstack) {
		return switch (type) {
			case ITEM -> itemstack.getItem() instanceof ItemFilterChip;
			case FLUID -> itemstack.getItem() instanceof ItemFluidFilterChip;
			default -> false;
		};
	}
}
