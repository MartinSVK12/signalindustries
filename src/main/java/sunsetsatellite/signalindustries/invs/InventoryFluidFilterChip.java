package sunsetsatellite.signalindustries.invs;


import net.minecraft.core.item.ItemStack;
import org.jspecify.annotations.NonNull;
import sunsetsatellite.catalyst.fluids.util.Fluid;
import sunsetsatellite.catalyst.fluids.util.FluidStack;
import sunsetsatellite.signalindustries.interfaces.ILockOriginItem;

import java.util.ArrayList;


public class InventoryFluidFilterChip extends InventoryItemFluid implements ILockOriginItem {

    public InventoryFluidFilterChip(ItemStack container) {
        super(container);
        fluidCapacity = new int[]{1,1,1,1,1,1,1,1,1};
        fluidContents = new FluidStack[9];
        contents = new ItemStack[0];
		acceptedFluids.clear();
		for (int i = 0; i < 9; i++) {
			acceptedFluids.add(new ArrayList<>(Fluid.fluidMap.values()));
		}
    }


    @Override
    public @NonNull String getNameTranslationKey() {
        return "container.signalindustries.fluidFilterChip";
    }

	@Override
	public int getMaxStackSize() {
		return 1;
	}

	public boolean matches(FluidStack fluidStack) {
		if(fluidStack == null) return false;
		for (FluidStack stack : fluidContents) {
			if(stack != null && stack.isFluidEqual(fluidStack)) return true;
		}
		return false;
	}
}
