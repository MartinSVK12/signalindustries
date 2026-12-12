package sunsetsatellite.signalindustries.api.impl.bemi.recipe.machine;

import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.widget.WidgetHolder;
import net.minecraft.core.net.command.TextFormatting;
import sunsetsatellite.catalyst.fluids.util.FluidStack;
import sunsetsatellite.catalyst.fluids.util.RecipeExtendedSymbol;
import sunsetsatellite.signalindustries.SIFluids;
import sunsetsatellite.signalindustries.api.impl.bemi.bEMISIPlugin;
import sunsetsatellite.signalindustries.api.impl.bemi.recipe.base.MachineEmiRecipe;
import sunsetsatellite.signalindustries.recipes.entry.RecipeEntryMachine;
import sunsetsatellite.signalindustries.util.RecipeProperties;


public class CrystalCutterEmiRecipe extends MachineEmiRecipe {

	public CrystalCutterEmiRecipe(RecipeEntryMachine recipe) {
		super(recipe, bEMISIPlugin.CRYSTAL_CUTTER);
	}

	@Override
	public void addWidgets(WidgetHolder widgets) {
		super.addWidgets(widgets);
		RecipeProperties data = recipe.getData();
		EmiIngredient energy = bEMISIPlugin.resolveSymbol(new RecipeExtendedSymbol(new FluidStack(SIFluids.ENERGY, data.cost)));
		widgets.addSlot(energy, centerX(18, -70), centerY(18, 0));
		widgets.addSlot(getInput(0),centerX(18,-28), centerY(18,0));
		widgets.addSlot(getInput(1),centerX(18,-28-20), centerY(18,0));
		widgets.addSlot(getOutput(0),centerX(18,28), centerY(18,0)).recipeContext(this);;
		addCenteredText(widgets, "ID: " + data.id, 60, centerY(font.getFont().fontHeight(),0), 0xFF404040, false);
	}
}
