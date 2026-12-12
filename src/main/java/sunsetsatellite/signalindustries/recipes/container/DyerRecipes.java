package sunsetsatellite.signalindustries.recipes.container;

import net.minecraft.core.data.registry.Registries;
import net.minecraft.core.data.registry.recipe.RecipeGroup;
import net.minecraft.core.data.registry.recipe.RecipeSymbol;
import net.minecraft.core.data.registry.recipe.entry.RecipeEntryBlastFurnace;
import net.minecraft.core.data.registry.recipe.entry.RecipeEntryCrafting;
import net.minecraft.core.data.registry.recipe.entry.RecipeEntryDyeing;
import net.minecraft.core.data.registry.recipe.entry.RecipeEntryFurnace;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.item.Items;
import net.minecraft.core.util.helper.DyeColor;
import sunsetsatellite.catalyst.fluids.util.RecipeExtendedSymbol;
import sunsetsatellite.signalindustries.recipes.entry.RecipeEntryMachine;
import sunsetsatellite.signalindustries.util.RecipeProperties;
import sunsetsatellite.signalindustries.util.Tier;

import java.util.Arrays;

public class DyerRecipes implements MachineRecipesBase<RecipeGroup<RecipeEntryMachine>> {

    @Override
    public void addRecipes(RecipeGroup<RecipeEntryMachine> group) {
		for (RecipeEntryCrafting<?, ?> recipe : Registries.RECIPES.getAllCraftingRecipes()) {
			if(recipe instanceof RecipeEntryDyeing dyeing){
				String recipeKey = Registries.RECIPES.deconstructKey(dyeing.toString())[2];
				for (int i = 0; i < DyeColor.COLOR_AMOUNT; i++) {
					group.register(
							recipeKey + "_" + i,
							new RecipeEntryMachine(
									new RecipeExtendedSymbol[]{
											new RecipeExtendedSymbol(dyeing.inputSymbol),
											new RecipeExtendedSymbol(new ItemStack(Items.DYE, 1, DyeColor.itemOrderedColors().get(i).itemMeta))
									},
									new ItemStack(dyeing.output.itemID, 1, dyeing.getOutputMetaFromInputMeta(i)),
									new RecipeProperties(10, 10, Tier.BASIC, false)
							)
					);
				}
			}
		}
    }
}
