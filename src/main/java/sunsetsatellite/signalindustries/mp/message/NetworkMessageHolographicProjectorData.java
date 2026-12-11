package sunsetsatellite.signalindustries.mp.message;

import com.mojang.nbt.tags.CompoundTag;
import net.minecraft.core.block.entity.TileEntity;
import net.minecraft.core.world.World;
import org.jspecify.annotations.NonNull;
import sunsetsatellite.catalyst.core.util.vector.Vec3f;
import sunsetsatellite.catalyst.core.util.vector.Vec3i;
import sunsetsatellite.signalindustries.tiles.TileEntityHolographicProjector;
import turniplabs.halplibe.helper.network.NetworkMessage;
import turniplabs.halplibe.helper.network.UniversalPacket;

public class NetworkMessageHolographicProjectorData implements NetworkMessage {
	public Vec3i pos;
	public String text;
	public int color;
	public Vec3f rotation;

	public NetworkMessageHolographicProjectorData() {
	}

	public NetworkMessageHolographicProjectorData(Vec3i pos, String text, int color, Vec3f rotation) {
		this.pos = pos;
		this.text = text;
		this.color = color;
		this.rotation = rotation;
	}

	@Override
	public void encodeToUniversalPacket(@NonNull UniversalPacket packet) {
		CompoundTag nbt = new CompoundTag();
		pos.writeToNBT(nbt);
		packet.writeCompoundTag(nbt);
		nbt = new CompoundTag();
		rotation.writeToNBT(nbt);
		packet.writeCompoundTag(nbt);
		packet.writeString(text);
		packet.writeInt(color);
	}

	@Override
	public void decodeFromUniversalPacket(@NonNull UniversalPacket packet) {
		pos = new Vec3i(packet.readCompoundTag());
		rotation = new Vec3f(packet.readCompoundTag());
		text = packet.readString();
		color = packet.readInt();
	}

	@Override
	public void handleServerEnv(NetworkContext context) {
		World world = context.player.world;
		TileEntity tile = pos.getTileEntity(world);
		if(tile instanceof TileEntityHolographicProjector projector) {
			if (!context.player.uuid.equals(projector.owner) && projector.owner != null) {
				return;
			}
			projector.text = text;
			projector.color = color;
			projector.rotation = rotation;
		}
	}
}
