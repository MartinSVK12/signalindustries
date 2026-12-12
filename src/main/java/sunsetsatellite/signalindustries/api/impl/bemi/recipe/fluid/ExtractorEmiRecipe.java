package sunsetsatellite.signalindustries.api.impl.bemi.recipe.fluid;

import dev.emi.emi.api.render.EmiTexture;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.widget.WidgetHolder;
import sunsetsatellite.catalyst.fluids.util.FluidStack;
import sunsetsatellite.catalyst.fluids.util.RecipeExtendedSymbol;
import sunsetsatellite.signalindustries.SIFluids;
import sunsetsatellite.signalindustries.api.impl.bemi.bEMISIPlugin;
import sunsetsatellite.signalindustries.api.impl.bemi.recipe.base.FluidMachineEmiRecipe;
import sunsetsatellite.signalindustries.api.impl.bemi.recipe.base.MachineEmiRecipe;
import sunsetsatellite.signalindustries.recipes.entry.RecipeEntryMachine;
import sunsetsatellite.signalindustries.recipes.entry.RecipeEntryMachineFluid;
import sunsetsatellite.signalindustries.util.RecipeProperties;


public class ExtractorEmiRecipe extends FluidMachineEmiRecipe {

	public ExtractorEmiRecipe(RecipeEntryMachineFluid recipe) {
		super(recipe, bEMISIPlugin.EXTRACTOR);
	}

	@Override
	public void addWidgets(WidgetHolder widgets) {
		super.addWidgets(widgets);
		RecipeProperties data = recipe.getData();
		widgets.addTexture(EmiTexture.EMPTY_FLAME, 1, 24);
		widgets.addAnimatedTexture(EmiTexture.FULL_FLAME, 1, 24, 4000, false, true, true);
		widgets.addSlot(getInput(0),centerX(18,-28), centerY(18,0));
		widgets.addSlot(getOutput(0),centerX(18,28), centerY(18,0)).recipeContext(this);;

	}
}
