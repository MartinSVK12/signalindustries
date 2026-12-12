package sunsetsatellite.signalindustries.api.impl.bemi.recipe.base;

import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import net.minecraft.core.WeightedRandomBag;
import net.minecraft.core.WeightedRandomLootObject;
import net.minecraft.core.item.ItemStack;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;
import sunsetsatellite.signalindustries.api.impl.bemi.RangeStack;
import sunsetsatellite.signalindustries.api.impl.bemi.bEMISIPlugin;
import sunsetsatellite.signalindustries.recipes.entry.RecipeEntryMachineRandomOutput;

import java.util.ArrayList;
import java.util.List;

public class MachineRandomOutputEmiRecipe implements EmiRecipe {
	private static final int SLOT = 18;
	private static final int GRID_GAP = 4;

	private final Identifier id;
	private final EmiIngredient input;
	// plain stacks for the recipe index, one per possible output, amount = min yield
	private final List<EmiStack> outputs = new ArrayList<>();
	// display data for the widgets: the same outputs with their yield range and chance
	private final List<Drop> drops = new ArrayList<>();
	public RecipeEntryMachineRandomOutput recipe;
	protected EmiRecipeCategory category;

	public MachineRandomOutputEmiRecipe(RecipeEntryMachineRandomOutput recipe, EmiRecipeCategory category) {
		this.id = new Identifier(recipe.toString());
		this.recipe = recipe;
		this.category = category;
		this.input = bEMISIPlugin.resolveSymbol(recipe.getInput()[0]);
		WeightedRandomBag<WeightedRandomLootObject> bag = recipe.getOutput();
		double total = 0;
		for (var entry : bag.getEntriesWithWeights()) {
			total += entry.getWeight();
		}
		for (var entry : bag.getEntriesWithWeights()) {
			WeightedRandomLootObject loot = entry.getObject();
			ItemStack base = loot.getDefinedItemStack();
			if (base == null) {
				continue;
			}
			base = base.copy();
			long min, max;
			if (loot.isRandomYield()) {
				min = loot.getMinYield();
				max = loot.getMaxYield();
			} else {
				min = max = loot.getFixedYield();
			}
			// random metadata isn't used by any recipe yet, the defined stack's meta is fine
			float chance = (float) (entry.getWeight() / total);
			outputs.add(EmiStack.of(base, min).setChance(chance));
			drops.add(new Drop(base, min, max, chance));
		}
	}

	private int getRows() {
		return Math.max(1, (drops.size() - 1) / 3 + 1);
	}

	@Override
	public EmiRecipeCategory getCategory() {
		return category;
	}

	@Override
	public @Nullable Identifier getId() {
		return id;
	}

	@Override
	public List<EmiIngredient> getInputs() {
		return List.of(input);
	}

	@Override
	public List<EmiStack> getOutputs() {
		return outputs;
	}

	@Override
	public int getDisplayWidth() {
		return 3 * SLOT;
	}

	@Override
	public int getDisplayHeight() {
		return SLOT + GRID_GAP + getRows() * SLOT;
	}

	@Override
	public void addWidgets(WidgetHolder widgets) {
		// the trommel is fed from the top, so the input sits above the possible results
		widgets.addSlot(input, (widgets.getWidth() - SLOT) / 2, 0);
		for (int i = 0; i < drops.size(); i++) {
			Drop drop = drops.get(i);
			// center the last row if it isn't full
			int row = i / 3;
			int inRow = i % 3;
			int rowWidth = Math.min(3, drops.size() - row * 3) * SLOT;
			int x = (widgets.getWidth() - rowWidth) / 2 + inRow * SLOT;
			int y = SLOT + GRID_GAP + row * SLOT;
			widgets.addSlot(new RangeStack(drop.stack, drop.min, drop.max).setChance(drop.chance), x, y).recipeContext(this);
		}
	}

	private record Drop(ItemStack stack, long min, long max, float chance) {}
}
