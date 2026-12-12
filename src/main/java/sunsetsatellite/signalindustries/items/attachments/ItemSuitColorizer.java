package sunsetsatellite.signalindustries.items.attachments;

import net.minecraft.core.entity.player.Player;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.util.helper.Side;
import net.minecraft.core.world.World;
import org.jetbrains.annotations.Nullable;
import org.useless.dragonfly.models.entity.StaticEntityModel;
import sunsetsatellite.catalyst.core.util.vector.Vec3i;
import sunsetsatellite.signalindustries.interfaces.IPowerSuit;
import sunsetsatellite.signalindustries.util.AttachmentPoint;
import sunsetsatellite.signalindustries.util.Tier;

import java.util.List;

public class ItemSuitColorizer extends ItemTieredAttachment {

	public final String path;
	public final String wingsPath;

	public ItemSuitColorizer(String translationKey, String namespaceId, int id, List<AttachmentPoint> attachmentPoints, Tier tier, String path) {
		super(translationKey, namespaceId, id, attachmentPoints, tier);
		this.path = path;
		this.wingsPath = "/assets/signalindustries/textures/attachments/wings";
	}

	public ItemSuitColorizer(String translationKey, String namespaceId, int id, List<AttachmentPoint> attachmentPoints, Tier tier, String path, String wingsPath) {
		super(translationKey, namespaceId, id, attachmentPoints, tier);
		this.path = path;
		this.wingsPath = wingsPath;
	}

	@Override
	public void tick(ItemStack stack, IPowerSuit signalumPowerSuit, Player player, World world, int slot) {

	}

	@Override
	public void activate(ItemStack stack, IPowerSuit signalumPowerSuit, Player player, World world, boolean shift, boolean ctrl, boolean alt, @Nullable Vec3i position, @Nullable Side side) {

	}

	@Override
	public void altActivate(ItemStack stack, IPowerSuit signalumPowerSuit, Player player, World world, boolean shift, boolean ctrl, boolean alt, @Nullable Vec3i position, @Nullable Side side) {

	}

	@Override
	public void renderWhenAttached(Player player, IPowerSuit signalumPowerSuit, StaticEntityModel model, ItemStack stack) {

	}
}
