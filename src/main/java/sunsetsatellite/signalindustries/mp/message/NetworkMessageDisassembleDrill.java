package sunsetsatellite.signalindustries.mp.message;

import com.mojang.nbt.tags.CompoundTag;
import net.minecraft.core.item.ItemStack;
import org.jspecify.annotations.NonNull;
import sunsetsatellite.signalindustries.items.tools.ItemSignalumDrill;
import turniplabs.halplibe.helper.network.NetworkMessage;
import turniplabs.halplibe.helper.network.UniversalPacket;

public class NetworkMessageDisassembleDrill implements NetworkMessage {

	public ItemStack stack;

	public NetworkMessageDisassembleDrill() {
	}

	public NetworkMessageDisassembleDrill(ItemStack stack) {
		this.stack = stack;
	}

	@Override
	public void encodeToUniversalPacket(@NonNull UniversalPacket packet) {
		CompoundTag nbt = new CompoundTag();
		stack.writeToNBT(nbt);
		packet.writeCompoundTag(nbt);
	}

	@Override
	public void decodeFromUniversalPacket(@NonNull UniversalPacket packet) {
		CompoundTag nbt = packet.readCompoundTag();
		stack = ItemStack.readItemStackFromNbt(nbt);
	}

	@Override
	public void handleServerEnv(NetworkContext context) {
		NetworkMessage.super.handleServerEnv(context);
		if(stack != null && stack.getItem() instanceof ItemSignalumDrill drill){
			drill.disassemble(context.player, stack);
		}
	}
}
