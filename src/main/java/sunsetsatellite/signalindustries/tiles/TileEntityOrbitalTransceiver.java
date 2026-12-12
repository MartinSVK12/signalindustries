package sunsetsatellite.signalindustries.tiles;

import com.mojang.nbt.tags.CompoundTag;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.entity.TileEntity;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.player.inventory.container.Container;
import net.minecraft.core.util.collection.Pair;
import net.minecraft.core.util.helper.UUIDHelper;
import net.minecraft.core.world.WorldSource;
import net.minecraft.core.world.pos.TilePos;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import sunsetsatellite.catalyst.core.util.Connection;
import sunsetsatellite.catalyst.core.util.Direction;
import sunsetsatellite.catalyst.core.util.TickTimer;
import sunsetsatellite.catalyst.core.util.io.IFluidIO;
import sunsetsatellite.catalyst.core.util.io.IItemIO;
import sunsetsatellite.catalyst.core.util.io.InventoryWrapper;
import sunsetsatellite.catalyst.fluids.api.IFluidInventory;
import sunsetsatellite.catalyst.fluids.util.Fluid;
import sunsetsatellite.catalyst.fluids.util.FluidInventoryWrapper;
import sunsetsatellite.catalyst.fluids.util.FluidStack;
import sunsetsatellite.signalindustries.interfaces.IActiveForm;
import sunsetsatellite.signalindustries.interfaces.ISatelliteReceiver;
import sunsetsatellite.signalindustries.interfaces.ITiedToOwner;
import sunsetsatellite.signalindustries.invs.InventoryFluidFilterChip;
import sunsetsatellite.signalindustries.invs.InventoryItemFilterChip;
import sunsetsatellite.signalindustries.items.ItemFilterChip;
import sunsetsatellite.signalindustries.items.ItemFluidFilterChip;
import sunsetsatellite.signalindustries.tiles.base.TileEntityTieredContainer;
import turniplabs.halplibe.helper.EnvironmentHelper;

import java.util.ArrayList;
import java.util.UUID;

public class TileEntityOrbitalTransceiver extends TileEntityTieredContainer implements ITiedToOwner, IActiveForm, ISatelliteReceiver {

	public UUID owner;
	public boolean privateFreq = true;
	public boolean receiving = false;
	public int frequency = 0;
	public boolean disabled = true;
	public TileEntitySatellite satellite;
	public TileEntity attached;
	public static int SATELLITE_RANGE = 16;
	public TickTimer workTimer = new TickTimer(this, this::work, 20, true);

	public InventoryItemFilterChip itemFilter;
	public InventoryFluidFilterChip fluidFilter;

	public TileEntityOrbitalTransceiver() {
		itemContents = new ItemStack[2];
		fluidContents = new FluidStack[0];
		fluidCapacity = new int[0];
		acceptedFluids.clear();
	}

	@Override
	public void init(Block<?> block) {
		super.init(block);
		reconnect();
	}

	@Override
	public @NotNull String getNameTranslationKey() {
		return "container.signalindustries.orbitalTransceiver";
	}

	@Override
	public void sort() {

	}

	@Override
	public void setOwner(Player player) {
		this.owner = player.uuid;
	}

	@Override
	public void setOwner(UUID ownerUUID) {
		this.owner = ownerUUID;
	}

	@Override
	public UUID getOwner() {
		return owner;
	}

	@Override
	public boolean isBurning() {
		return !disabled;
	}

	@Override
	public boolean isDisabled() {
		return disabled;
	}

	@Override
	public void readAdditionalData(@NotNull CompoundTag compoundTag) {
		super.readAdditionalData(compoundTag);
		owner = UUIDHelper.readFromTag(compoundTag, "OwnerUUID");
		privateFreq = compoundTag.getBoolean("PrivateFreq");
		receiving = compoundTag.getBoolean("Receiving");
		frequency = compoundTag.getInteger("Frequency");
		disabled = compoundTag.getBoolean("Disabled");
	}

	@Override
	public void writeAdditionalData(@NotNull CompoundTag compoundTag) {
		super.writeAdditionalData(compoundTag);
		UUIDHelper.writeToTag(compoundTag, owner, "OwnerUUID");
		compoundTag.putBoolean("PrivateFreq", privateFreq);
		compoundTag.putBoolean("Receiving", receiving);
		compoundTag.putInt("Frequency", frequency);
		compoundTag.putBoolean("Disabled", disabled);
	}

	public void reconnect(){
		if(disabled) connect(null);
		if(worldObj == null) return;
		worldObj.markBlockDirty(tilePos);
		for (int i = -SATELLITE_RANGE / 2; i < SATELLITE_RANGE / 2; i++) {
			for (int j = -SATELLITE_RANGE / 2; j < SATELLITE_RANGE / 2; j++) {
				TileEntity tile = worldObj.getTileEntity(new TilePos(tilePos.x + i, worldObj.getHeightBlocks()-1, tilePos.z + j));
				if(tile instanceof TileEntitySatellite newSatellite && newSatellite.activated){
					newSatellite.connect(this);
				}
			}
		}
		worldObj.markBlockDirty(tilePos);
	}

	@Override
	public WorldSource getWorld() {
		return worldObj;
	}

	@Override
	public void connect(@Nullable TileEntitySatellite satellite) {
		this.satellite = satellite;
	}

	@Override
	public void tick() {
		super.tick();
		if(worldObj == null) return;
		attached = Direction.getDirectionFromSide(getBlockMeta()).getOpposite().getTileEntity(worldObj, this);
		if(EnvironmentHelper.isMultiplayerClient()) return;
		workTimer.tick();
		if(getItem(0) == null){
			itemFilter = null;
		} else if(getItem(1) == null){
			fluidFilter = null;
		}
	}

	public void work(){
		if(!receiving && !disabled){
			transmit(getNextStack());
			transmitFluid(getNextFluidStack());
		}
	}

	@Override
	public void setItem(int index, @Nullable ItemStack itemstack) {
		super.setItem(index, itemstack);
		if(itemstack != null){
			if(itemstack.getItem() instanceof ItemFilterChip){
				itemFilter = new InventoryItemFilterChip(itemstack);
				itemFilter.load();
			} else if(itemstack.getItem() instanceof ItemFluidFilterChip){
				fluidFilter = new InventoryFluidFilterChip(itemstack);
				fluidFilter.load();
			}
		} else {
			if(index == 0){
				itemFilter = null;
			} else {
				fluidFilter = null;
			}
		}
	}

	public Pair<Integer,ItemStack> getNextStack(){
		Direction dir = Direction.getDirectionFromSide(getBlockMeta());
		if(attached instanceof IItemIO io && attached instanceof Container){
			InventoryWrapper wrapper = new InventoryWrapper((Container) attached);
			if(io.getItemIOForSide(dir) == Connection.OUTPUT || io.getItemIOForSide(dir) == Connection.BOTH){
				int slot = io.getActiveItemSlotForSide(dir);
				if(slot == -1){
					for (int i = 0; i < wrapper.connected.getContainerSize(); i++) {
						if(wrapper.connected.getItem(i) != null) {
							if(itemFilter != null){
								if (itemFilter.matches(wrapper.connected.getItem(i))) {
									return Pair.of(i, wrapper.connected.getItem(i));
								}
							} else {
								return Pair.of(i,wrapper.connected.getItem(i));
							}
						}
					}
				} else {
					if(wrapper.get(slot) != null) {
						if(itemFilter != null){
							return itemFilter.matches(wrapper.get(slot)) ? Pair.of(slot, wrapper.get(slot)) : null;
						} else {
							return Pair.of(slot,wrapper.get(slot));
						}
					}
				}
			}
		} else if(attached instanceof Container){
			InventoryWrapper wrapper = new InventoryWrapper((Container) attached);
			for (int i = 0; i < wrapper.connected.getContainerSize(); i++) {
				if(wrapper.connected.getItem(i) != null) {
					if(itemFilter != null && !itemFilter.matches(wrapper.connected.getItem(i))){
						continue;
					}
					return Pair.of(i,wrapper.connected.getItem(i));
				}
			}
		}
		return null;
	}

	public Pair<Integer, FluidStack> getNextFluidStack(){
		Direction dir = Direction.getDirectionFromSide(getBlockMeta());
		if(attached instanceof IFluidIO io && attached instanceof IFluidInventory){
			FluidInventoryWrapper wrapper = new FluidInventoryWrapper((IFluidInventory) attached);
			if(io.getFluidIOForSide(dir) == Connection.OUTPUT || io.getFluidIOForSide(dir) == Connection.BOTH){
				int slot = io.getActiveFluidSlotForSide(dir);
				if(slot == -1){
					for (int i = 0; i < wrapper.connected.getFluidInventorySize(); i++) {
						if(wrapper.connected.getFluidInSlot(i) != null && (fluidFilter == null || fluidFilter.matches(wrapper.connected.getFluidInSlot(i)))){
							return Pair.of(i,wrapper.connected.getFluidInSlot(i));
						}
					}
				} else {
					if(wrapper.get(slot) != null && (fluidFilter == null || fluidFilter.matches(wrapper.get(slot)))) return Pair.of(slot,wrapper.get(slot));
				}
			}
		} else if(attached instanceof IFluidInventory){
			FluidInventoryWrapper wrapper = new FluidInventoryWrapper((IFluidInventory) attached);
			for (int i = 0; i < wrapper.connected.getFluidInventorySize(); i++) {
				if(wrapper.connected.getFluidInSlot(i) != null && (fluidFilter == null || fluidFilter.matches(wrapper.connected.getFluidInSlot(i)))){
					return Pair.of(i,wrapper.connected.getFluidInSlot(i));
				}
			}
		}
		return null;
	}

	public boolean transmit(Pair<Integer, ItemStack> stack){
		if(stack == null) return false;
		if(satellite != null) {
			boolean success = satellite.transmit(this, stack.getRight(), new ArrayList<>());
			if(stack.getRight().stackSize <= 0){
				((Container) attached).setItem(stack.getLeft(), null);
			} else {
				((Container) attached).setItem(stack.getLeft(), stack.getRight());
			}
			return success;
		}

		return false;
	}

	public boolean transmitFluid(Pair<Integer, FluidStack> stack){
		if(stack == null) return false;
		if(satellite != null) {
			boolean success = satellite.transmitFluid(this, stack.getRight(), new ArrayList<>());
			if(stack.getRight().amount <= 0){
				((IFluidInventory) attached).setFluidInSlot(stack.getLeft(), null);
			} else {
				((IFluidInventory) attached).setFluidInSlot(stack.getLeft(), stack.getRight());
			}
			return success;
		}

		return false;
	}

	public boolean insert(ItemStack stack){
		Direction dir = Direction.getDirectionFromSide(getBlockMeta());
		if(attached instanceof IItemIO io && attached instanceof Container){
			InventoryWrapper wrapper = new InventoryWrapper((Container) attached);
			if(io.getItemIOForSide(dir) == Connection.INPUT || io.getItemIOForSide(dir) == Connection.BOTH){
				int slot = io.getActiveItemSlotForSide(dir);
				if(slot == -1){
					ItemStack leftovers = wrapper.add(stack);
					if(leftovers == null) return true;
					return leftovers.stackSize != stack.stackSize;
				} else {
					ItemStack leftovers = wrapper.add(slot, stack);
					if(leftovers == null) return true;
					return leftovers.stackSize != stack.stackSize;
				}
			}

		} else if(attached instanceof Container){
			InventoryWrapper wrapper = new InventoryWrapper((Container) attached);
			ItemStack leftovers = wrapper.add(stack);
			if(leftovers == null) {
				stack.stackSize = 0;
				return true;
			}
			return leftovers.stackSize != stack.stackSize;
		}
		return false;
	}

	public boolean insert(FluidStack stack){
		Direction dir = Direction.getDirectionFromSide(getBlockMeta());
		if(attached instanceof IFluidIO io && attached instanceof IFluidInventory){
			FluidInventoryWrapper wrapper = new FluidInventoryWrapper((IFluidInventory) attached);
			if(io.getFluidIOForSide(dir) == Connection.INPUT || io.getFluidIOForSide(dir) == Connection.BOTH){
				int slot = io.getActiveFluidSlotForSide(dir);
				if(slot == -1){
					FluidStack leftovers = wrapper.add(stack);
					if(leftovers == null) return true;
					return leftovers.amount != stack.amount;
				} else {
					FluidStack leftovers = wrapper.add(slot, stack);
					if(leftovers == null) return true;
					return leftovers.amount != stack.amount;
				}
			}

		} else if(attached instanceof IFluidInventory){
			FluidInventoryWrapper wrapper = new FluidInventoryWrapper((IFluidInventory) attached);
			FluidStack leftovers = wrapper.add(stack);
			if(leftovers == null) {
				stack.amount = 0;
				return true;
			}
			return leftovers.amount != stack.amount;
		}
		return false;
	}

	public boolean receive(TileEntityOrbitalTransceiver source, ItemStack stack){
		if(receiving && !disabled && source.frequency == frequency){
			if(source.privateFreq && privateFreq){
				if(source.owner.equals(owner)){
					if(itemFilter != null && !itemFilter.matches(stack)) return false;
					return insert(stack);
				}
			} else if (!source.privateFreq && !privateFreq) {
				if(itemFilter != null && !itemFilter.matches(stack)) return false;
				return insert(stack);
			}
		}
		return false;
	}

	public boolean receive(TileEntityOrbitalTransceiver source, FluidStack stack){
		if(receiving && !disabled && source.frequency == frequency){
			if(source.privateFreq && privateFreq){
				if(source.owner.equals(owner)){
					if(fluidFilter != null && !fluidFilter.matches(stack)) return false;
					return insert(stack);
				}
			} else if (!source.privateFreq && !privateFreq) {
				if(fluidFilter != null && !fluidFilter.matches(stack)) return false;
				return insert(stack);
			}
		}
		return false;
	}
}
