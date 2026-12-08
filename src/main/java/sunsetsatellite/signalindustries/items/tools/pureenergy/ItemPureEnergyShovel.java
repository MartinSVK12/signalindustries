package sunsetsatellite.signalindustries.items.tools.pureenergy;

import net.minecraft.core.item.tool.ItemToolShovel;
import org.jetbrains.annotations.NotNull;
import sunsetsatellite.signalindustries.SignalIndustries;

public class ItemPureEnergyShovel extends ItemToolShovel {
	public ItemPureEnergyShovel(@NotNull String name, @NotNull String namespaceId, int id) {
		super(name, namespaceId, id, SignalIndustries.toolMaterialPureEnergy);
	}
}
