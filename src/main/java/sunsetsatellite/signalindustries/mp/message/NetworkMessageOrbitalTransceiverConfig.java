package sunsetsatellite.signalindustries.mp.message;

import com.mojang.nbt.tags.CompoundTag;
import net.minecraft.core.block.entity.TileEntity;
import net.minecraft.core.world.World;
import org.jspecify.annotations.NonNull;
import sunsetsatellite.catalyst.core.util.vector.Vec3i;
import sunsetsatellite.signalindustries.tiles.TileEntityOrbitalTransceiver;
import turniplabs.halplibe.helper.network.NetworkMessage;
import turniplabs.halplibe.helper.network.UniversalPacket;

public class NetworkMessageOrbitalTransceiverConfig implements NetworkMessage {

	public Vec3i pos;
	public boolean disabled;
	public boolean receiving;
	public boolean privateFreq;
	public int frequency;
	public boolean reconnect;

	public NetworkMessageOrbitalTransceiverConfig() {
	}

	public NetworkMessageOrbitalTransceiverConfig(Vec3i pos, boolean disabled, boolean receiving, boolean privateFreq, int frequency, boolean reconnect) {
		this.pos = pos;
		this.disabled = disabled;
		this.receiving = receiving;
		this.privateFreq = privateFreq;
		this.frequency = frequency;
		this.reconnect = reconnect;
	}

	@Override
	public void encodeToUniversalPacket(@NonNull UniversalPacket packet) {
		packet.writeBoolean(disabled);
		packet.writeBoolean(receiving);
		packet.writeBoolean(privateFreq);
		packet.writeInt(frequency);
		CompoundTag nbt = new CompoundTag();
		pos.writeToNBT(nbt);
		packet.writeCompoundTag(nbt);
	}

	@Override
	public void decodeFromUniversalPacket(@NonNull UniversalPacket packet) {
		disabled = packet.readBoolean();
		receiving = packet.readBoolean();
		privateFreq = packet.readBoolean();
		frequency = packet.readInt();
		pos = new Vec3i(packet.readCompoundTag());
	}

	@Override
	public void handleServerEnv(NetworkContext context) {
		World world = context.player.world;
		TileEntity tile = pos.getTileEntity(world);
		if(tile instanceof TileEntityOrbitalTransceiver transceiver) {
			if (!context.player.uuid.equals(transceiver.owner) && transceiver.owner != null) {
				return;
			}
			transceiver.disabled = disabled;
			transceiver.receiving = receiving;
			transceiver.privateFreq = privateFreq;
			transceiver.frequency = frequency;
			transceiver.reconnect();
		}
	}
}
