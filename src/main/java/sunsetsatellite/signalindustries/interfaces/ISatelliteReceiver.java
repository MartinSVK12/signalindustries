package sunsetsatellite.signalindustries.interfaces;

import net.minecraft.core.world.WorldSource;
import sunsetsatellite.catalyst.core.util.vector.Vec3i;
import sunsetsatellite.signalindustries.tiles.TileEntitySatellite;

public interface ISatelliteReceiver {
	Vec3i getPosition();
	WorldSource getWorld();
	void connect(TileEntitySatellite satellite);
}
