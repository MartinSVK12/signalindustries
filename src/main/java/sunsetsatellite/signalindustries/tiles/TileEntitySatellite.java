package sunsetsatellite.signalindustries.tiles;

import com.mojang.nbt.tags.CompoundTag;
import net.minecraft.core.block.entity.TileEntity;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.util.helper.UUIDHelper;
import net.minecraft.core.world.pos.TilePos;
import org.jetbrains.annotations.NotNull;
import sunsetsatellite.catalyst.core.util.BlockInstance;
import sunsetsatellite.catalyst.core.util.vector.Vec3i;
import sunsetsatellite.catalyst.fluids.util.FluidStack;
import sunsetsatellite.signalindustries.interfaces.ISatelliteReceiver;
import sunsetsatellite.signalindustries.interfaces.ITiedToOwner;
import sunsetsatellite.signalindustries.tiles.base.TileEntityTiered;
import turniplabs.halplibe.helper.EnvironmentHelper;

import java.util.*;

public class TileEntitySatellite extends TileEntityTiered implements ITiedToOwner {

	public boolean activated = false;
	public UUID owner;
	public Map<Vec3i,BlockInstance> connected = new HashMap<>();
	public static int SATELLITE_RANGE = 16;

	@Override
	public String getName() {
		return "container.signalindustries.satellite";
	}

	public void setOwner(Player player){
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
	public void readAdditionalData(@NotNull CompoundTag compoundTag) {
		owner = UUIDHelper.readFromTag(compoundTag, "OwnerUUID");
		activated = compoundTag.getBoolean("Activated");
	}

	@Override
	public void writeAdditionalData(@NotNull CompoundTag compoundTag) {
		UUIDHelper.writeToTag(compoundTag, owner, "OwnerUUID");
		compoundTag.putBoolean("Activated", activated);
	}

	public void connect(ISatelliteReceiver machine){
		Vec3i position = machine.getPosition();
		connected.put(position, new BlockInstance(position, machine.getWorld()));
		machine.connect(this);
	}

	public void disconnect(ISatelliteReceiver machine){
		connected.remove(machine.getPosition());
		machine.connect(null);
	}

	public void disconnectAll(){
		connected.forEach((key, value) -> ((ISatelliteReceiver) value.tile).connect(null));
		connected.clear();
	}

	public Vec3i getPosition() {
		return new Vec3i(tilePos);
	}

	public boolean transmit(TileEntityOrbitalTransceiver source, ItemStack stack, List<Vec3i> checked){
		if(worldObj == null) return false;
		if(EnvironmentHelper.isMultiplayerClient()) return false;
		checked.add(getPosition());
		List<Vec3i> toBeRemoved = new ArrayList<>();
		for (BlockInstance bi : connected.values()) {
			if(bi.pos.getBlock(worldObj) == bi.block){
				if (bi.tile instanceof TileEntityOrbitalTransceiver transceiver) {
					transceiver.receive(source, stack);
					if(stack.stackSize <= 0) return true;
				}
			} else {
				toBeRemoved.add(bi.pos);
			}
		}
		toBeRemoved.forEach(connected::remove);
		for (TileEntitySatellite s : findNearbySatellites(checked)) {
			if(s.transmit(source, stack, checked)) return true;
		}
		return false;
	}

	public boolean transmitFluid(TileEntityOrbitalTransceiver source, FluidStack stack, List<Vec3i> checked){
		if(worldObj == null) return false;
		if(EnvironmentHelper.isMultiplayerClient()) return false;
		checked.add(getPosition());
		List<Vec3i> toBeRemoved = new ArrayList<>();
		for (BlockInstance bi : connected.values()) {
			if(bi.pos.getBlock(worldObj) == bi.block){
				if (bi.tile instanceof TileEntityOrbitalTransceiver transceiver) {
					transceiver.receive(source, stack);
					if(stack.amount <= 0) return true;
				}
			} else {
				toBeRemoved.add(bi.pos);
			}
		}
		toBeRemoved.forEach(connected::remove);
		for (TileEntitySatellite s : findNearbySatellites(checked)) {
			if(s.transmitFluid(source, stack, checked)) return true;
		}
		return false;
	}

	public List<TileEntitySatellite> findNearbySatellites(List<Vec3i> checked){
		if(worldObj == null) return new ArrayList<>();
		List<TileEntitySatellite> satellites = new ArrayList<>();
		for (int i = -SATELLITE_RANGE / 2; i < SATELLITE_RANGE / 2; i++) {
			for (int j = -SATELLITE_RANGE / 2; j < SATELLITE_RANGE / 2; j++) {
				Vec3i pos = new Vec3i(tilePos.x + i, worldObj.getHeightBlocks() - 1, tilePos.z + j);
				TileEntity tile = worldObj.getTileEntity(pos.tilePos());
				if(tile instanceof TileEntitySatellite newSatellite && newSatellite.activated){
					if(!checked.contains(pos)) {
						if(newSatellite != this) satellites.add(newSatellite);
					}
				}
			}
		}
		return satellites;
	}
}
