package sunsetsatellite.signalindustries.covers;

import com.mojang.nbt.tags.CompoundTag;
import net.minecraft.core.block.entity.TileEntity;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.player.inventory.container.Container;
import sunsetsatellite.catalyst.Catalyst;
import sunsetsatellite.catalyst.core.util.Connection;
import sunsetsatellite.catalyst.core.util.Direction;
import sunsetsatellite.catalyst.core.util.io.IItemIO;
import sunsetsatellite.catalyst.core.util.io.InventoryWrapper;
import sunsetsatellite.signalindustries.SIItems;
import sunsetsatellite.signalindustries.SignalIndustries;
import sunsetsatellite.signalindustries.interfaces.IAcceptsCovers;
import sunsetsatellite.signalindustries.invs.InventoryDrill;
import sunsetsatellite.signalindustries.items.covers.ItemCover;

import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

public class ConveyorCover extends CoverBase {

    protected final String texture = "signalindustries:block/conveyor_cover";

    public int externalActiveSlot = 0;

    @Override
    public void openConfiguration(Player player, Direction dir) {
		if (machine instanceof Container && machine instanceof TileEntity tile) {
			Catalyst.displayGui(player, tile, SignalIndustries.key("gui/conveyor_cover"), Catalyst.compoundOf(new String[]{"side"}, dir.ordinal()));
		}
	}

    @Override
    public void writeToNbt(CompoundTag tag) {
        super.writeToNbt(tag);
		tag.putInt("ExternalActiveSlot", externalActiveSlot);
    }

    @Override
    public void readFromNbt(CompoundTag tag) {
        super.readFromNbt(tag);
		externalActiveSlot = tag.getInteger("ExternalActiveSlot");
    }

    @Override
    public void tick() {
        if (machine instanceof Container && machine instanceof TileEntity tile && machine instanceof IItemIO io) {
			InventoryWrapper inv = new InventoryWrapper((Container) machine);
			Connection con = io.getItemIOForSide(dir);
            int activeSlot = io.getActiveItemSlotForSide(dir);
            TileEntity otherTile = dir.getTileEntity(tile.worldObj, tile);
            if (activeSlot == -1 || con == Connection.NONE) return;
            if (otherTile instanceof Container && otherTile instanceof IItemIO otherIo) {
                InventoryWrapper otherInv = new InventoryWrapper((Container) otherTile);
				Connection otherCon = otherIo.getItemIOForSide(dir.getOpposite());
                int otherActiveSlot = otherIo.getActiveItemSlotForSide(dir.getOpposite());
                if (otherActiveSlot == -1 || otherCon == Connection.NONE) return;
                if (con == Connection.INPUT && otherCon == Connection.OUTPUT) {
					transfer(otherInv, inv, otherActiveSlot, activeSlot);
                } else if (con == Connection.OUTPUT && otherCon == Connection.INPUT) {
					transfer(inv, otherInv, activeSlot, otherActiveSlot);
                }
            } else if (otherTile instanceof Container) {
                InventoryWrapper otherInv = new InventoryWrapper((Container) otherTile);
                if (con == Connection.INPUT) {
					transfer(otherInv, inv, externalActiveSlot, activeSlot);
                } else if (con == Connection.OUTPUT) {
					transfer(inv, otherInv, activeSlot, externalActiveSlot);
                }
            }
        }
    }

	public void transfer(InventoryWrapper from, InventoryWrapper to, int fromSlot, int toSlot){
		if(toSlot >= to.connected.getContainerSize() || fromSlot >= from.connected.getContainerSize()) return;

		AtomicReference<Optional<ItemStack>> leftovers = new AtomicReference<>(Optional.empty());

		Optional<ItemStack> stack;
		if(fromSlot == -1){
			if(from.getStacks().isEmpty()) return;
			ItemStack first = from.getStacks().get(0);
			stack = Optional.ofNullable(from.remove(first.itemID, first.getMetadata(), first.stackSize, first.getData(), false, false));
		} else {
			stack = Optional.ofNullable(from.remove(fromSlot, false, false));
		}

		if (toSlot == -1) {
			stack.ifPresent(S -> leftovers.set(Optional.ofNullable(to.add(S))));
			if(fromSlot == -1){
				leftovers.get().ifPresent(from::add);
			} else {
				leftovers.get().ifPresent(S -> from.add(fromSlot, S));
			}
		} else {
			stack.ifPresent(S -> leftovers.set(Optional.ofNullable(to.add(toSlot, S))));
			if(fromSlot == -1){
				leftovers.get().ifPresent(from::add);
			} else {
				leftovers.get().ifPresent(S -> from.add(fromSlot, S));
			}
		}
	}

    @Override
    public String getTexture() {
        return texture;
    }

    @Override
    public ItemCover getItem() {
        return SIItems.conveyorCover;
    }

    @Override
    public void onInstalled(Direction dir, IAcceptsCovers machine, Player player) {
        player.sendMessage("Cover installed!");
        super.onInstalled(dir, machine, player);
    }

    @Override
    public void onRemoved(Player player) {
        player.sendMessage("Cover removed!");
        super.onRemoved(player);
    }

    @Override
    public void buttonClicked(int id, int button, int channel) {
		if (id == 0) {
			externalActiveSlot++;
		}
		if (id == 1) {
			if (externalActiveSlot >= 0) externalActiveSlot--;
		}
    }
}
