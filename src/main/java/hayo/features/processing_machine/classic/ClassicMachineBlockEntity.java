package hayo.features.processing_machine.classic;

import hayo.common.IntRange;
import hayo.energy.item.EnergyComponents;
import hayo.features.processing_machine.UpgradableMachineBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

public abstract class ClassicMachineBlockEntity<R extends Recipe<SingleRecipeInput>> extends UpgradableMachineBlockEntity<R, SingleRecipeInput> implements WorldlyContainer, MenuProvider {
    public static final int SLOTS = 7;

    public static final int INPUT = 0;
    public static final int BATTERY = 1;
    public static final int OUTPUT = 2;
    public static final int UPGRADE_1 = 3;
    public static final int UPGRADES = 4;

    protected ClassicMachineBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, NonNullList.withSize(SLOTS, ItemStack.EMPTY));
    }

    @Override
    protected IntRange getUpgradeSlots() {
        return new IntRange(UPGRADE_1, UPGRADE_1 + UPGRADES);
    }

    @Override
    public boolean isInputSlot(int slot) {
        return slot == INPUT;
    }

    @Override
    public SingleRecipeInput createRecipeInput() {
        return new SingleRecipeInput(this.stacks.get(INPUT));
    }

    @Override
    public boolean canCraft(@Nullable RecipeHolder<R> holder, SingleRecipeInput input) {
        if (holder == null || input.isEmpty()) {
            return false;
        }
        if (holder.value() instanceof ClassicMachineRecipe machineRecipe && machineRecipe.inputCount > input.item().getCount()) {
            return false;
        }

        var recipeOutput = holder.value().assemble(input);
        if (holder.value() instanceof ClassicMachineRecipe machineRecipe && machineRecipe.extraResultChance > 0) {
            recipeOutput.setCount(recipeOutput.getCount() + 1);
        }
        return this.canInsertToSlot(recipeOutput, OUTPUT);
    }

    @Override
    public void craft(RecipeHolder<R> holder, SingleRecipeInput input) {
        var inputStack = this.stacks.get(INPUT);
        if (holder.value() instanceof ClassicMachineRecipe machineRecipe) {
            inputStack.shrink(machineRecipe.inputCount);
        } else {
            inputStack.shrink(1);
        }
        var recipeOutput = holder.value().assemble(input);
        if (holder.value() instanceof ClassicMachineRecipe machineRecipe && machineRecipe.extraResultChance > 0) {
            if (this.level.getRandom().nextFloat() < machineRecipe.extraResultChance) {
                recipeOutput.setCount(recipeOutput.getCount() + 1);
            }
        }

        var outputStack = this.stacks.get(OUTPUT);
        if (outputStack.isEmpty()) {
            this.stacks.set(OUTPUT, recipeOutput);
        } else {
            outputStack.grow(recipeOutput.getCount());
        }
    }

    @Override
    public int[] getSlotsForFace(Direction direction) {
        if (this.configurationCache != null) {
            var access = this.configurationCache[direction.get3DDataValue()];
            return switch (access) {
                case NONE -> new int[0];
                case INPUT -> new int[]{INPUT};
                case OUTPUT -> new int[]{OUTPUT};
                case OTHER -> new int[]{BATTERY};
                case INPUT_OUTPUT -> new int[]{INPUT, OUTPUT};
                case ALL -> new int[]{INPUT, BATTERY, OUTPUT};
            };
        }
        return switch (direction) {
            case UP -> new int[]{INPUT};
            case DOWN -> new int[]{OUTPUT, BATTERY};
            default -> new int[]{BATTERY};
        };
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, ItemStack stack, @Nullable Direction direction) {
        if (this.configurationCache != null && direction != null) {
            var access = this.configurationCache[direction.get3DDataValue()];
            return switch (access) {
                case NONE, OUTPUT -> false;
                case INPUT, INPUT_OUTPUT -> slot == INPUT;
                case OTHER -> slot == BATTERY && EnergyComponents.chargesBlocks(stack);
                case ALL -> slot == INPUT || slot == BATTERY && EnergyComponents.chargesBlocks(stack);
            };
        }
        return switch (direction) {
            case null -> slot != OUTPUT;
            case UP -> slot == INPUT;
            case DOWN -> false;
            default -> slot == BATTERY && EnergyComponents.chargesBlocks(stack);
        };
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction direction) {
        if (this.configurationCache != null) {
            var access = this.configurationCache[direction.get3DDataValue()];
            return switch (access) {
                case NONE -> false;
                case INPUT -> slot == INPUT;
                case OUTPUT, INPUT_OUTPUT -> slot == OUTPUT;
                case OTHER ->
                        slot == BATTERY && (!EnergyComponents.chargesBlocks(stack) || EnergyComponents.getEnergy(stack) == 0);
                case ALL -> true;
            };
        }
        if (slot == BATTERY) {
            return !EnergyComponents.chargesBlocks(stack) || EnergyComponents.getEnergy(stack) == 0;
        }
        return true;
    }
}
