package sunsetsatellite.signalindustries.tiles;

import net.minecraft.core.data.DataLoader;
import net.minecraft.core.data.registry.Registries;
import net.minecraft.core.data.registry.recipe.RecipeEntryBase;
import net.minecraft.core.data.registry.recipe.RecipeGroup;
import net.minecraft.core.data.registry.recipe.RecipeSymbol;
import net.minecraft.core.data.registry.recipe.entry.RecipeEntryCraftingShaped;
import net.minecraft.core.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import sunsetsatellite.catalyst.Catalyst;
import sunsetsatellite.catalyst.fluids.impl.tile.TileEntityFluidItemContainer;
import sunsetsatellite.catalyst.fluids.util.FluidStack;
import sunsetsatellite.signalindustries.SignalIndustries;

import java.util.ArrayList;
import java.util.List;

public class TileEntityRecipeMaker extends TileEntityFluidItemContainer {

	public TileEntityRecipeMaker() {
		itemContents = new ItemStack[10];
		fluidContents = new FluidStack[0];
		fluidCapacity = new int[0];
		acceptedFluids.clear();
	}

	@Override
	public @NotNull String getNameTranslationKey() {
		return "container.signalindustries.recipeMaker";
	}

	@Override
	public void sort() {

	}

	public void makeRecipe() {
		try {
			List<RecipeSymbol> symbols = new ArrayList<>();
			ItemStack output = itemContents[0];
			for (int i = 0; i < itemContents.length; i++) {
				if(i == 0) continue;
				ItemStack stack = itemContents[i];
				if(stack == null) {
					symbols.add(null);
				}
				else {
					RecipeSymbol previous = null;
					for (RecipeSymbol symbol : symbols) {
						if(symbol == null) continue;
						if(symbol.matches(stack)) {
							previous = symbol;
							break;
						}
					}
					if(previous == null) {
						symbols.add(new RecipeSymbol(String.valueOf(i).charAt(0),stack));
					} else {
						symbols.add(previous);
					}
				}
			}
			RecipeEntryCraftingShaped recipe = new RecipeEntryCraftingShaped(3,3,symbols.toArray(symbols.toArray(new RecipeSymbol[0])),output);
			String key = "minecraft:workbench/"+output.getItem().namespaceID.value().split("/")[1];
			Registries.RECIPES.addCustomRecipe(key,recipe);
			SignalIndustries.LOGGER.warn(DataLoader.serializeRecipe(recipe));
			RecipeGroup<RecipeEntryBase<?, ?, ?>> group = Registries.RECIPES.getGroupFromKey(key);
			key = Registries.RECIPES.deconstructKey(key)[2];
			group.unregister(key);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
}
