package sunsetsatellite.signalindustries.api.impl.bemi;

import dev.emi.emi.EmiUtil;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.render.EmiRenderable;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import sunsetsatellite.catalyst.Catalyst;
import sunsetsatellite.signalindustries.SignalIndustries;
import sunsetsatellite.signalindustries.api.impl.bemi.recipe.base.MachineRandomOutputEmiRecipe;
import sunsetsatellite.signalindustries.api.impl.bemi.recipe.base.SIEmiRecipe;
import sunsetsatellite.signalindustries.util.RecipeProperties;

import java.util.Comparator;

public class SIRecipeCategory extends EmiRecipeCategory {
	public SIRecipeCategory(String id, EmiRenderable icon) {
		super(new Identifier(SignalIndustries.MOD_ID, id), icon);
		sorter = Comparator.comparingInt(r -> {
			if(r instanceof SIEmiRecipe) return ((SIEmiRecipe<?,?, RecipeProperties>) r).recipe.getData().tier.ordinal();
			else if(r instanceof MachineRandomOutputEmiRecipe) return ((MachineRandomOutputEmiRecipe) r).recipe.getData().tier.ordinal();
			return 0;
		});
	}

	@Override
	public Text getName() {
		return Text.literal(Catalyst.translateNameKey(EmiUtil.translateId("container.",getId())));
	}
}
