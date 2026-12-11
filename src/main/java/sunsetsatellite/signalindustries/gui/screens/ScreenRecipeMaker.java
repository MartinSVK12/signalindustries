package sunsetsatellite.signalindustries.gui.screens;

import net.minecraft.client.gui.ButtonElement;
import net.minecraft.client.render.renderer.GLRenderer;
import net.minecraft.core.block.entity.TileEntity;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.lang.I18n;
import net.minecraft.core.player.inventory.container.ContainerInventory;
import org.jetbrains.annotations.NotNull;
import sunsetsatellite.catalyst.Catalyst;
import sunsetsatellite.catalyst.fluids.impl.ScreenFluid;
import sunsetsatellite.catalyst.fluids.impl.tile.TileEntityFluidItemContainer;
import sunsetsatellite.signalindustries.gui.menus.MenuRecipeMaker;
import sunsetsatellite.signalindustries.tiles.TileEntityRecipeMaker;

public class ScreenRecipeMaker extends ScreenFluid {

	public Player player;
	public TileEntityRecipeMaker tile;

    public ScreenRecipeMaker(ContainerInventory inv, TileEntity tile) {
        super(new MenuRecipeMaker(inv, (TileEntityFluidItemContainer) tile));
		this.player = inv.player;
		this.tile = (TileEntityRecipeMaker) tile;
    }

	@Override
	public void init() {
		super.init();
		int x = (this.width - this.xSize) / 2;
		int y = (this.height - this.ySize) / 2;
		buttons.clear();
		buttons.add(new ButtonElement(0, x + 100, y + 60, 60,20,"Make"));
	}

	@Override
	protected void buttonClicked(@NotNull ButtonElement button) {
		super.buttonClicked(button);
		if(!button.enabled) return;
		if(button.id == 0)
		{
			tile.makeRecipe();
		}
	}

	@Override
    protected void drawGuiContainerForegroundLayer() {
		drawStringCenteredNoShadow(fontRenderer, Catalyst.translateNameKey(tile.getNameTranslationKey()), 90, 6, 0x404040);
        drawStringNoShadow(this.fontRenderer, I18n.getInstance().translateKey("gui.crafting.label.inventory"), 8, (this.ySize - 96) + 2, 0x404040);
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTick) {
        GLRenderer.setColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.mc.textureManager.loadTexture("/assets/minecraft/textures/gui/container/crafting.png").bind();
        int left = (this.width - this.xSize) / 2;
        int top = (this.height - this.ySize) / 2;
        drawTexturedModalRect(left, top, 0, 0, this.xSize, this.ySize);
    }
}
