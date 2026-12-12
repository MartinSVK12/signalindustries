package sunsetsatellite.signalindustries.api.impl.bemi.recipe.random;

import sunsetsatellite.signalindustries.api.impl.bemi.bEMISIPlugin;
import sunsetsatellite.signalindustries.api.impl.bemi.recipe.base.MachineRandomOutputEmiRecipe;
import sunsetsatellite.signalindustries.recipes.entry.RecipeEntryMachineRandomOutput;

public class LaserDrillEmiRecipe extends MachineRandomOutputEmiRecipe {
	public LaserDrillEmiRecipe(RecipeEntryMachineRandomOutput recipe) {
		super(recipe, bEMISIPlugin.LASER_DRILL);
	}
}
