package sunsetsatellite.signalindustries.items.attachments;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.controller.PlayerController;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.item.Item;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.util.helper.Side;
import net.minecraft.core.world.World;
import net.minecraft.server.entity.player.PlayerServer;
import net.minecraft.server.world.ServerPlayerController;
import org.jspecify.annotations.Nullable;
import org.useless.dragonfly.models.entity.StaticEntityModel;
import sunsetsatellite.catalyst.Catalyst;
import sunsetsatellite.catalyst.core.util.vector.Vec3i;
import sunsetsatellite.signalindustries.SIBlocks;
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
	public void activate(ItemStack stack, IPowerSuit signalumPowerSuit, Player player, World world, boolean shift, boolean ctrl, boolean alt, @Nullable Vec3i position, @Nullable Side side) {
		ItemStack template = getItemFromSlot(0, stack);
		int energy = signalumPowerSuit.getEnergy();
		if(template != null){
			if(template.itemID < 16384){
				if(energy >= BLOCK_COST){
					if(position != null && side != null){
						placeSolidifiedEnergy(signalumPowerSuit, player, world, position, side);
					}
					/*if(!EnvironmentHelper.isMultiplayerServer()){
						placeSolidifiedEnergy(signalumPowerSuit, player, world);
					} else {
						((PlayerServer) player).playerController.useOrPlaceItemStackOnTile()
					}*/
				}
			} else if(CONSTRUCTIBLE_ITEMS.keySet().stream().anyMatch(item -> item.isInstance(template.getItem()))){
				if (!stack.getData().getBoolean("charging") && stack.getData().getByte("charge") < 100 && signalumPowerSuit.getEnergy() >= TOOL_COST) {
					stack.getData().putBoolean("charging", true);
					signalumPowerSuit.decrementEnergy(TOOL_COST);
				}
			}
		}
	}

	private static void placeSolidifiedEnergy(IPowerSuit signalumPowerSuit, Player player, World world, Vec3i position, Side side) {
		ItemStack block = new ItemStack(SIBlocks.solidifiedEnergy);
		if(EnvironmentHelper.isMultiplayerServer()) {
			ServerPlayerController controller = ((PlayerServer) player).playerController;
			if (controller != null && controller.useOrPlaceItemStackOnTile(player, world, block, position.x, position.y, position.z, side, 0, 0)) {
				signalumPowerSuit.decrementEnergy(BLOCK_COST);
			}
		} else {
			PlayerController controller = Minecraft.getMinecraft().playerController;
			if (controller != null && controller.useOrPlaceItemStackOnTile(player, world, block, position.tilePos(), side, 0, 0)) {
				signalumPowerSuit.decrementEnergy(BLOCK_COST);
				controller.swingItem(true);
			}
		}

	}

	@Override
	public void altActivate(ItemStack stack, IPowerSuit signalumPowerSuit, Player player, World world, boolean shift, boolean ctrl, boolean alt, @org.jetbrains.annotations.Nullable Vec3i position, @org.jetbrains.annotations.Nullable Side side) {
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
