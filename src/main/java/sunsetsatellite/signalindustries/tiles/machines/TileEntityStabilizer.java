package sunsetsatellite.signalindustries.tiles.machines;

import com.mojang.nbt.tags.CompoundTag;
import net.minecraft.core.block.entity.TileEntity;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.world.ICarriable;
import net.minecraft.core.world.ICarrySource;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePosc;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jspecify.annotations.NonNull;
import sunsetsatellite.catalyst.core.util.Direction;
import sunsetsatellite.catalyst.core.util.TickTimer;
import sunsetsatellite.catalyst.core.util.vector.Vec3i;
import sunsetsatellite.catalyst.fluids.util.FluidStack;
import sunsetsatellite.signalindustries.SIFluids;
import sunsetsatellite.signalindustries.SIItems;
import sunsetsatellite.signalindustries.SignalIndustries;
import sunsetsatellite.signalindustries.covers.DilithiumLensCover;
import sunsetsatellite.signalindustries.interfaces.IActiveForm;
import sunsetsatellite.signalindustries.interfaces.IHasIOPreview;
import sunsetsatellite.signalindustries.interfaces.IMultiblockPart;
import sunsetsatellite.signalindustries.interfaces.IStabilizable;
import sunsetsatellite.signalindustries.tiles.base.TileEntityTieredContainer;
import sunsetsatellite.signalindustries.tiles.machines.multiblocks.TileEntityDimensionalAnchor;
import sunsetsatellite.signalindustries.util.IO;

import java.util.ArrayList;
import java.util.Random;

public class TileEntityStabilizer extends TileEntityTieredContainer implements IMultiblockPart, IHasIOPreview, IActiveForm, ICarrySource {

    public int fuelBurnTicks = 0;
    public int fuelMaxBurnTicks = 0;
    public int progressTicks = 0;
    public int progressMaxTicks = 200;
    public int efficiency = 1;
    public int speedMultiplier = 1;
    public int cost = 160;
    //public MachineRecipesBase<ArrayList<Object>, ItemStack> recipes = InfuserRecipes.instance;
    public Random random = new Random();
    public TileEntity connectedTo;
    public IO preview = IO.NONE;
    public TickTimer IOPreviewTimer = new TickTimer(this, this::disableIOPreview, 20, false);

    @Override
    public void disableIOPreview() {
        preview = IO.NONE;
    }

    @Override
    public void setTemporaryIOPreview(IO preview, int ticks) {
        IOPreviewTimer.value = ticks;
        IOPreviewTimer.max = ticks;
        IOPreviewTimer.unpause();
        this.preview = preview;
    }

    public TileEntityStabilizer() {
        fluidContents = new FluidStack[1];
        fluidCapacity = new int[1];
        fluidCapacity[0] = 4000;
        for (FluidStack ignored : fluidContents) {
            acceptedFluids.add(new ArrayList<>());
        }
        acceptedFluids.get(0).add(SIFluids.ENERGY);
        itemContents = new ItemStack[1];
        //acceptedFluids.get(1).add((BlockFluid) Block.fluidWaterFlowing);
    }

    @Override
    public void tick() {
        //worldObj.markBlockDirty(tilePos);
        IOPreviewTimer.tick();
        moveFluids();
        boolean update = false;

        if (!worldObj.isClientSide) {

            if (fuelBurnTicks > 0) {
                fuelBurnTicks--;
				if(fuelBurnTicks == 0){
					update = true;
				}
            }
            /*if (progressTicks >= 0 && canProcess()){
                update = fuel();
            }*/
            if (isBurning() && canProcess()) {
                if (progressTicks > 0) {
                    /*SignalIndustries.spawnParticle(new EntityColorParticleFX(worldObj,x+random.nextFloat(),y+random.nextFloat(),z+random.nextFloat(),0,0,0,1.0f,1.0f,0.0f,1.0f));
                    SignalIndustries.spawnParticle(new EntityColorParticleFX(worldObj,x+random.nextFloat(),y+random.nextFloat(),z+random.nextFloat(),0,0,0,1.0f,1.0f,0.0f,1.0f));*/
                    if (connectedTo instanceof IStabilizable && ((IStabilizable) connectedTo).isActive()) {
                        progressTicks--;
                        if (connectedTo instanceof TileEntityDimensionalAnchor) {
                            Vec3i pos = new Vec3i(tilePos);
                            Vec3i connectedPos = new Vec3i(connectedTo.tilePos);
                            if (pos.x > connectedPos.x) {
                                int temp = pos.x;
                                pos.x = connectedPos.x;
                                connectedPos.x = temp;
                            }
                            if (pos.z > connectedPos.z) {
                                int temp = pos.z;
                                pos.z = connectedPos.z;
                                connectedPos.z = temp;
                            }
                            for (float i = pos.x; i <= connectedPos.x; i += 0.1f) {
                                for (float k = pos.z; k <= connectedPos.z; k += 0.1f) {
                                    for (float l = 0; l < 4; l++) {
                                        //SignalIndustries.spawnParticle(new EntityColorParticleFX(worldObj,i+0.5,y+0.5,k+0.5,0,0,0,1.0f,1.0f,0.0f,1.0f,6));
                                    }
                                }
                            }
                        }
                    }
                }
                if (progressTicks <= 0) {
                    progressTicks = 0;
                    processItem();
                    update = true;
                }
            } else if (canProcess()) {
                if (connectedTo instanceof IStabilizable && ((IStabilizable) connectedTo).isActive()) {
                    fuel();
                    if (fuelBurnTicks > 0) {
                        fuelBurnTicks++;
                    }
                }
            }
        }

        if (update) {
            this.setChanged();
        }

    }

	@Override
	public void setChanged() {
		super.setChanged();
		if(worldObj != null) worldObj.markBlockDirty(tilePos);
	}

    public int getProgressScaled(int paramInt) {
        return this.progressTicks * paramInt / progressMaxTicks;
    }

    public int getBurnTimeRemainingScaled(int paramInt) {
        if (this.fuelMaxBurnTicks == 0) {
            this.fuelMaxBurnTicks = 400;
        }
        return this.fuelBurnTicks * paramInt / this.fuelMaxBurnTicks;
    }

    public boolean fuel() {
        int burn = SignalIndustries.getEnergyBurnTime(fluidContents[0]);
        if (burn > 0 && canProcess() && fluidContents[0].amount >= cost) {
            progressMaxTicks = 200 * speedMultiplier;//(itemContents[0].getItemData().getInteger("saturation") / speedMultiplier) == 0 ? 200 : (itemContents[0].getItemData().getInteger("saturation") / speedMultiplier);
            fuelMaxBurnTicks = fuelBurnTicks = burn;
            fluidContents[0].amount -= cost;
            if (fluidContents[0].amount == 0) {
                fluidContents[0] = null;
            }
            return true;
        }
        return false;
    }

    public void processItem() {
        if (canProcess() && progressTicks <= 0) {
            progressMaxTicks = 200 * speedMultiplier;
            Direction side = Direction.getDirectionFromSide(getBlockMeta());
            if (hasCover(side, DilithiumLensCover.class)) {
                progressMaxTicks = (int) Math.ceil(progressMaxTicks * 1.25f);
            }
            progressTicks = progressMaxTicks;
            itemContents[0].stackSize -= 1;
            if (itemContents[0].stackSize <= 0) {
                itemContents[0] = null;
            }
        }
    }

    public boolean canProcess() {
        return ((itemContents[0] != null && itemContents[0].getItem().equals(SIItems.dilithiumShard)) || progressTicks > 0) && ((fluidContents[0] != null && fluidContents[0].amount >= cost) || isBurning()) && connectedTo instanceof IStabilizable;

        /*if(itemContents[0] == null) {
            return false;
        } else {
            ArrayList<Object> list = new ArrayList<>();
            list.add(this.fluidContents[1]);
            list.add(this.itemContents[0]);
            list.add(this.itemContents[1]);
            ItemStack stack = recipes.getResult(list);
            return stack != null && (itemContents[2] == null || (itemContents[2].isItemEqual(stack) && (itemContents[2].stackSize < getMaxStackSize() && itemContents[2].stackSize < itemContents[2].getMaxStackSize() || itemContents[2].stackSize < stack.getMaxStackSize())));
        }*/
    }

    @Override
    public boolean isBurning() {
        return fuelBurnTicks > 0;
    }

    @Override
    public boolean isDisabled() {
        //TODO:
        return false;
    }

	@Override
	public void writeAdditionalData(@NonNull CompoundTag tag) {
		super.writeAdditionalData(tag);
		tag.putShort("BurnTime", (short) this.fuelBurnTicks);
		tag.putShort("ProcessTime", (short) this.progressTicks);
		tag.putShort("MaxBurnTime", (short) this.fuelMaxBurnTicks);
		tag.putInt("MaxProcessTime", this.progressMaxTicks);
	}

	@Override
	public void readAdditionalData(@NonNull CompoundTag tag) {
		super.readAdditionalData(tag);
		fuelBurnTicks = tag.getShort("BurnTime");
		progressTicks = tag.getShort("ProcessTime");
		progressMaxTicks = tag.getInteger("MaxProcessTime");
		fuelMaxBurnTicks = tag.getShort("MaxBurnTime");
	}

    @Override
    public boolean isConnected() {
        return connectedTo != null;
    }

    @Override
    public TileEntity getConnectedTileEntity() {
        return connectedTo;
    }

    @Override
    public boolean connect(TileEntity tileEntity) {
        connectedTo = tileEntity;
        return true;
    }

    @Override
    public IO getPreview() {
        return preview;
    }

    @Override
    public void setPreview(IO preview) {
        this.preview = preview;
    }

    @Override
    public String getNameTranslationKey() {
        return "container.signalindustries.stabilizer";
    }

	@Override
	public void sort() {

	}

	@Override
	public @NotNull ICarriable pickup(@NotNull World world, @NotNull Entity entity, @NotNull TilePosc tilePosc) {
		return super.pickup(world, entity, tilePosc);
	}
}
