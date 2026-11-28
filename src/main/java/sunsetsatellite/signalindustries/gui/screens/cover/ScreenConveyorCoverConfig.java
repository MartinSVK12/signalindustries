package sunsetsatellite.signalindustries.gui.screens.cover;

import com.mojang.nbt.tags.CompoundTag;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ButtonElement;
import net.minecraft.client.gui.ItemElement;
import net.minecraft.client.gui.TooltipElement;
import net.minecraft.client.gui.container.ScreenContainerAbstract;
import net.minecraft.client.option.GameSettings;
import net.minecraft.client.option.enums.DescriptionPromptEnum;
import net.minecraft.client.render.renderer.GLRenderer;
import net.minecraft.client.render.renderer.State;
import net.minecraft.client.render.texture.Texture;
import net.minecraft.core.block.entity.TileEntity;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.player.inventory.container.ContainerInventory;
import org.jetbrains.annotations.NotNull;
import org.lwjgl.input.Keyboard;
import sunsetsatellite.catalyst.core.util.Direction;
import sunsetsatellite.catalyst.core.util.mp.PacketScreenAction;
import sunsetsatellite.catalyst.core.util.vector.Vec3i;
import sunsetsatellite.catalyst.fluids.impl.tile.TileEntityFluidItemContainer;
import sunsetsatellite.signalindustries.covers.ConveyorCover;
import sunsetsatellite.signalindustries.covers.RedstoneCover;
import sunsetsatellite.signalindustries.gui.menus.MenuCover;
import sunsetsatellite.signalindustries.mp.message.NetworkMessageRedstoneCoverSetFilter;
import sunsetsatellite.signalindustries.tiles.base.TileEntityCoverable;
import sunsetsatellite.signalindustries.tiles.base.TileEntityTieredMachineBase;
import turniplabs.halplibe.helper.EnvironmentHelper;
import turniplabs.halplibe.helper.network.NetworkHandler;

public class ScreenConveyorCoverConfig extends ScreenContainerAbstract {

    public ConveyorCover cover;
    public Player player;
    public TileEntityTieredMachineBase tile;

    public ItemElement guiRenderItem;
    public TooltipElement TooltipElement;

    public ScreenConveyorCoverConfig(ContainerInventory playerInv, TileEntity tile, CompoundTag data) {
        super(new MenuCover(playerInv, (TileEntityFluidItemContainer) tile, data));
        this.xSize = 176;
        this.ySize = 166;
        this.player = playerInv.player;
        this.tile = (TileEntityTieredMachineBase) tile;
        this.cover = (ConveyorCover) ((TileEntityCoverable) tile).getCovers().get(Direction.values()[data.getInteger("side")]);
        Minecraft mc = Minecraft.getMinecraft();
        guiRenderItem = new ItemElement(mc);
        TooltipElement = new TooltipElement(mc);
    }

    protected void drawGuiContainerBackgroundLayer(float f) {
        @NotNull Texture i = mc.textureManager.loadTexture("/assets/signalindustries/textures/gui/container/blank.png");
		GLRenderer.setColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        mc.textureManager.bindTexture(i);
        int j = (width - xSize) / 2;
        int k = (height - ySize) / 2;
        drawTexturedModalRect(j, k, 0, 0, xSize, ySize);
    }

    protected void drawGuiContainerForegroundLayer() {
        drawStringNoShadow(fontRenderer,"Configure: Conveyor", 45, 6, 0xFF404040);
        drawStringNoShadow(fontRenderer,"Slot", 8, 8, 0x404040);
        if (cover.externalActiveSlot == -1) {
            drawStringNoShadow(fontRenderer,"Any", 10, 42, 0x404040);
        } else {
            drawStringNoShadow(fontRenderer,String.valueOf(cover.externalActiveSlot), 10, 42, 0x404040);
        }
    }

    @Override
    public void init() {
        super.init();
        buttons.add(new ButtonElement(0, Math.round((float) width / 2 - 80), Math.round((float) height / 2 - 65), 20, 20, "+"));
        buttons.add(new ButtonElement(1, Math.round((float) width / 2 - 80), Math.round((float) height / 2 - 30), 20, 20, "-"));
    }

    @Override
    protected void buttonClicked(ButtonElement button) {
        if (!button.enabled) {
            return;
        }
		if (button.id == 0) {
			cover.externalActiveSlot++;
		}
        if (button.id == 1) {
            if (cover.externalActiveSlot >= 0) cover.externalActiveSlot--;
        }
        if (EnvironmentHelper.isMultiplayerClient()) {
            NetworkHandler.sendToServer(new PacketScreenAction(button.id, 0, TileEntityCoverable.CHANNEL_COVERS_START + cover.getDir().getSideNumber(), new Vec3i(tile.tilePos), tile.getClass()));
        }
    }

}
