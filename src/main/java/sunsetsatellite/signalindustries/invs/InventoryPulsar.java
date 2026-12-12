package sunsetsatellite.signalindustries.invs;

import net.minecraft.core.item.ItemStack;
import org.jspecify.annotations.NonNull;
import sunsetsatellite.catalyst.fluids.util.FluidStack;
import sunsetsatellite.signalindustries.SIFluids;
import sunsetsatellite.signalindustries.interfaces.ILockOriginItem;

import java.util.ArrayList;

public class InventoryPulsar extends InventoryItemFluid implements ILockOriginItem {
    public InventoryPulsar(ItemStack container) {
        super(container);
        contents = new ItemStack[1];
        fluidContents = new FluidStack[1];
        fluidCapacity = new int[1];
        fluidCapacity[0] = 16000;
        acceptedFluids.clear();
        acceptedFluids.add(new ArrayList<>());
        acceptedFluids.get(0).add(SIFluids.ENERGY);
    }

    @Override
    public @NonNull String getNameTranslationKey() {
        return "container.signalindustries.pulsar";
    }
}
