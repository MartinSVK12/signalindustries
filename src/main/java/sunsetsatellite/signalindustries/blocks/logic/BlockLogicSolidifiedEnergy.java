package sunsetsatellite.signalindustries.blocks.logic;

import net.minecraft.core.block.Block;
import net.minecraft.core.block.BlockLogicTransparent;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.block.entity.TileEntity;
import net.minecraft.core.block.material.Materials;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.enums.EnumDropCause;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.world.LevelListener;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePosc;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Random;

public class BlockLogicSolidifiedEnergy extends BlockLogicTransparent {
	public static final int BREAK_STAGES = 10;
	public BlockLogicSolidifiedEnergy(@NotNull Block<?> block) {
		super(block, Materials.GLASS);
		block.setTicking(true);
	}

	@Override
	public @NotNull ItemStack @Nullable [] getBreakResult(@NotNull World world, @NotNull EnumDropCause dropCause, @NotNull TilePosc tilePos, int data, @Nullable TileEntity tileEntity) {
		return null;
	}

	@Override
	public void updateTick(@NotNull World world, @NotNull TilePosc tilePos, @NotNull Random rand, boolean isRandomTick) {
		super.updateTick(world, tilePos, rand, isRandomTick);
		if(!isRandomTick) return;
		int data = world.getBlockData(tilePos);
		int nextData = data + 1;
		if (nextData > BREAK_STAGES) {
			world.playBlockEvent(null, tilePos, LevelListener.EVENT_BLOCK_BREAK, block.id());
			world.setBlockTypeNotify(tilePos, Blocks.AIR);
		} else {
			world.setBlockDataNotify(tilePos, nextData);
			world.scheduleBlockUpdate(tilePos, this.block, tickDelay());
		}
	}

	@Override
	public int tickDelay() {
		return 1;
	}
}
