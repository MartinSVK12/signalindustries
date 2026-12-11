package sunsetsatellite.signalindustries.gui.screens.composed;

import net.minecraft.client.render.texture.Texture;
import net.minecraft.core.player.inventory.container.ContainerInventory;
import sunsetsatellite.catalyst.Catalyst;
import sunsetsatellite.catalyst.screens.component.ButtonComponent;
import sunsetsatellite.catalyst.screens.component.ImageComponent;
import sunsetsatellite.catalyst.screens.component.TextComponent;
import sunsetsatellite.catalyst.screens.screen.ScreenComposedContainer;
import sunsetsatellite.signalindustries.gui.menus.MenuMachine;
import sunsetsatellite.signalindustries.gui.menus.MenuOrbitalTransceiver;
import sunsetsatellite.signalindustries.mp.message.NetworkMessageOrbitalTransceiverConfig;
import sunsetsatellite.signalindustries.tiles.TileEntityOrbitalTransceiver;
import turniplabs.halplibe.helper.EnvironmentHelper;
import turniplabs.halplibe.helper.network.NetworkHandler;

import static sunsetsatellite.signalindustries.SignalIndustries.scene;

public class ScreenOrbitalTransceiver extends ScreenComposedContainer {

	public TileEntityOrbitalTransceiver tile;

	public ScreenOrbitalTransceiver(ContainerInventory playerInv, TileEntityOrbitalTransceiver inv) {
		super(new MenuOrbitalTransceiver(playerInv, inv), scene("orbital_transceiver"));
		this.tile = inv;
		TextComponent name = get("machineName");
		ImageComponent background = get("background");
		name.text = Catalyst.translateNameKey((inv.getNameTranslationKey()));
		name.color = inv.getTier().getAltColor();
		switch (inv.getTier()) {
			case PROTOTYPE, INFINITE -> {
				background.changeImage("/assets/signalindustries/textures/gui/container/prototype_gui.png");
			}
			case BASIC -> {
				background.changeImage("/assets/signalindustries/textures/gui/container/basic_gui.png");
			}
			case REINFORCED -> {
				background.changeImage("/assets/signalindustries/textures/gui/container/reinforced_gui.png");
			}
			case AWAKENED -> {
				background.changeImage("/assets/signalindustries/textures/gui/container/awakened_gui.png");
			}
		}
		ButtonComponent onOff = get("onOffButton");
		ButtonComponent privacy = get("privacyButton");
		ButtonComponent io = get("ioButton");
		ButtonComponent freqUp = get("freqUpButton");
		ButtonComponent freqDown = get("freqDownButton");
		onOff.buttonClicked.connect((s, clicked)->{
			tile.disabled = !tile.disabled;
			if(EnvironmentHelper.isMultiplayerClient()) NetworkHandler.sendToServer(new NetworkMessageOrbitalTransceiverConfig(tile.getPosition(), tile.disabled, tile.receiving, tile.privateFreq, tile.frequency, true));
			tile.reconnect();
		});
		privacy.buttonClicked.connect((s, clicked)->{
			tile.privateFreq = !tile.privateFreq;
			if(EnvironmentHelper.isMultiplayerClient()) NetworkHandler.sendToServer(new NetworkMessageOrbitalTransceiverConfig(tile.getPosition(), tile.disabled, tile.receiving, tile.privateFreq, tile.frequency, false));
		});
		freqUp.buttonClicked.connect((s, clicked)->{
			tile.frequency++;
			if(EnvironmentHelper.isMultiplayerClient()) NetworkHandler.sendToServer(new NetworkMessageOrbitalTransceiverConfig(tile.getPosition(), tile.disabled, tile.receiving, tile.privateFreq, tile.frequency, false));
		});
		freqDown.buttonClicked.connect((s, clicked)->{
			tile.frequency--;
			if(EnvironmentHelper.isMultiplayerClient()) NetworkHandler.sendToServer(new NetworkMessageOrbitalTransceiverConfig(tile.getPosition(), tile.disabled, tile.receiving, tile.privateFreq, tile.frequency, false));
		});
		io.buttonClicked.connect((s, clicked)->{
			tile.receiving = !tile.receiving;
			if(EnvironmentHelper.isMultiplayerClient()) NetworkHandler.sendToServer(new NetworkMessageOrbitalTransceiverConfig(tile.getPosition(), tile.disabled, tile.receiving, tile.privateFreq, tile.frequency, false));
		});

	}

	@Override
	public void render(int mx, int my, float partialTick) {
		super.render(mx, my, partialTick);
		ButtonComponent onOff = get("onOffButton");
		ButtonComponent privacy = get("privacyButton");
		ButtonComponent io = get("ioButton");
		TextComponent freq = get("frequency");
		TextComponent status = get("status");
		onOff.text.text = tile.disabled ? "OFF" : "ON";
		privacy.text.text = tile.privateFreq ? "Private" : "Public";
		freq.text = String.valueOf(tile.frequency);
		io.text.text = tile.receiving ? "Receive" : "Send";
		status.color = tile.disabled ? 0xFFFFFF : tile.satellite == null ? 0xFF0000 : 0x00FF00;
		status.text = tile.disabled ? "Disabled" : tile.satellite == null ? "Out of range!" : "Connected!";
	}
}
