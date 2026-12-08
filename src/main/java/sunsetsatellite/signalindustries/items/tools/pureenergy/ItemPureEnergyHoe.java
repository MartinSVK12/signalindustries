package sunsetsatellite.signalindustries.items.tools.pureenergy;

import net.minecraft.core.item.material.ToolMaterial;
import net.minecraft.core.item.tool.ItemToolHoe;
import org.jetbrains.annotations.NotNull;
import sunsetsatellite.signalindustries.SignalIndustries;

public class ItemPureEnergyHoe extends ItemToolHoe {

	public ItemPureEnergyHoe(@NotNull String name, @NotNull String namespaceId, int id) {
		super(name, namespaceId, id, SignalIndustries.toolMaterialPureEnergy);
	}
}
