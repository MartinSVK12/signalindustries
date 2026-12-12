package sunsetsatellite.signalindustries.tiles;

import com.mojang.nbt.tags.CompoundTag;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.util.helper.UUIDHelper;
import org.jetbrains.annotations.NotNull;
import sunsetsatellite.catalyst.core.util.vector.Vec3f;
import sunsetsatellite.catalyst.core.util.vector.Vec3i;
import sunsetsatellite.catalyst.fluids.util.FluidStack;
import sunsetsatellite.signalindustries.interfaces.ITiedToOwner;
import sunsetsatellite.signalindustries.tiles.base.TileEntityTieredContainer;

import java.util.UUID;

public class TileEntityHolographicProjector extends TileEntityTieredContainer implements ITiedToOwner {

	public UUID owner;
	public String text = "Hello, world!";
	public int color = 0xFF0000;
	public Vec3f rotation = new Vec3f();

	public TileEntityHolographicProjector(){
		itemContents = new ItemStack[1];
		fluidCapacity = new int[0];
		fluidContents = new FluidStack[0];
		acceptedFluids.clear();
	}

	@Override
	public void tick() {
		super.tick();
	}

	@Override
	public @NotNull String getNameTranslationKey() {
		return "container.signalindustries.projector";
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
	public void readAdditionalData(@NotNull CompoundTag compoundTag) {
		super.readAdditionalData(compoundTag);
		owner = UUIDHelper.readFromTag(compoundTag, "OwnerUUID");
		text = compoundTag.getString("Text");
		color = compoundTag.getInteger("Color");
		rotation.readFromNBT(compoundTag.getCompound("Rotation"));
	}

	@Override
	public void writeAdditionalData(@NotNull CompoundTag compoundTag) {
		super.writeAdditionalData(compoundTag);
		UUIDHelper.writeToTag(compoundTag, owner, "OwnerUUID");
		compoundTag.putString("Text", text);
		compoundTag.putInt("Color", color);
		CompoundTag tag = new CompoundTag();
		rotation.writeToNBT(tag);
		compoundTag.put("Rotation", tag);
	}
}
