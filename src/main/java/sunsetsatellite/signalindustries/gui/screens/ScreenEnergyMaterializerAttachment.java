package sunsetsatellite.signalindustries.gui.screens;

import net.minecraft.client.render.renderer.GLRenderer;
import net.minecraft.client.render.texture.Texture;
import net.minecraft.client.render.texture.stitcher.IconCoordinate;
import net.minecraft.client.render.texture.stitcher.TextureRegistry;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.net.command.TextFormatting;
import net.minecraft.core.player.inventory.container.ContainerInventory;
import sunsetsatellite.catalyst.Catalyst;
import sunsetsatellite.catalyst.fluids.impl.ScreenFluid;
import sunsetsatellite.signalindustries.SIBlocks;
import sunsetsatellite.signalindustries.gui.menus.MenuEnergyMaterializerAttachment;
import sunsetsatellite.signalindustries.gui.menus.MenuPulsarAttachment;
import sunsetsatellite.signalindustries.interfaces.IPlayerPowerSuit;
import sunsetsatellite.signalindustries.items.attachments.ItemEnergyMaterializerAttachment;
import sunsetsatellite.signalindustries.util.InventorySerializer;

public class ScreenEnergyMaterializerAttachment extends ScreenFluid {

    public int slotIndex;
    public boolean isArmor;
    public ItemStack item;
    public Player player;

    public ScreenEnergyMaterializerAttachment(ContainerInventory inventoryPlayer, int slotIndex, boolean isArmor) {
        super(new MenuEnergyMaterializerAttachment(inventoryPlayer, slotIndex, isArmor));
        this.slotIndex = slotIndex;
        this.isArmor = isArmor;
        this.player = inventoryPlayer.player;
        if (isArmor) {
            this.item = ((IPlayerPowerSuit<?>) inventoryPlayer.player).getPowerSuit().getAttachmentClass(ItemEnergyMaterializerAttachment.class);
        } else {
            this.item = inventoryPlayer.getItem(slotIndex);
        }
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float f) {
        super.drawGuiContainerBackgroundLayer(f);
        Texture bg = this.mc.textureManager.loadTexture("/assets/signalindustries/textures/gui/container/reinforced_item_ui.png");
        GLRenderer.setColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.mc.textureManager.bindTexture(bg);
        int x = (this.width - this.xSize) / 2;
        int y = (this.height - this.ySize) / 2;
        this.drawTexturedModalRect(x, y, 0, 0, this.xSize, this.ySize);
	}

    protected void drawGuiContainerForegroundLayer() {
        super.drawGuiContainerForegroundLayer();
		int color = 0xFFFF0000;
		String name = Catalyst.translateNameKey(fluidSlots.itemInventory.getNameTranslationKey());
		drawStringCenteredShadow(fontRenderer, name, 90, 8, color);
		ItemStack template = fluidSlots.itemInventory.getItem(0);
	    if(template != null && template.itemID < 16384){
			drawStringCenteredShadow(fontRenderer, "Will make: "+ SIBlocks.solidifiedEnergy.getDefaultStack().getDisplayName(), 90, 64, 0xFF00FF00);
			drawStringCenteredShadow(fontRenderer, "Cost: "+ TextFormatting.RED+ItemEnergyMaterializerAttachment.BLOCK_COST, 128, 38, 0xFFFFFFFF);
		} else if(template == null){
			drawStringCenteredShadow(fontRenderer, "Insert block or tool.", 90, 64, 0xFFFFFFFF);
		} else {
			ItemEnergyMaterializerAttachment.CONSTRUCTIBLE_ITEMS.entrySet().stream().filter(item -> item.getKey().isInstance(template.getItem())).findFirst().ifPresentOrElse(item -> {
				ItemStack constructedItem = item.getValue().getDefaultStack();
				drawStringCenteredShadow(fontRenderer, "Will make: "+ constructedItem.getDisplayName(), 90, 64, 0xFF00FF00);
				drawStringCenteredShadow(fontRenderer, "Cost: "+ TextFormatting.RED+ItemEnergyMaterializerAttachment.TOOL_COST, 128, 38, 0xFFFFFFFF);
			}, () -> {
				drawStringCenteredShadow(fontRenderer, "Invalid item.", 90, 64, 0xFFFF0000);
			});
		}
    }

    @Override
    public void removed() {
        super.removed();
        if (isArmor) {
            this.item = ((IPlayerPowerSuit<?>) player).getPowerSuit().getAttachmentClass(ItemEnergyMaterializerAttachment.class);
        } else {
            this.item = player.inventory.getItem(slotIndex);
        }
        InventorySerializer.saveInvToNBT(item, fluidSlots.itemInventory, ItemEnergyMaterializerAttachment.class);
    }
}
