package sunsetsatellite.signalindustries.api.impl.bemi;

import com.rewindmc.retroemi.Prototype;
import dev.emi.emi.EmiPort;
import dev.emi.emi.EmiRenderHelper;
import dev.emi.emi.api.render.EmiRender;
import dev.emi.emi.api.stack.Comparison;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.stack.ItemEmiStack;
import dev.emi.emi.runtime.EmiDrawContext;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.font.FontRendererShim;
import net.minecraft.client.render.renderer.GLRenderer;
import net.minecraft.client.render.renderer.State;
import net.minecraft.core.item.ItemStack;

import java.util.Objects;

public class RangeStack extends ItemEmiStack {
	private long max;

	public RangeStack(ItemStack stack, long min, long max) {
		super(stack, min);
		this.max = max;
	}

	@Override
	public EmiStack copy() {
		RangeStack e = new RangeStack(getItemStack(), getAmount(), max);
		e.setChance(chance);
		e.setRemainder(getRemainder().copy());
		e.comparison = comparison;
		return e;
	}

	@Override
	public EmiStack setAmount(long amount) {
		// asking for an exact amount collapses the range
		super.setAmount(amount);
		max = amount;
		return this;
	}

	@Override
	public void render(DrawContext draw, int x, int y, float delta, int flags) {
		EmiDrawContext context = EmiDrawContext.wrap(draw);
		ItemStack stack = getItemStack();
		if ((flags & RENDER_ICON) != 0) {
			GLRenderer.enableState(State.DEPTH_TEST);
			draw.drawItemSkipOverlay(stack, x, y);
			// draw.drawItemInSlot(EmiRenderHelper.CLIENT.font, stack, x, y, "");
		}
		if ((flags & RENDER_AMOUNT) != 0) {
			String count = "";
			if (max > getAmount()) {
				count = getAmount() + "-" + max;
			} else if (getAmount() != 1) {
				count = "" + getAmount();
			}
			if (!count.isEmpty()) {
				// renderAmount clamps to 14px which shoves wide labels past the
				// slot corner; right align to the corner like other count labels
				context.push();
				context.matrices().translate(0, 0, 200);
				int tw = FontRendererShim.getStringWidth(EmiRenderHelper.CLIENT.font, count);
				context.drawTextWithShadow(EmiPort.literal(count), x + 17 - tw, y + 9, -1);
				context.pop();
			}
		}
		if ((flags & RENDER_REMAINDER) != 0) {
			EmiRender.renderRemainderIcon(this, context.raw(), x, y);
		}
	}

	@Override
	public boolean isEqual(EmiStack stack) {
		return sameStack(stack) && Comparison.DEFAULT_COMPARISON.compare(this, stack);
	}

	@Override
	public boolean isEqual(EmiStack stack, Comparison comparison) {
		return sameStack(stack) && Comparison.DEFAULT_COMPARISON.compare(this, stack) && comparison.compare(this, stack);
	}

	// range stacks stand in for their base item, don't let the class check in
	// EmiStack.isEqual keep them from matching plain item stacks
	private boolean sameStack(EmiStack stack) {
		if (!(stack instanceof ItemEmiStack other)) {
			return false;
		}
		Object ka = getKey();
		Object kb = other.getKey();
		if (ka instanceof Prototype p) ka = p.getItem();
		if (kb instanceof Prototype p) kb = p.getItem();
		return Objects.equals(ka, kb);
	}
}
