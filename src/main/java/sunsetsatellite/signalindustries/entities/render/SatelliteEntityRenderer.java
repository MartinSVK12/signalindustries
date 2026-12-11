package sunsetsatellite.signalindustries.entities.render;

import net.minecraft.client.render.Lighting;
import net.minecraft.client.render.block.model.BlockModel;
import net.minecraft.client.render.block.model.BlockModelDispatcher;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.renderer.GLRenderer;
import net.minecraft.client.render.tessellator.TessellatorGeneral;
import net.minecraft.core.block.Block;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;
import sunsetsatellite.signalindustries.SIBlocks;
import sunsetsatellite.signalindustries.entities.ProjectileSatellite;
import sunsetsatellite.signalindustries.render.RenderSI;

public class SatelliteEntityRenderer extends EntityRenderer<ProjectileSatellite> {
	@Override
	public void render(@NotNull TessellatorGeneral tessellator, @NonNull ProjectileSatellite entity, double x, double y, double z, float yaw, float partialTick) {
		GLRenderer.pushFrame();
		Lighting.disable();
		GLRenderer.modelM4f().translate((float) x + 0.5f, (float) y - 1.5f, (float) z + 0.5f);
		Block<?> block = SIBlocks.reinforcedSatellite;
		BlockModel<?> model = BlockModelDispatcher.getInstance().getDispatch(block);
		RenderSI.drawBlock(GLRenderer.getTessellator(),
			model,
			0, 1);
		Lighting.enableLight();
		GLRenderer.popFrame();
	}
}
