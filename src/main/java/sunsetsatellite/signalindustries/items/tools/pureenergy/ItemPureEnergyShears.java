package sunsetsatellite.signalindustries.items.tools.pureenergy;

import net.minecraft.core.item.tool.ItemToolShears;
import org.jetbrains.annotations.NotNull;
import sunsetsatellite.signalindustries.SignalIndustries;

public class ItemPureEnergyShears extends ItemToolShears {
	public ItemPureEnergyShears(@NotNull String name, @NotNull String namespaceId, int id) {
		super(name, namespaceId, id, SignalIndustries.toolMaterialPureEnergy);
	}
}
