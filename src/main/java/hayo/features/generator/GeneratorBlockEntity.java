package hayo.features.generator;

import hayo.Hayo;
import hayo.features.config.HayoConfig;
import hayo.shared.block.HorizontalDirectionalElectricalBlock;
import hayo.shared.blockentity.SimpleContainerBlockEntity;
import hayo.energy.block.EnergyGrid;
import lombok.Getter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CookingFuel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.loot.providers.number.ints.ResolvableInt;
import org.jspecify.annotations.Nullable;

public class GeneratorBlockEntity extends SimpleContainerBlockEntity implements WorldlyContainer {
    public static final int CAPACITY = 10000;
    public static final int TRANSFER_LIMIT = 32;

    @Getter
    protected int storedEnergy;
    @Getter
    protected int fuelEnergyLeft;
    @Getter
    protected int fuelEnergyTotal;
    @Getter
    protected float averageOutput;

    public GeneratorBlockEntity(BlockPos pos, BlockState state) {
        super(Hayo.BlockEntityTypes.GENERATOR, pos, state, NonNullList.withSize(1, ItemStack.EMPTY));
    }

    public static void tickServer(Level level, BlockPos pos, BlockState state, GeneratorBlockEntity entity) {
        boolean wasBurning = entity.fuelEnergyLeft > 0;

        if (!wasBurning && entity.canConsumeFuel() && entity.storedEnergy < CAPACITY) {
            entity.tryConsumeFuel();
        }

        if (entity.fuelEnergyLeft > 0) {
            var generation = Math.max(1, Math.min(Math.min(entity.fuelEnergyLeft, HayoConfig.instance().generation().generatorOutput()), CAPACITY - entity.storedEnergy));
            entity.fuelEnergyLeft -= generation;
            entity.storedEnergy += generation;
            if (entity.storedEnergy > CAPACITY) {
                entity.storedEnergy = CAPACITY;
            }
            entity.setChanged();
        }

        int transferred = 0;
        if (entity.storedEnergy > 0) {
            int sendable = Math.min(entity.storedEnergy, TRANSFER_LIMIT);
            transferred = EnergyGrid.trySendToAllSides(sendable, (ServerLevel) level, pos);
            if (transferred > 0) {
                entity.storedEnergy -= transferred;
                entity.setChanged();
            }
        }
        entity.averageOutput = Mth.lerp(0.05F, entity.averageOutput, transferred);

        boolean isBurning = entity.fuelEnergyLeft > 0;
        if (isBurning != wasBurning) {
            level.setBlockAndUpdate(pos, state.setValue(HorizontalDirectionalElectricalBlock.LIT, isBurning));
        }
    }

    @Override
    public Component getDefaultName() {
        return Component.translatable("block.hayo.generator");
    }

    @Override
    public @Nullable AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new GeneratorMenu(containerId, this, playerInventory);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("stored_energy", this.storedEnergy);
        output.putInt("fuel_energy_left", this.fuelEnergyLeft);
        output.putInt("fuel_energy_total", this.fuelEnergyTotal);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.storedEnergy = input.getIntOr("stored_energy", 0);
        this.fuelEnergyLeft = input.getIntOr("fuel_energy_left", 0);
        this.fuelEnergyTotal = input.getIntOr("fuel_energy_total", 0);
    }

    protected boolean canConsumeFuel() {
        var fuel = this.getItem(0);
        return !fuel.is(Hayo.ItemTags.DISABLED_GENERATOR_FUELS) && fuel.has(DataComponents.COOKING_FUEL);
    }

    protected void tryConsumeFuel() {
        if (!(this.level instanceof ServerLevel serverLevel)) {
            return;
        }
        var fuel = this.getItem(0);
        if (fuel.is(Hayo.ItemTags.DISABLED_GENERATOR_FUELS)) {
            return;
        }
        int burnTime = ResolvableInt.getFromItem(fuel, DataComponents.COOKING_FUEL, CookingFuel::burnTime, this.getLootContext(serverLevel), 0);
        if (burnTime <= 0) {
            return;
        }

        var fuelRemainder = fuel.getCraftingRemainder();
        fuel.shrink(1);
        // TODO: if fuel with a remainder happens to be stackable, drop it into the world or something?
        if (fuel.isEmpty() && fuelRemainder != null) {
            this.setItem(0, fuelRemainder.create());
        }

        this.fuelEnergyTotal = this.fuelEnergyLeft = burnTime * HayoConfig.instance().generation().generatorFuelRate();
        this.setChanged();
    }

    @Override
    public int[] getSlotsForFace(Direction direction) {
        return new int[]{0};
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, ItemStack stack, @Nullable Direction direction) {
        return stack.has(DataComponents.COOKING_FUEL) && !stack.is(Hayo.ItemTags.DISABLED_GENERATOR_FUELS);
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction direction) {
        return !stack.has(DataComponents.COOKING_FUEL) || stack.is(Hayo.ItemTags.DISABLED_GENERATOR_FUELS);
    }
}
