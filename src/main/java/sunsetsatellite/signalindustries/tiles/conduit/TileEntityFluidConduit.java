package sunsetsatellite.signalindustries.tiles.conduit;

import com.mojang.nbt.tags.CompoundTag;
import com.mojang.nbt.tags.Tag;
import net.minecraft.core.net.packet.Packet;
import net.minecraft.core.net.packet.PacketTileEntityData;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;
import sunsetsatellite.catalyst.Catalyst;
import sunsetsatellite.catalyst.core.util.Direction;
import sunsetsatellite.catalyst.fluids.impl.tile.TileEntityFluidPipe;
import sunsetsatellite.catalyst.fluids.util.Fluid;
//import sunsetsatellite.catalyst.multipart.api.ISupportsMultiparts;
//import sunsetsatellite.catalyst.multipart.api.Multipart;
import sunsetsatellite.catalyst.multipart.api.ISupportsMultiparts;
import sunsetsatellite.catalyst.multipart.api.Multipart;
import sunsetsatellite.signalindustries.SIFluids;
import sunsetsatellite.signalindustries.interfaces.ITiered;

import java.util.HashMap;
import java.util.Map;

public class TileEntityFluidConduit extends TileEntityFluidPipe implements ISupportsMultiparts {

    public TileEntityFluidConduit() {
        acceptedFluids.get(0).clear();
        for (Fluid fluid : Fluid.fluidMap.values()) {
            if (fluid != SIFluids.ENERGY) {
                acceptedFluids.get(0).add(fluid);
            }
        }
    }

    @Override
    public void tick() {
        ITiered tiered = Catalyst.blockLogic(getBlock(), ITiered.class);
        if (tiered != null) {
			switch (tiered.getTier()) {
				case PROTOTYPE -> {
					travelDelay = 10;
					outputCooldown = 20;
					flowRate = 50;
				}
				case BASIC -> {
					travelDelay = 8;
					outputCooldown = 15;
					flowRate = 250;
				}
				case REINFORCED -> {
					travelDelay = 6;
					outputCooldown = 10;
					flowRate = 1250;
				}
				case AWAKENED -> {
					travelDelay = 4;
					outputCooldown = 5;
					flowRate = 6250;
				}
				case INFINITE -> {
					travelDelay = 1;
					outputCooldown = 1;
					flowRate = Integer.MAX_VALUE;
				}
			}
			fluidCapacity = flowRate;
        }
        super.tick();
    }

    public final HashMap<Direction, Multipart> parts = (HashMap<Direction, Multipart>) Catalyst.mapOf(Direction.values(), new Multipart[Direction.values().length]);


	@Override
	public void writeAdditionalData(@NonNull CompoundTag tag) {
		super.writeAdditionalData(tag);
		CompoundTag coversNbt = new CompoundTag();

		for (Map.Entry<Direction, Multipart> entry : parts.entrySet()) {
			if (entry.getValue() == null) continue;
			CompoundTag partNbt = new CompoundTag();
			entry.getValue().writeToNbt(partNbt);
			coversNbt.putCompound(String.valueOf(entry.getKey().ordinal()), partNbt);
		}

		tag.putCompound("Parts", coversNbt);
	}

	@Override
	public void readAdditionalData(@NotNull CompoundTag tag) {
		super.readAdditionalData(tag);
		CompoundTag coversNbt = tag.getCompound("Parts");

		for (Map.Entry<String, Tag<?>> entry : coversNbt.getValue().entrySet()) {
			Direction dir = Direction.values()[Integer.parseInt(entry.getKey())];
			CompoundTag partTag = (CompoundTag) entry.getValue();
			parts.put(dir, new Multipart(partTag));
		}
	}

    @Override
    public HashMap<Direction, Multipart> getParts() {
        return parts;
    }

	@Override
	public Packet getDescriptionPacket() {
		return new PacketTileEntityData(this);
	}
}
