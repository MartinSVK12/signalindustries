package sunsetsatellite.signalindustries.api.impl.bemi.recipe.base;

import dev.emi.emi.api.recipe.BasicEmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.font.FontRenderer;
import net.minecraft.core.data.registry.recipe.RecipeEntryBase;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public abstract class SIEmiRecipe<I,O,D> extends BasicEmiRecipe {
	public FontRenderer font = Minecraft.getMinecraft().font;
	public RecipeEntryBase<I,O,D> recipe;

	public SIEmiRecipe(RecipeEntryBase<I,O,D> recipe, EmiRecipeCategory category, Identifier id, int width, int height) {
		super(category, id, width, height);
		this.recipe = recipe;
	}
	public int centerX(int width, int x){
		return (getDisplayWidth() / 2) - (width/2) + x;
	}

	public int centerY(int height, int y){
		return (getDisplayHeight() / 2) - (height/2) + y;
	}

	public void addCenteredText(WidgetHolder widgets, String text, int x, int y, int color, boolean shadow) {
		widgets.addText(Text.literal(text), centerX(font.stringWidth(text), x), y, color, shadow);
	}

	public EmiIngredient getInput(int index){
		if(index < 0 || index >= inputs.size()) return EmiStack.EMPTY;
		return inputs.get(index);
	}

	public EmiIngredient getOutput(int index){
		if(index < 0 || index >= outputs.size()) return EmiStack.EMPTY;
		return outputs.get(index);
	}
}
