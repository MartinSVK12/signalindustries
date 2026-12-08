package sunsetsatellite.signalindustries.items.attachments;

import com.mojang.nbt.tags.CompoundTag;
import net.minecraft.client.Minecraft;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.item.Item;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.item.tool.*;
import net.minecraft.core.net.command.TextFormatting;
import net.minecraft.core.util.helper.Axis;
import net.minecraft.core.util.phys.HitResult;
import net.minecraft.core.world.World;
import org.jspecify.annotations.Nullable;
import org.useless.dragonfly.models.entity.StaticEntityModel;
import sunsetsatellite.catalyst.Catalyst;
import sunsetsatellite.signalindustries.SIBlocks;
import sunsetsatellite.signalindustries.SIItems;
import sunsetsatellite.signalindustries.interfaces.IPowerSuit;
import sunsetsatellite.signalindustries.invs.InventoryEnergyMaterializer;
import sunsetsatellite.signalindustries.util.AttachmentPoint;
import sunsetsatellite.signalindustries.util.Tier;
import turniplabs.halplibe.helper.EnvironmentHelper;

import java.util.List;
import java.util.Map;

import static sunsetsatellite.signalindustries.SignalIndustries.key;

public class ItemEnergyMaterializerAttachment extends ItemTieredAttachment {

	public static int BLOCK_COST = 128;
	public static int TOOL_COST = 1024;
	public static Map<Class<? extends Item>, Item> CONSTRUCTIBLE_ITEMS;

	public ItemEnergyMaterializerAttachment(String translationKey, String namespaceId, int id, List<AttachmentPoint> attachmentPoints, Tier tier) {
		super(translationKey, namespaceId, id, attachmentPoints, tier);
	}

	@Override
	public void tick(ItemStack stack, IPowerSuit signalumPowerSuit, Player player, World world, int slot) {
		ItemStack template = getItemFromSlot(0, stack);
		boolean charging = stack.getData().getBoolean("charging");
		byte charge = stack.getData().getByte("charge");
		if (charging) {
			if (charge < 100) {
				stack.getData().putByte("charge", (byte) (charge + 1));
			} else {
				if(template != null){
					CONSTRUCTIBLE_ITEMS.entrySet().stream().filter(item -> item.getKey().isInstance(template.getItem())).findFirst().ifPresent(item -> {
						stack.getData().putBoolean("charging", false);
						stack.getData().putByte("charge",(byte) 0);
						ItemStack constructedItem = item.getValue().getDefaultStack();
						player.inventory.insertItem(constructedItem, true);
					});
				}
			}

		}
	}

	@Override
	public void activate(ItemStack stack, IPowerSuit signalumPowerSuit, Player player, World world, boolean shift, boolean ctrl, boolean alt) {
		ItemStack template = getItemFromSlot(0, stack);
		int energy = signalumPowerSuit.getEnergy();
		if(template != null){
			if(template.itemID < 16384){
				if(energy >= BLOCK_COST){
					if(!EnvironmentHelper.isMultiplayerServer()){
						placeSolidifiedEnergy(signalumPowerSuit, player, world);
					}
				}
			} else if(CONSTRUCTIBLE_ITEMS.keySet().stream().anyMatch(item -> item.isInstance(template.getItem()))){
				if (!stack.getData().getBoolean("charging") && stack.getData().getByte("charge") < 100 && signalumPowerSuit.getEnergy() >= TOOL_COST) {
					stack.getData().putBoolean("charging", true);
					signalumPowerSuit.decrementEnergy(TOOL_COST);
				}
			}
		}
	}

	private static void placeSolidifiedEnergy(IPowerSuit signalumPowerSuit, Player player, World world) {
		ItemStack block = new ItemStack(SIBlocks.solidifiedEnergy);
		Minecraft mc = Minecraft.getMinecraft();
		HitResult hitResult = mc.objectMouseOver;
		if (hitResult instanceof HitResult.Tile hitTile) {
			double xPlaced;
			double yPlaced = hitTile.location.y() - hitTile.tilePos.y();
			if (hitTile.side.axis() == Axis.X) {
				xPlaced = hitTile.location.x() - hitTile.tilePos.x();
			} else if (hitTile.side.axis() == Axis.Z) {
				xPlaced = hitTile.location.z() - hitTile.tilePos.z();
			} else {
				xPlaced = hitTile.location.x() - hitTile.tilePos.x();
			}
			if (mc.playerController != null && mc.playerController.useOrPlaceItemStackOnTile(player, world, block, hitTile.tilePos, hitTile.side, xPlaced, yPlaced)) {
				signalumPowerSuit.decrementEnergy(BLOCK_COST);
				mc.playerController.swingItem(true);
			}
		}
	}

	@Override
	public void altActivate(ItemStack stack, IPowerSuit signalumPowerSuit, Player player, World world, boolean shift, boolean ctrl, boolean alt) {
		if (!world.isClientSide) {
			if (!stack.getData().getBoolean("charging")) {
				Catalyst.displayGui(player, new InventoryEnergyMaterializer(stack), player.inventory.getCurrentSlot(), true, key("gui/energy_materializer"));
			}
		}
	}

	@Override
	public void renderWhenAttached(Player player, IPowerSuit signalumPowerSuit, StaticEntityModel model, ItemStack stack) {

	}

	public @Nullable ItemStack getItemFromSlot(int id, ItemStack stack) {
		ItemStack itemStack = ItemStack.readItemStackFromNbt(stack.getData().getCompound("inventory").getCompound(String.valueOf(id)));
		return itemStack == null ? null : itemStack.itemID == 0 ? null : itemStack;
	}
}
