package sunsetsatellite.signalindustries.gui.screens;

import net.minecraft.client.gui.ButtonElement;
import net.minecraft.client.gui.TextFieldElement;
import net.minecraft.client.render.renderer.GLRenderer;
import net.minecraft.client.render.texture.Texture;
import net.minecraft.core.block.entity.TileEntity;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.player.inventory.container.ContainerInventory;
import org.lwjgl.input.Keyboard;
import sunsetsatellite.catalyst.Catalyst;
import sunsetsatellite.catalyst.fluids.impl.ScreenFluid;
import sunsetsatellite.catalyst.fluids.impl.tile.TileEntityFluidItemContainer;
import sunsetsatellite.signalindustries.gui.menus.MenuHolographicProjector;
import sunsetsatellite.signalindustries.mp.message.NetworkMessageHolographicProjectorData;
import sunsetsatellite.signalindustries.tiles.TileEntityHolographicProjector;
import turniplabs.halplibe.helper.EnvironmentHelper;
import turniplabs.halplibe.helper.network.NetworkHandler;

import java.util.ArrayList;
import java.util.List;

public class ScreenHolographicProjector extends ScreenFluid {

	public Player player;
	public TileEntityHolographicProjector tile;

	public TextFieldElement text;
	public TextFieldElement color;
	public TextFieldElement rotX;
	public TextFieldElement rotY;

	public TextFieldElement rotZ;

	public List<TextFieldElement> textFields;

	public ScreenHolographicProjector(ContainerInventory inv, TileEntity tile) {
		super(new MenuHolographicProjector(inv, (TileEntityFluidItemContainer) tile));
		this.tile = (TileEntityHolographicProjector) tile;
		this.player = inv.player;
	}

	@Override
	protected void drawGuiContainerBackgroundLayer(float f) {
		super.drawGuiContainerBackgroundLayer(f);
		Texture bg = this.mc.textureManager.loadTexture("/assets/signalindustries/textures/gui/container/static/reinforced_gui_base.png");
		GLRenderer.setColor4f(1.0F, 1.0F, 1.0F, 1.0F);
		this.mc.textureManager.bindTexture(bg);
		int x = (this.width - this.xSize) / 2;
		int y = (this.height - this.ySize) / 2;
		this.drawTexturedModalRect(x, y, 0, 0, this.xSize, this.ySize);
		textFields.forEach(TextFieldElement::drawTextBox);
		bg = this.mc.textureManager.loadTexture("/assets/catalyst-screens/textures/gui/sprites/slot.png");
		this.mc.textureManager.bindTexture(bg);
		this.drawTexturedModalRect(x+119, y+19, 0, 0, 18, 18,1/18f,1/18f);
	}

	@Override
	protected void drawGuiContainerForegroundLayer() {
		super.drawGuiContainerForegroundLayer();
		int color = 0xFFFF0000;
		drawStringCenteredShadow(fontRenderer, Catalyst.translateNameKey(tile.getNameTranslationKey()), 90, 6, color);
	}

	@Override
	public void init() {
		if(textFields == null) textFields = new ArrayList<>();
		int x = (this.width - this.xSize) / 2;
		int y = (this.height - this.ySize) / 2;
		text = new TextFieldElement(this, fontRenderer, x + 10, y + 20, 100, 10,tile.text,"Text");
		color = new TextFieldElement(this, fontRenderer, x + 10, y + 40, 100, 10, String.format("%X",tile.color),"Color");
		rotX = new TextFieldElement(this, fontRenderer, x + 10, y + 60, 30, 10, String.valueOf(tile.rotation.x),"Rotation X");
		rotY = new TextFieldElement(this, fontRenderer, x + 40, y + 60, 30, 10, String.valueOf(tile.rotation.y),"Rotation Y");
		rotZ = new TextFieldElement(this, fontRenderer, x + 70, y + 60, 30, 10, String.valueOf(tile.rotation.z),"Rotation Z");
		textFields.clear();
		textFields.add(text);
		textFields.add(color);
		textFields.add(rotX);
		textFields.add(rotY);
		textFields.add(rotZ);
		text.setTextChangeListener((field)->{
			tile.text = field.getText();
			if(EnvironmentHelper.isMultiplayerClient()) NetworkHandler.sendToServer(new NetworkMessageHolographicProjectorData(tile.getPosition(), tile.text, tile.color, tile.rotation));
		});
		color.setTextChangeListener((field)->{
			tile.color = Catalyst.parseIntSafe(field.getText(),16);
			if(EnvironmentHelper.isMultiplayerClient()) NetworkHandler.sendToServer(new NetworkMessageHolographicProjectorData(tile.getPosition(), tile.text, tile.color, tile.rotation));
		});
		rotX.setTextChangeListener((field)->{
			tile.rotation.x = Catalyst.parseDoubleSafe(field.getText());
			if(EnvironmentHelper.isMultiplayerClient()) NetworkHandler.sendToServer(new NetworkMessageHolographicProjectorData(tile.getPosition(), tile.text, tile.color, tile.rotation));
		});
		rotY.setTextChangeListener((field)->{
			tile.rotation.y = Catalyst.parseDoubleSafe(field.getText());
			if(EnvironmentHelper.isMultiplayerClient()) NetworkHandler.sendToServer(new NetworkMessageHolographicProjectorData(tile.getPosition(), tile.text, tile.color, tile.rotation));
		});
		rotZ.setTextChangeListener((field)->{
			tile.rotation.z = Catalyst.parseDoubleSafe(field.getText());
			if(EnvironmentHelper.isMultiplayerClient()) NetworkHandler.sendToServer(new NetworkMessageHolographicProjectorData(tile.getPosition(), tile.text, tile.color, tile.rotation));
		});
		super.init();
	}

	@Override
	public void mouseClicked(int mx, int my, int buttonNum) {
		textFields.forEach(field -> field.mouseClicked(mx, my, buttonNum));
		super.mouseClicked(mx, my, buttonNum);
	}

	@Override
	public void keyPressed(char c, int i, int mouseX, int mouseY) {
		for (TextFieldElement field : textFields) {
			if(field.isFocused){
				Keyboard.enableRepeatEvents(true);
				if (c == Keyboard.KEY_ESCAPE) {
					Keyboard.enableRepeatEvents(false);
					field.setFocused(false);
				} else field.textboxKeyTyped(c, i);
				return;
			}
		}
		super.keyPressed(c, i, mouseX, mouseY);
	}

	@Override
	protected void buttonClicked(ButtonElement button) {
		if (!button.enabled) return;
		super.buttonClicked(button);
	}
}
