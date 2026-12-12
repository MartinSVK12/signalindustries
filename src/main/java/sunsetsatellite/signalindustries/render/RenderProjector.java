package sunsetsatellite.signalindustries.render;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.render.Lighting;
import net.minecraft.client.render.renderer.GLRenderer;
import net.minecraft.client.render.renderer.State;
import net.minecraft.client.render.tessellator.TessellatorGeneral;
import net.minecraft.core.item.ItemStack;
import org.lwjgl.opengl.GL;
import sunsetsatellite.catalyst.core.util.NumberUtil;
import sunsetsatellite.signalindustries.SIItems;
import sunsetsatellite.signalindustries.tiles.TileEntityHolographicProjector;
import sunsetsatellite.signalindustries.util.FakeItemElement;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class RenderProjector extends RenderSI<TileEntityHolographicProjector>{

	private final FakeItemElement itemRenderer = new FakeItemElement(Minecraft.getMinecraft());
	private final Gui gui = new Gui();

	@Override
	public void doRender(TessellatorGeneral tessellator, TileEntityHolographicProjector projector, double x, double y, double z, float partialTick) {
		GLRenderer.pushFrame();
		float scale = 2f;
		float rot;
		int rotMeta = projector.getBlockMeta();
		rot = 0.0F;
		/*if (rotMeta == 2) {
			rot = 180.0F;
		}

		if (rotMeta == 4) {
			rot = 90.0F;
		}

		if (rotMeta == 5) {
			rot = -90.0F;
		}*/

		GLRenderer.modelM4f().translate((float) x + 0.5F, (float) y + 0.5F, (float) z + 0.5F);
		GLRenderer.setDepthMask(false);
		Lighting.disable();

		ItemStack stack = projector.getItem(0);

		List<String> strs = new ArrayList<>(Arrays.stream(projector.text.split("\\\\n", 0)).toList());
		Collections.reverse(strs);
		int color = projector.color;

		float textScale = 0.016666668F * scale;

		GLRenderer.pushFrame();
		GLRenderer.modelM4f().translate(0.0F, 0.50F, 0.0F);
		GLRenderer.modelM4f().scale(textScale, -textScale, textScale);

		GLRenderer.modelM4f().rotateXYZ((float) Math.toRadians(projector.rotation.x), (float) Math.toRadians(projector.rotation.y), (float) Math.toRadians(projector.rotation.z));

		int tY = -5;
		for (String s : strs) {
			int textWidth = getFont().stringWidth(s);
			getFont().render(s, -textWidth / 2, tY).setZ(0).setColor(color).setShadow().call();
			//gui.drawStringConstrained(getFont(), s, -textWidth / 2, tY, color);
			tY -= getFont().getFont().fontHeight();
		}

		//GLRenderer.modelM4f().rotateXYZ((float) Math.toRadians(projector.rotation.x), (float) ((float) Math.toRadians(projector.rotation.y)+Math.toRadians(180)), (float) Math.toRadians(projector.rotation.z));
		//gui.drawStringShadow(getFont(), s, -textWidth / 2, -5, color);

		GLRenderer.popFrame();

		GLRenderer.modelM4f().translate(0.0F, 1F, 0.0F);
		GLRenderer.modelM4f().scale(textScale, -textScale, textScale);
		//GLRenderer.modelM4f().rotateXYZ((float) Math.toRadians(projector.rotation.x), (float) Math.toRadians(projector.rotation.y), (float) Math.toRadians(projector.rotation.z));
		drawItemStack(stack, -8, -8);
		GLRenderer.enableState(State.DEPTH_TEST);
		Lighting.enableLight();
		GLRenderer.setDepthMask(true);
		GLRenderer.setColor4f(1.0F, 1.0F, 1.0F, 1.0F);
		GLRenderer.popFrame();
	}

	private void drawItemStack(ItemStack stack, int x, int y) {
		if (stack != null) {
			GLRenderer.pushFrame();
			//GLRenderer.modelM4f().rotate(120.0F, 1.0F, 0.0F, 0.0F);
			Lighting.disable();
			GLRenderer.popFrame();
			GLRenderer.pushFrame();
			GLRenderer.setColor4f(1.0F, 1.0F, 1.0F, 1.0F);
			//GLRenderer.modelM4f().translate(0.0F, 0.0F, 32.0F);
			RenderStorageContainer.rendering = true;
			itemRenderer.render(stack, x, y, stack.stackSize == 1 ? "" : NumberUtil.format(stack.stackSize));
			RenderStorageContainer.rendering = false;
			GLRenderer.disableState(State.DEPTH_TEST);
			GLRenderer.popFrame();
		}
	}
}
