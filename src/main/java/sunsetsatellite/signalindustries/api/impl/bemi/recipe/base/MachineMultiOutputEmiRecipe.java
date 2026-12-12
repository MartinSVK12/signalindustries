package sunsetsatellite.signalindustries.api.impl.bemi.recipe.base;

import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.font.FontRenderer;
import net.minecraft.core.net.command.TextFormatting;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import sunsetsatellite.catalyst.fluids.api.impl.bemi.FluidEmiStack;
import sunsetsatellite.catalyst.fluids.util.RecipeExtendedSymbol;
import sunsetsatellite.catalyst.fluids.util.RecipeOutputStack;
import sunsetsatellite.signalindustries.api.impl.bemi.RangeStack;
import sunsetsatellite.signalindustries.api.impl.bemi.bEMISIPlugin;
import sunsetsatellite.signalindustries.recipes.entry.RecipeEntryMachineMultiOutput;
import sunsetsatellite.signalindustries.util.RecipeProperties;

import java.util.Arrays;

public abstract class MachineMultiOutputEmiRecipe extends SIEmiRecipe<RecipeExtendedSymbol[], RecipeOutputStack[], RecipeProperties> {
	public RecipeEntryMachineMultiOutput recipe;

	public MachineMultiOutputEmiRecipe(RecipeEntryMachineMultiOutput recipe, EmiRecipeCategory category) {
		super(recipe, category, new Identifier(recipe.toString()), 160, 60);
		this.recipe = recipe;

		for (RecipeOutputStack recipeOutput : recipe.getOutput()) {
			if(recipeOutput.isFluid()){
				FluidEmiStack emiStack = FluidEmiStack.of(recipeOutput.fluid);
				emiStack.setChance(recipeOutput.chance);
				outputs.add(emiStack);
			} else {
				EmiStack emiStack = EmiStack.of(recipeOutput.stack);
				if(recipeOutput.randomAmount){
					emiStack = new RangeStack(recipeOutput.stack, recipeOutput.amountMin, recipeOutput.amountMax);
				}
				emiStack.setChance(recipeOutput.chance);
				outputs.add(emiStack);
			}
		}

		Arrays.stream(recipe.getInput())
			.map(symbol -> symbol == null ? null : bEMISIPlugin.resolveSymbol(symbol))
			.forEach(e -> {
				if (e == null) inputs.add(EmiStack.EMPTY);
				else inputs.add(e);
			}
		);
	}

	@Override
	public void addWidgets(WidgetHolder widgets) {
		RecipeProperties data = recipe.getData();
		if (data.thisTierOnly) {
			addCenteredText(widgets, "Only at: " + data.tier.getTextColor() + data.tier.getRank() + TextFormatting.WHITE,0, getDisplayHeight()-10,0xFFF0F0F0,true);
		} else {
			addCenteredText(widgets, "Minimum tier: " + data.tier.getTextColor() + data.tier.getRank() + TextFormatting.WHITE,0, getDisplayHeight()-10,0xFFF0F0F0,true);
		}
		int time = (int) ((1 / 20f) * data.ticks) * 1000;
		widgets.addFillingArrow(centerX(24,0), centerY(17,0), time == 0 ? 1 : time);
		addCenteredText(widgets, data.ticks + "t", 0, 14, 0xFF404040, false);
		if(data.chance != 1){
			addCenteredText(widgets, (data.chance * 100) + "%", 0, 22+17, 0xFF404040, false);
		}
	}
}
