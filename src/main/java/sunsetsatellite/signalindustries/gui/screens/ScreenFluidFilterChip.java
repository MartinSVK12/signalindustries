package sunsetsatellite.signalindustries.gui.screens;

import net.minecraft.client.render.renderer.GLRenderer;
import net.minecraft.client.render.texture.Texture;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.player.inventory.container.ContainerInventory;
import sunsetsatellite.catalyst.Catalyst;
import sunsetsatellite.catalyst.fluids.impl.ScreenFluid;
import sunsetsatellite.signalindustries.gui.menus.MenuFluidFilterChip;
import sunsetsatellite.signalindustries.gui.menus.MenuItemFilterChip;
import sunsetsatellite.signalindustries.items.ItemFilterChip;
import sunsetsatellite.signalindustries.items.ItemFluidFilterChip;
import sunsetsatellite.signalindustries.util.InventorySerializer;

public class ScreenFluidFilterChip extends ScreenFluid {

    public int slotIndex;
    public boolean isArmor;
    public ItemStack stack;
    public Player player;

    public ScreenFluidFilterChip(ContainerInventory inventoryPlayer, int slotIndex, boolean isArmor) {
        super(new MenuFluidFilterChip(inventoryPlayer, slotIndex, isArmor));
        this.slotIndex = slotIndex;
        this.isArmor = isArmor;
        this.player = inventoryPlayer.player;
		this.stack = inventoryPlayer.getItem(slotIndex);
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float f) {
        super.drawGuiContainerBackgroundLayer(f);
        Texture bg = this.mc.textureManager.loadTexture("/assets/signalindustries/textures/gui/container/blank.png");
        GLRenderer.setColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.mc.textureManager.bindTexture(bg);
        int x = (this.width - this.xSize) / 2;
        int y = (this.height - this.ySize) / 2;
        this.drawTexturedModalRect(x, y, 0, 0, this.xSize, this.ySize);
		bg = this.mc.textureManager.loadTexture("/assets/catalyst-screens/textures/gui/sprites/slot.png");
		this.mc.textureManager.bindTexture(bg);
		int numberOfRows = 1;
		int i = (numberOfRows - 4) * 18;
		for (int j = 0; j < numberOfRows; j++) {
			for (int i1 = 0; i1 < 9; i1++) {
				this.drawTexturedModalRect(x+7 + i1 * 18, y+17 + j * 18, 0, 0, 18, 18,1/18f,1/18f);
				//addSlot(new Slot(itemInventory, ));
			}

		}
    }

    protected void drawGuiContainerForegroundLayer() {
        super.drawGuiContainerForegroundLayer();
        int color = 0xFF404040;
		String name = Catalyst.translateNameKey(fluidSlots.itemInventory.getNameTranslationKey());
		drawStringCenteredNoShadow(fontRenderer, name, 90, 6, color);
    }

    @Override
    public void removed() {
        super.removed();
		this.stack = player.inventory.getItem(slotIndex);
        InventorySerializer.saveInvToNBT(stack, fluidSlots.itemInventory, ItemFluidFilterChip.class);
    }
}
