package sunsetsatellite.signalindustries.interfaces;

import net.minecraft.core.entity.player.Player;

import java.util.UUID;

public interface ITiedToOwner {
	void setOwner(Player player);
	void setOwner(UUID ownerUUID);

	UUID getOwner();
}
