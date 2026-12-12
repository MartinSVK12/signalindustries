package sunsetsatellite.signalindustries.api.impl.btwaila.tooltip;

import sunsetsatellite.signalindustries.interfaces.ITiedToOwner;
import sunsetsatellite.signalindustries.tiles.TileEntityHolographicProjector;
import sunsetsatellite.signalindustries.tiles.TileEntityOrbitalTransceiver;
import sunsetsatellite.signalindustries.tiles.TileEntitySatellite;
import toufoumaster.btwaila.gui.components.AdvancedInfoComponent;
import toufoumaster.btwaila.util.UUIDHelper;

import java.util.UUID;

import static toufoumaster.btwaila.BTWaila.translator;

public class OwnerTooltip extends SIBaseTooltip<ITiedToOwner> {
	@Override
	public void initTooltip() {
		addClass(TileEntitySatellite.class);
		addClass(TileEntityOrbitalTransceiver.class);
		addClass(TileEntityHolographicProjector.class);
	}

	@Override
	public void drawAdvancedTooltip(ITiedToOwner interfaceObject, AdvancedInfoComponent advancedInfoComponent) {
		UUID owner = interfaceObject.getOwner();
		String text = translator.translateKey("btwaila.tooltip.sign.owner").replace("{id}", owner == null ? translator.translateKey("btwaila.tooltip.sign.owner.none") : String.valueOf(UUIDHelper.getNameFromUUID(owner)));
		advancedInfoComponent.drawStringWithShadow(text, 0);
	}
}
