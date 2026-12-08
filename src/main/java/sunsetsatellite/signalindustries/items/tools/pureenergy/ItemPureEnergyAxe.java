package sunsetsatellite.signalindustries.items.tools.pureenergy;

import net.minecraft.core.item.material.ToolMaterial;
import net.minecraft.core.item.tool.ItemToolAxe;
import org.jetbrains.annotations.NotNull;
import sunsetsatellite.signalindustries.SignalIndustries;

public class ItemPureEnergyAxe extends ItemToolAxe {
	public ItemPureEnergyAxe(@NotNull String name, @NotNull String namespaceId, int id) {
		super(name, namespaceId, id, SignalIndustries.toolMaterialPureEnergy);
	}
}
