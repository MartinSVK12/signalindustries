package sunsetsatellite.signalindustries.items;

import net.minecraft.core.entity.player.Player;
import net.minecraft.core.item.Item;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.world.World;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import sunsetsatellite.catalyst.Catalyst;
import sunsetsatellite.signalindustries.invs.InventoryFluidFilterChip;

import static sunsetsatellite.signalindustries.SignalIndustries.key;

public class ItemFluidFilterChip extends Item {
	public ItemFluidFilterChip(@NotNull String translationKey, @NotNull String namespaceId, int id) {
		super(translationKey, namespaceId, id);
	}
	@Override
	public @Nullable ItemStack onUse(@NotNull ItemStack stack, @NotNull World world, @NotNull Player player) {
		if (world.isClientSide) {
			return stack;
		} else {
			Catalyst.displayGui(player, new InventoryFluidFilterChip(stack), player.inventory.getCurrentSlot(), false, key("gui/fluid_filter_chip"));
			return stack;
		}
	}

}
