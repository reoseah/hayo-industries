package hayo.features.processing_machine.solid_fluid_reactor;

import hayo.Hayo;
import hayo.common.menu.HayoContainerMenu;
import hayo.common.menu.ResultSlot;
import hayo.energy.item.EnergyComponents;
import hayo.features.fluid_stack.ItemFluidRecipeInput;
import hayo.features.processing_machine.Side;
import hayo.features.processing_machine.SlotAccessState;
import hayo.features.processing_machine.UpgradableMachineData;
import hayo.features.processing_machine.UpgradeSlot;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.SingleRecipeInput;

public class SolidFluidReactorMenu extends HayoContainerMenu {
    public final UpgradableMachineData data;
    public final SolidFluidReactorContainerData reactorData;

    public SolidFluidReactorMenu(int containerId, Inventory inventory) {
        this(containerId, new SimpleContainer(SolidFluidReactorBlockEntity.SLOTS), new SolidFluidReactorContainerData.Clientside(), inventory, new UpgradableMachineData.Clientside());
    }

    public SolidFluidReactorMenu(int containerId, SolidFluidReactorBlockEntity entity, Inventory inventory) {
        this(containerId, entity, new SolidFluidReactorContainerData.Serverside(entity), inventory, new UpgradableMachineData.Serverside(entity));
    }

    public SolidFluidReactorMenu(int containerId, Container container, SolidFluidReactorContainerData reactorData, Inventory inventory, UpgradableMachineData data) {
        super(Hayo.MenuTypes.SOLID_FLUID_REACTOR, containerId, container);

        this.addDataSlots(this.data = data);
        this.addDataSlots(this.reactorData = reactorData);

        this.addSlot(new Slot(container, 0, 62, 17));
        this.addSlot(new Slot(container, 1, 8, 17));
        this.addSlot(new Slot(container, 2, 170, 17));
        this.addSlot(new Slot(container, 3, 62, 53));
        this.addSlot(new ResultSlot(container, 4, 116, 17));
        this.addSlot(new ResultSlot(container, 5, 116, 35));
        this.addSlot(new ResultSlot(container, 6, 116, 53));
        this.addSlot(new ResultSlot(container, 7, 8, 53));
        this.addSlot(new ResultSlot(container, 8, 170, 53));
        for (int i = 0; i < 4; i++) {
            this.addSlot(new UpgradeSlot(container, 9 + i, 206, 8 + 18 * i, Hayo.ItemTags.SOLID_FLUID_REACTOR_UPGRADES, 9, 4));
        }

        this.addStandardInventorySlots(inventory, 35, 84);
    }

    @Override
    protected boolean handleQuickMoveFromInventory(ItemStack stack, Player player, int index) {
        if (stack.is(Hayo.ItemTags.SOLID_FLUID_REACTOR_UPGRADES)) {
            return this.moveItemStackTo(stack, SolidFluidReactorBlockEntity.UPGRADE_1, SolidFluidReactorBlockEntity.UPGRADE_1 + SolidFluidReactorBlockEntity.UPGRADES, false);
        }

        if (EnergyComponents.chargesBlocks(stack)) {
            return this.moveItemStackTo(stack, SolidFluidReactorBlockEntity.BATTERY, SolidFluidReactorBlockEntity.BATTERY + 1, false);
        }

        if (player.level().recipeAccess().getSynchronizedRecipes().getFirstMatch(Hayo.RecipeTypes.SOLID_FLUID_REACTING, new ItemFluidRecipeInput(stack, this.reactorData.inputFluid()), player.level()).isPresent()) {
            return this.moveItemStackTo(stack, SolidFluidReactorBlockEntity.INPUT, SolidFluidReactorBlockEntity.INPUT + 1, false);
        }
        if (player.level().recipeAccess().getSynchronizedRecipes().getFirstMatch(Hayo.RecipeTypes.FLUID_DRAINING, new SingleRecipeInput(stack), player.level()).isPresent()) {
            return this.moveItemStackTo(stack, SolidFluidReactorBlockEntity.INPUT_TANK_INPUT, SolidFluidReactorBlockEntity.INPUT_TANK_INPUT + 1, false);
        }
        if (player.level().recipeAccess().getSynchronizedRecipes().getFirstMatch(Hayo.RecipeTypes.FLUID_FILLING, new ItemFluidRecipeInput(stack, this.reactorData.resultFluid()), player.level()).isPresent()) {
            return this.moveItemStackTo(stack, SolidFluidReactorBlockEntity.OUTPUT_TANK_INPUT, SolidFluidReactorBlockEntity.OUTPUT_TANK_INPUT + 1, false);
        }

        return false;
    }

    @Override
    public boolean clickMenuButton(Player player, int buttonId) {
        if (buttonId >= 0 && buttonId < 12) {
            var side = Side.values()[buttonId % 6];
            boolean previous = buttonId >= 6;

            for (int slot = SolidFluidReactorBlockEntity.UPGRADE_1; slot < SolidFluidReactorBlockEntity.UPGRADE_1 + SolidFluidReactorBlockEntity.UPGRADES; slot++) {
                var stack = this.container.getItem(slot);

                if (stack.is(Hayo.Items.CONFIGURATION_UPGRADE)) {
                    var state = stack.getOrDefault(Hayo.Components.SLOT_ACCESS, SlotAccessState.DEFAULT);

                    var newStack = stack.copy();
                    newStack.set(Hayo.Components.SLOT_ACCESS, state.with(side, previous ? state.get(side).previous() : state.get(side).next()));
                    this.getSlot(slot).set(newStack);
                    this.broadcastChanges();

                    return true;
                }
            }
        }

        return super.clickMenuButton(player, buttonId);
    }
}
