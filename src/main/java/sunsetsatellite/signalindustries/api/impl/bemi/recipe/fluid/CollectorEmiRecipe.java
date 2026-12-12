package sunsetsatellite.signalindustries.api.impl.bemi.recipe.fluid;

import dev.emi.emi.api.render.EmiTexture;
import dev.emi.emi.api.widget.WidgetHolder;
import sunsetsatellite.signalindustries.api.impl.bemi.bEMISIPlugin;
import sunsetsatellite.signalindustries.api.impl.bemi.recipe.base.FluidMachineEmiRecipe;
import sunsetsatellite.signalindustries.recipes.entry.RecipeEntryMachineFluid;
import sunsetsatellite.signalindustries.util.RecipeProperties;


public class CollectorEmiRecipe extends FluidMachineEmiRecipe {

	public CollectorEmiRecipe(RecipeEntryMachineFluid recipe) {
		super(recipe, bEMISIPlugin.COLLECTOR);
	}

	@Override
	public void addWidgets(WidgetHolder widgets) {
		super.addWidgets(widgets);
		RecipeProperties data = recipe.getData();
		widgets.addSlot(getInput(0),centerX(18,-28), centerY(18,0));
		widgets.addSlot(getOutput(0),centerX(18,28), centerY(18,0)).recipeContext(this);

	}
}
