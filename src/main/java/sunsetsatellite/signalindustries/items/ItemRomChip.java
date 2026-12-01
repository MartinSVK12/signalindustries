package sunsetsatellite.signalindustries.items;

import net.minecraft.core.item.Item;
import org.jetbrains.annotations.Nullable;

public class ItemRomChip extends Item {
    public ItemRomChip(String translationKey, String namespaceId, int id) {
        super(translationKey, namespaceId, id);
		setMaxStackSize(1);
		setContainerItem(this);
    }

	@Override
	public @Nullable Item getContainerItem() {
		return this;
	}
}
