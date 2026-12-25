package sunsetsatellite.signalindustries.tiles;


import com.mojang.nbt.tags.CompoundTag;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.block.entity.TileEntity;
import net.minecraft.core.entity.EntityItem;
import net.minecraft.core.item.Item;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.player.inventory.container.Container;
import net.minecraft.core.util.phys.AABB;
import org.jetbrains.annotations.NotNull;
import org.joml.primitives.AABBd;
import org.joml.primitives.AABBdc;
import sunsetsatellite.catalyst.Catalyst;
import sunsetsatellite.catalyst.core.util.Direction;
import sunsetsatellite.catalyst.core.util.TickTimer;
import sunsetsatellite.catalyst.core.util.io.InventoryWrapper;
import sunsetsatellite.catalyst.core.util.vector.Vec3f;
import sunsetsatellite.signalindustries.covers.DilithiumLensCover;
import sunsetsatellite.signalindustries.interfaces.IBoostable;
import sunsetsatellite.signalindustries.interfaces.IBooster;
import sunsetsatellite.signalindustries.interfaces.ITiered;
import sunsetsatellite.signalindustries.invs.InventoryItemFilterChip;
import sunsetsatellite.signalindustries.items.ItemFilterChip;
import sunsetsatellite.signalindustries.tiles.conduit.TileEntityItemConduit;
import sunsetsatellite.signalindustries.tiles.machines.TileEntityBooster;
import sunsetsatellite.signalindustries.util.Tier;

import java.util.ArrayList;
import java.util.List;

public class TileEntityInserter extends TileEntity implements IBoostable {

    public static final int MAX_WORK_TICKS = 60;
    public TickTimer workTimer = new TickTimer(this, this::work, MAX_WORK_TICKS, true);
    public Direction input = Direction.Z_NEG;
    public Direction output = Direction.Z_POS;
    public float speedMultiplier = 1;
	public float baseSpeedMultiplier = 1;
    private Tier tier = Tier.PROTOTYPE;

	public InventoryItemFilterChip filter = null;

    @Override
    public void tick() {
        super.tick();
		if(worldObj == null) return;
        workTimer.tick();
        workTimer.max = (int) (MAX_WORK_TICKS / speedMultiplier + (tier.ordinal() + 1));
		if(tier == Tier.REINFORCED){
			workTimer.max = 5;
		}
        input = Direction.getDirectionFromSide(worldObj.getBlockData(tilePos));
        output = input.getOpposite();
        Block<?> block = getBlock();
        if (block != Blocks.AIR) {
			ITiered tiered = Catalyst.blockLogic(block, ITiered.class);
			if(tiered != null){
				tier = tiered.getTier();
			}
            applyModifiers();
        }
    }

	public void setFilter(ItemStack chip){
		filter = new InventoryItemFilterChip(chip.copy());
	}

	public void removeFilter(){
		filter = null;
	}

	@Override
	public void readAdditionalData(@NotNull CompoundTag compoundTag) {
		if(compoundTag.containsKey("Filter")){
			ItemStack stack = ItemStack.readItemStackFromNbt(compoundTag.getCompound("Filter"));
			if(stack != null){
				filter = new InventoryItemFilterChip(stack);
			}
		}
	}

	@Override
	public void writeAdditionalData(@NotNull CompoundTag compoundTag) {
		CompoundTag filterTag = new CompoundTag();
		if(filter != null){
			filter.container.writeToNBT(filterTag);
		}
		compoundTag.put("Filter", filterTag);
	}

	public void applyModifiers() {
		speedMultiplier = baseSpeedMultiplier;
		for (Direction dir : Direction.values()) {
			TileEntity tile = dir.getTileEntity(worldObj, this);
			if (tile instanceof IBooster booster) {
				if (booster.isBurning()) {
					int meta = tile.getBlockMeta();
					Direction side = Direction.getDirectionFromSide(meta);
					if (side.getOpposite() == dir) {
						if (booster.getTier() == Tier.BASIC) {
							speedMultiplier = baseSpeedMultiplier * 1.5f;
							//yield = 1.05f;
							if (booster.hasCover(side, DilithiumLensCover.class)) {
								speedMultiplier = baseSpeedMultiplier * 1.75f;
								//yield = 1.15f;
							}
						} else if (booster.getTier() == Tier.REINFORCED) {
							speedMultiplier = baseSpeedMultiplier * 2;
							//yield = 1.25f;
							if (booster.hasCover(side, DilithiumLensCover.class)) {
								speedMultiplier = baseSpeedMultiplier * 2.5f;
								//yield = 1.35f;
							}
						} else if (booster.getTier() == Tier.AWAKENED) {
							speedMultiplier = baseSpeedMultiplier * 3;
							//yield = 2f;
							if (booster.hasCover(side, DilithiumLensCover.class)) {
								speedMultiplier = baseSpeedMultiplier * 4f;
								//yield = 2.1f;
							}
						}
					}
				}
			}
		}
	}

    public void work() {
        TileEntity inv = input.getTileEntity(worldObj, this);
        TileEntity pipe = output.getTileEntity(worldObj, this);
        if (getBlock() == Blocks.AIR) return;
        AABBdc aabb = getBlock().getSelectionAABB(worldObj, tilePos).translate(input.getVecF().x, input.getVecF().y, input.getVecF().z, new AABBd());
        List<EntityItem> items = new ArrayList<>(worldObj.getEntitiesWithinAABB(EntityItem.class, aabb));
        if (pipe instanceof TileEntityItemConduit && (inv instanceof Container || inv instanceof TileEntityStorageContainer)) {
            if (inv instanceof Container) {
                int slot = -1;
                for (int i = 0; i < ((Container) inv).getContainerSize(); i++) {
                    ItemStack stack = ((Container) inv).getItem(i);
                    if (stack == null) {
                        continue;
                    }
					if(filter == null || filter.matches(stack)) {
						slot = i;
						break;
					}
                }
                if (slot == -1) {
                    return;
                }
                int maxSplit = (int) Math.min(64, (4 * speedMultiplier) * (tier.ordinal() + 1));
				if(tier == Tier.REINFORCED){
					maxSplit = 64;
				}
                ItemStack stack = ((Container) inv).getItem(slot);
                if (stack == null) return;
                InventoryWrapper wrapper = new InventoryWrapper((Container) inv);

                ItemStack toInsert = wrapper.removeUntil(stack.itemID, stack.getMetadata(), maxSplit, stack.getData(), false, false);

                boolean success = ((TileEntityItemConduit) pipe).addItem(toInsert, output.getOpposite());
                if (!success) {
                    ItemStack leftovers = wrapper.add(toInsert);
                    if (leftovers != null) {
                        Vec3f vec = new Vec3f(tilePos).add(Direction.getDirectionFromSide(worldObj.getBlockData(tilePos)).getVecF()).add(0.5f);
                        EntityItem entityitem = new EntityItem(worldObj, vec.x, vec.y, vec.z, leftovers);
                        worldObj.entityJoinedWorld(entityitem);
                    }
                }
            } else {
                TileEntityStorageContainer container = (TileEntityStorageContainer) inv;
                int maxSplit = (int) Math.min(64, (4 * speedMultiplier) * (tier.ordinal() + 1));
				if(tier == Tier.REINFORCED){
					maxSplit = 64;
				}
                ItemStack stack = container.extractStack(maxSplit);
                if (stack != null) {
					if(filter == null || filter.matches(stack)){
						boolean success = ((TileEntityItemConduit) pipe).addItem(stack, output.getOpposite());
						if (!success) {
							Vec3f vec = new Vec3f(tilePos).add(Direction.getDirectionFromSide(worldObj.getBlockData(tilePos)).getVecF()).add(0.5f);
							EntityItem entityitem = new EntityItem(worldObj, vec.x, vec.y, vec.z, stack);
							worldObj.entityJoinedWorld(entityitem);
						}
					}
                }
            }
        } else if (pipe instanceof TileEntityItemConduit && !items.isEmpty()) {
            EntityItem item = items.get(0);
			if(item == null || item.item == null) return;
			if (filter != null && !filter.matches(item.item)) return;
			ItemStack split;
			int maxSplit = (int) Math.min(64, (4 * speedMultiplier) * (tier.ordinal() + 1));
			if(tier == Tier.REINFORCED){
				maxSplit = 64;
			}
            if (item.item.stackSize >= maxSplit) {
                split = item.item.splitStack(maxSplit);
            } else {
                split = item.item.splitStack(item.item.stackSize);
            }
            boolean success = ((TileEntityItemConduit) pipe).addItem(split, output.getOpposite());
            if (!success) {
                item.item.stackSize += split.stackSize;
            } else {
                if (item.item.itemID < 16384) {
                    for (int i = 0; i < 4; i++) {
                        //SignalIndustries.spawnParticle(new EntityDiggingFX(worldObj, item.x, item.y, item.z, 0,0,0, Block.getBlock(item.item.itemID),0, item.item.getMetadata()));
                    }
                } else {
                    for (int i = 0; i < 4; i++) {
                        //SignalIndustries.spawnParticle(new EntityDiggingFX(worldObj, item.x, item.y, item.z, 0,0,0, getBlockType(),0, item.item.getMetadata()));
                    }
                }
            }
        }
    }


}
