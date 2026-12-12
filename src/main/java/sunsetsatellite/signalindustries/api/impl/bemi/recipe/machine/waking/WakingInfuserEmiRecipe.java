package sunsetsatellite.signalindustries.api.impl.bemi.recipe.machine.waking;

import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.widget.WidgetHolder;
import sunsetsatellite.catalyst.fluids.util.FluidStack;
import sunsetsatellite.catalyst.fluids.util.RecipeExtendedSymbol;
import sunsetsatellite.signalindustries.SIFluids;
import sunsetsatellite.signalindustries.api.impl.bemi.bEMISIPlugin;
import sunsetsatellite.signalindustries.api.impl.bemi.recipe.base.MachineEmiRecipe;
import sunsetsatellite.signalindustries.api.impl.bemi.recipe.base.WakingMachineEmiRecipe;
import sunsetsatellite.signalindustries.recipes.entry.RecipeEntryMachine;
import sunsetsatellite.signalindustries.util.RecipeProperties;


public class WakingInfuserEmiRecipe extends WakingMachineEmiRecipe {

	public WakingInfuserEmiRecipe(RecipeEntryMachine recipe) {
		super(recipe, bEMISIPlugin.W_INFUSER);
	}

	@Override
	public void addWidgets(WidgetHolder widgets) {
		super.addWidgets(widgets);
		RecipeProperties data = recipe.getData();
		EmiIngredient energy = bEMISIPlugin.resolveSymbol(new RecipeExtendedSymbol(new FluidStack(SIFluids.ENERGY, data.cost)));
		widgets.addSlot(energy, centerX(18, -70), centerY(18, 0));
		widgets.addSlot(getInput(0),centerX(18,-28), centerY(18,0));
		widgets.addSlot(getInput(1),centerX(18,-28-20), centerY(18,0));
		widgets.addSlot(getInput(2),centerX(18,-28-20), centerY(18,-20));
		widgets.addSlot(getOutput(0),centerX(18,28), centerY(18,0)).recipeContext(this);;

	}
}
