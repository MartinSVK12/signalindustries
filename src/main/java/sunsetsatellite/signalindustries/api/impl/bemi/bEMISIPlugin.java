package sunsetsatellite.signalindustries.api.impl.bemi;

import dev.emi.emi.VanillaPlugin;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.stack.TagEmiIngredient;
import net.minecraft.core.item.ItemStack;
import net.minecraft.registry.tag.OreDictionaryTag;
import net.minecraft.registry.tag.WildcardItemTag;
import sunsetsatellite.catalyst.fluids.api.impl.bemi.FluidEmiStack;
import sunsetsatellite.catalyst.fluids.util.FluidStack;
import sunsetsatellite.catalyst.fluids.util.RecipeExtendedSymbol;
import sunsetsatellite.signalindustries.SIBlocks;
import sunsetsatellite.signalindustries.SIItems;
import sunsetsatellite.signalindustries.SIRecipes;
import sunsetsatellite.signalindustries.api.impl.bemi.recipe.fluid.CollectorEmiRecipe;
import sunsetsatellite.signalindustries.api.impl.bemi.recipe.fluid.ExtractorEmiRecipe;
import sunsetsatellite.signalindustries.api.impl.bemi.recipe.fluid.PumpEmiRecipe;
import sunsetsatellite.signalindustries.api.impl.bemi.recipe.machine.*;
import sunsetsatellite.signalindustries.api.impl.bemi.recipe.machine.waking.WakingAlloySmelterEmiRecipe;
import sunsetsatellite.signalindustries.api.impl.bemi.recipe.machine.waking.WakingCrusherEmiRecipe;
import sunsetsatellite.signalindustries.api.impl.bemi.recipe.machine.waking.WakingInfuserEmiRecipe;
import sunsetsatellite.signalindustries.api.impl.bemi.recipe.machine.waking.WakingPlateFormerEmiRecipe;
import sunsetsatellite.signalindustries.api.impl.bemi.recipe.multi.BonsaiPotEmiRecipe;
import sunsetsatellite.signalindustries.api.impl.bemi.recipe.multi.GreenhouseEmiRecipe;
import sunsetsatellite.signalindustries.api.impl.bemi.recipe.random.LaserDrillEmiRecipe;

import java.util.List;
import java.util.function.Supplier;

public class bEMISIPlugin implements EmiPlugin {

	public static final SIRecipeCategory CRUSHER = new SIRecipeCategory("crusher", EmiStack.of(SIBlocks.prototypeCrusher));
	public static final SIRecipeCategory ALLOY_SMELTER = new SIRecipeCategory("alloySmelter", EmiStack.of(SIBlocks.prototypeAlloySmelter));
	public static final SIRecipeCategory PLATE_FORMER = new SIRecipeCategory("plateFormer", EmiStack.of(SIBlocks.prototypePlateFormer));
	public static final SIRecipeCategory CRYSTAL_CUTTER = new SIRecipeCategory("crystalCutter", EmiStack.of(SIBlocks.prototypeCrystalCutter));
	public static final SIRecipeCategory EXTRACTOR = new SIRecipeCategory("extractor", EmiStack.of(SIBlocks.prototypeExtractor));
	public static final SIRecipeCategory COLLECTOR = new SIRecipeCategory("collector", EmiStack.of(SIBlocks.basicCollector));
	public static final SIRecipeCategory INFUSER = new SIRecipeCategory("infuser", EmiStack.of(SIBlocks.basicInfuser));
	public static final SIRecipeCategory CRYSTAL_CHAMBER = new SIRecipeCategory("crystalChamber", EmiStack.of(SIBlocks.basicCrystalChamber));
	public static final SIRecipeCategory STONEWORKS = new SIRecipeCategory("stoneworks", EmiStack.of(SIBlocks.basicStoneworks));
	public static final SIRecipeCategory PUMP = new SIRecipeCategory("pump", EmiStack.of(SIBlocks.basicPump));
	public static final SIRecipeCategory CENTRIFUGE = new SIRecipeCategory("centrifuge", EmiStack.of(SIBlocks.reinforcedCentrifuge));
	public static final SIRecipeCategory BONSAI_POT = new SIRecipeCategory("bonsai", EmiStack.of(SIBlocks.basicBonsai));
	public static final SIRecipeCategory GREENHOUSE = new SIRecipeCategory("greenhouse", EmiStack.of(SIBlocks.basicGreenhouse));
	public static final SIRecipeCategory LASER_DRILL = new SIRecipeCategory("laserDrill", EmiStack.of(SIBlocks.reinforcedLaserDrill));
	public static final SIRecipeCategory W_ALLOY_SMELTER = new SIRecipeCategory("wakingAlloySmelter", EmiStack.of(SIBlocks.wakingAlloySmelter));
	public static final SIRecipeCategory W_CRUSHER = new SIRecipeCategory("wakingCrusher", EmiStack.of(SIBlocks.wakingCrusher));
	public static final SIRecipeCategory W_PLATE_FORMER = new SIRecipeCategory("wakingPlateFormer", EmiStack.of(SIBlocks.wakingPlateFormer));
	public static final SIRecipeCategory W_INFUSER = new SIRecipeCategory("wakingInfuser", EmiStack.of(SIBlocks.wakingInfuser));
	public static final SIRecipeCategory DYER = new SIRecipeCategory("dyer", EmiStack.of(SIBlocks.basicDyer));


	@Override
	public void register(EmiRegistry registry) {
		registerRecipes(registry, CRUSHER,
			()->SIRecipes.CRUSHER.getAllRecipes().stream().map(CrusherEmiRecipe::new).toList(),
			List.of(
				EmiStack.of(SIBlocks.prototypeCrusher),
				EmiStack.of(SIBlocks.basicCrusher),
				EmiStack.of(SIBlocks.reinforcedCrusher)
			));
		registerRecipes(registry, ALLOY_SMELTER,
			()->SIRecipes.ALLOY_SMELTER.getAllRecipes().stream().map(AlloySmelterEmiRecipe::new).toList(),
			List.of(
				EmiStack.of(SIBlocks.prototypeAlloySmelter),
				EmiStack.of(SIBlocks.basicAlloySmelter),
				EmiStack.of(SIBlocks.reinforcedAlloySmelter)
			));
		registerRecipes(registry, PLATE_FORMER,
			()->SIRecipes.PLATE_FORMER.getAllRecipes().stream().map(PlateFormerEmiRecipe::new).toList(),
			List.of(
				EmiStack.of(SIBlocks.prototypePlateFormer),
				EmiStack.of(SIBlocks.basicPlateFormer),
				EmiStack.of(SIBlocks.reinforcedPlateFormer)
			));
		registerRecipes(registry, CRYSTAL_CUTTER,
			()->SIRecipes.CRYSTAL_CUTTER.getAllRecipes().stream().map(CrystalCutterEmiRecipe::new).toList(),
			List.of(
				EmiStack.of(SIBlocks.prototypeCrystalCutter),
				EmiStack.of(SIBlocks.basicCrystalCutter),
				EmiStack.of(SIBlocks.reinforcedCrystalCutter)
			));
		registerRecipes(registry, EXTRACTOR,
			()->SIRecipes.EXTRACTOR.getAllRecipes().stream().map(ExtractorEmiRecipe::new).toList(),
			List.of(
				EmiStack.of(SIBlocks.prototypeExtractor),
				EmiStack.of(SIBlocks.basicExtractor),
				EmiStack.of(SIBlocks.reinforcedExtractor)
			));
		registerRecipes(registry, COLLECTOR,
			()->SIRecipes.COLLECTOR.getAllRecipes().stream().map(CollectorEmiRecipe::new).toList(),
			List.of(
				EmiStack.of(SIBlocks.basicCollector),
				EmiStack.of(SIBlocks.reinforcedCollector)
			));
		registerRecipes(registry, INFUSER,
			()->SIRecipes.INFUSER.getAllRecipes().stream().map(InfuserEmiRecipe::new).toList(),
			List.of(
				EmiStack.of(SIBlocks.basicInfuser),
				EmiStack.of(SIBlocks.reinforcedInfuser),
				EmiStack.of(SIBlocks.wakingInfuser)
			));
		registerRecipes(registry, CRYSTAL_CHAMBER,
			()->SIRecipes.CRYSTAL_CHAMBER.getAllRecipes().stream().map(CrystalChamberEmiRecipe::new).toList(),
			List.of(
				EmiStack.of(SIBlocks.basicCrystalChamber),
				EmiStack.of(SIBlocks.reinforcedCrystalChamber)
			));
		registerRecipes(registry, STONEWORKS,
			()->SIRecipes.STONEWORKS.getAllRecipes().stream().map(StoneworksEmiRecipe::new).toList(),
			List.of(
				EmiStack.of(SIBlocks.basicStoneworks)
			));
		registerRecipes(registry, PUMP,
			()->SIRecipes.PUMP.getAllRecipes().stream().map(PumpEmiRecipe::new).toList(),
			List.of(
				EmiStack.of(SIBlocks.basicPump),
				EmiStack.of(SIBlocks.reinforcedPump)
			));
		registerRecipes(registry, CENTRIFUGE,
			()->SIRecipes.CENTRIFUGE.getAllRecipes().stream().map(CentrifugeEmiRecipe::new).toList(),
			List.of(
				EmiStack.of(SIBlocks.reinforcedCentrifuge)
			));
		registerRecipes(registry, BONSAI_POT,
			()->SIRecipes.BONSAI_POT.getAllRecipes().stream().map(BonsaiPotEmiRecipe::new).toList(),
			List.of(
				EmiStack.of(SIBlocks.basicBonsai),
				EmiStack.of(SIBlocks.reinforcedBonsai)
			));
		registerRecipes(registry, GREENHOUSE,
			()->SIRecipes.GREENHOUSE.getAllRecipes().stream().map(GreenhouseEmiRecipe::new).toList(),
			List.of(
				EmiStack.of(SIBlocks.basicGreenhouse)
			));
		registerRecipes(registry, LASER_DRILL,
			()->SIRecipes.LASER_DRILL.getAllRecipes().stream().map(LaserDrillEmiRecipe::new).toList(),
			List.of(
				EmiStack.of(SIBlocks.reinforcedLaserDrill)
			));
		registerRecipes(registry, W_ALLOY_SMELTER,
			()->SIRecipes.WAKING_ALLOY_SMELTER.getAllRecipes().stream().map(WakingAlloySmelterEmiRecipe::new).toList(),
			List.of(
				EmiStack.of(SIBlocks.wakingAlloySmelter)
			));
		registerRecipes(registry, W_PLATE_FORMER,
			()->SIRecipes.WAKING_PLATE_FORMER.getAllRecipes().stream().map(WakingPlateFormerEmiRecipe::new).toList(),
			List.of(
				EmiStack.of(SIBlocks.wakingPlateFormer)
			));
		registerRecipes(registry, W_INFUSER,
			()->SIRecipes.WAKING_INFUSER.getAllRecipes().stream().map(WakingInfuserEmiRecipe::new).toList(),
			List.of(
				EmiStack.of(SIBlocks.wakingInfuser)
			));
		registerRecipes(registry, W_CRUSHER,
			()->SIRecipes.WAKING_CRUSHER.getAllRecipes().stream().map(WakingCrusherEmiRecipe::new).toList(),
			List.of(
				EmiStack.of(SIBlocks.wakingCrusher)
			));
		registerRecipes(registry, DYER,
			()->SIRecipes.DYER.getAllRecipes().stream().map(DyerEmiRecipe::new).toList(),
			List.of(
				EmiStack.of(SIBlocks.basicDyer)
			));

		registry.addWorkstation(VanillaPlugin.SMELTING, EmiStack.of(SIBlocks.basicInductionSmelter));
		registry.addWorkstation(VanillaPlugin.SMELTING, EmiStack.of(SIBlocks.reinforcedInductionSmelter));
		registry.addWorkstation(VanillaPlugin.BLAST_SMELTING, EmiStack.of(SIBlocks.basicInductionSmelter));
		registry.addWorkstation(VanillaPlugin.BLAST_SMELTING, EmiStack.of(SIBlocks.reinforcedInductionSmelter));
		registry.addWorkstation(VanillaPlugin.CRAFTING, EmiStack.of(SIBlocks.basicAssembler));
		registry.addWorkstation(VanillaPlugin.CRAFTING, EmiStack.of(SIItems.portableWorkbench));
		registry.addWorkstation(VanillaPlugin.TROMMEL, EmiStack.of(SIBlocks.basicTrommel));
		registry.addWorkstation(VanillaPlugin.TROMMEL, EmiStack.of(SIBlocks.reinforcedTrommel));
		registry.addWorkstation(VanillaPlugin.TROMMEL, EmiStack.of(SIBlocks.awakenedTrommel));
	}

	public void registerRecipes(EmiRegistry registry, SIRecipeCategory category, Supplier<List<? extends EmiRecipe>> recipes, List<EmiIngredient> workstations) {
		registry.addCategory(category);
		recipes.get().forEach(registry::addRecipe);
		workstations.forEach((w)->registry.addWorkstation(category, w));
	}

	public static EmiIngredient resolveSymbol(RecipeExtendedSymbol symbol) {
		if (symbol == null) {
			return EmiStack.EMPTY;
		}
		if(symbol.hasFluid()) {
			FluidStack fluidStack = symbol.getFluidStack();
			return FluidEmiStack.of(fluidStack);
		}
		if (symbol.getStack() == null) {
			String itemGroup = symbol.getItemGroup();
			if (itemGroup != null) {
				return new TagEmiIngredient(new OreDictionaryTag(itemGroup), symbol.getAmount());
			}
			return EmiStack.EMPTY;
		}
		return wildcardIngredient(symbol.resolve().get(0));
	}

	public static EmiIngredient wildcardIngredient(ItemStack stack) {
		if (stack != null && stack.getMetadata() == -1) {
			return EmiIngredient.of(new WildcardItemTag(stack.getItem()));
		}
		return EmiStack.of(stack, stack == null ? 0 : stack.stackSize);
	}
}
