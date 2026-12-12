package sunsetsatellite.signalindustries.entities;

import net.minecraft.core.entity.projectile.Projectile;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;
import org.jetbrains.annotations.NotNull;
import sunsetsatellite.signalindustries.SIBlocks;
import sunsetsatellite.signalindustries.tiles.TileEntitySatellite;

import java.util.UUID;

public class ProjectileSatellite extends Projectile {
	public UUID ownerUUID;
	public boolean activated = false;

	public ProjectileSatellite(@NotNull World world, TileEntitySatellite satellite) {
		super(world);
		ownerUUID = satellite.owner;
		setPos(satellite.tilePos.x, satellite.tilePos.y, satellite.tilePos.z);
		setHeadingPrecise(0,1,0,1);
		setSize(1,1);
	}

	public ProjectileSatellite(@NotNull World world, double x, double y, double z) {
		super(world, x, y, z);
		setHeadingPrecise(0,1,0,1);
		setSize(1,1);
	}

	public ProjectileSatellite(@NotNull World world) {
		super(world);
	}

	@Override
	public void tick() {
		super.tick();
		if (this.world.isClientSide) return;
		if(this.y >= world.getHeightBlocks()) {
			activated = true;
			this.remove();
		}
	}

	@Override
	public void remove() {
		super.remove();
		if (this.world.isClientSide) return;
		TilePos pos = new TilePos(x, y-1, z);
		world.setBlockTypeNotify(pos, SIBlocks.reinforcedSatellite);
		if (world.getTileEntity(pos) instanceof TileEntitySatellite satellite && ownerUUID != null) {
			satellite.setOwner(ownerUUID);
			satellite.activated = activated;
			ownerUUID = null;
		}
	}

	@Override
	protected void initProjectile() {
		this.damage = 0;
		this.defaultGravity = 0f;
		this.defaultProjectileSpeed = 1f;
	}
}
