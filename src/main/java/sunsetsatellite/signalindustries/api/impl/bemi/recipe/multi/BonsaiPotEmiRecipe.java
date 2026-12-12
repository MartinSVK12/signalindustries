package sunsetsatellite.signalindustries.api.impl.bemi.recipe.multi;

import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.widget.WidgetHolder;
import sunsetsatellite.catalyst.fluids.util.FluidStack;
import sunsetsatellite.catalyst.fluids.util.RecipeExtendedSymbol;
import sunsetsatellite.signalindustries.SIFluids;
import sunsetsatellite.signalindustries.api.impl.bemi.bEMISIPlugin;
import sunsetsatellite.signalindustries.api.impl.bemi.recipe.base.MachineEmiRecipe;
import sunsetsatellite.signalindustries.api.impl.bemi.recipe.base.MachineMultiOutputEmiRecipe;
import sunsetsatellite.signalindustries.recipes.entry.RecipeEntryMachine;
import sunsetsatellite.signalindustries.recipes.entry.RecipeEntryMachineMultiOutput;
import sunsetsatellite.signalindustries.util.RecipeProperties;


public class BonsaiPotEmiRecipe extends MachineMultiOutputEmiRecipe {

	public BonsaiPotEmiRecipe(RecipeEntryMachineMultiOutput recipe) {
		super(recipe, bEMISIPlugin.BONSAI_POT);
	}

	@Override
	public void addWidgets(WidgetHolder widgets) {
		super.addWidgets(widgets);
		RecipeProperties data = recipe.getData();
		EmiIngredient energy = bEMISIPlugin.resolveSymbol(new RecipeExtendedSymbol(new FluidStack(SIFluids.ENERGY, data.cost)));
		widgets.addSlot(energy, centerX(18, -70), centerY(18, 0));
		widgets.addSlot(getInput(0),centerX(18,-28), centerY(18,0));
		widgets.addSlot(getInput(1),centerX(18,-28-20), centerY(18,0));
		widgets.addSlot(getOutput(0),centerX(18,28), centerY(18,0)).recipeContext(this);
		widgets.addSlot(getOutput(1),centerX(18,28+20), centerY(18,0)).recipeContext(this);
		widgets.addSlot(getOutput(2),centerX(18,28+20), centerY(18,-20)).recipeContext(this);
		widgets.addSlot(getOutput(3),centerX(18,28), centerY(18,-20)).recipeContext(this);

	}
}
