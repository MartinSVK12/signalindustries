package sunsetsatellite.signalindustries.invs;


import net.minecraft.core.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.jspecify.annotations.NonNull;
import sunsetsatellite.catalyst.fluids.util.FluidStack;
import sunsetsatellite.signalindustries.interfaces.ILockOriginItem;


public class InventoryItemFilterChip extends InventoryItemFluid implements ILockOriginItem {

    public InventoryItemFilterChip(ItemStack container) {
        super(container);
        fluidCapacity = new int[0];
        fluidContents = new FluidStack[0];
        contents = new ItemStack[9];
    }


    @Override
    public @NonNull String getNameTranslationKey() {
        return "container.signalindustries.itemFilterChip";
    }

	@Override
	public int getMaxStackSize() {
		return 1;
	}

	public boolean matches(@Nullable ItemStack item) {
		if(item == null) return false;
		for (ItemStack content : contents) {
			if(content != null && content.isItemEqual(item)){
				return true;
			}
		}
		return false;
	}
}
