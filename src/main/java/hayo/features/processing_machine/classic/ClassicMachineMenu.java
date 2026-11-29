package hayo.features.processing_machine.classic;

import hayo.Hayo;
import hayo.common.menu.HayoContainerMenu;
import hayo.common.menu.ResultSlot;
import hayo.energy.item.EnergyComponents;
import hayo.features.processing_machine.Side;
import hayo.features.processing_machine.SlotAccessState;
import hayo.features.processing_machine.UpgradableMachineData;
import hayo.features.processing_machine.UpgradeSlot;
import net.minecraft.tags.TagKey;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import org.jspecify.annotations.Nullable;

public abstract class ClassicMachineMenu extends HayoContainerMenu {
    public final UpgradableMachineData data;

    protected ClassicMachineMenu(@Nullable MenuType<?> menuType, int containerId, Container container, UpgradableMachineData data, Inventory inventory) {
        super(menuType, containerId, container);

        this.addDataSlots(this.data = data);

        this.addSlot(new Slot(container, 0, 47, 18));
        this.addSlot(new Slot(container, 1, 47, 54));
        this.addSlot(new ResultSlot(container, 2, 107, 36));
        this.addSlot(new UpgradeSlot(container, 3, 152, 8, this.getUpgradeTag(), 3, 4));
        this.addSlot(new UpgradeSlot(container, 4, 152, 26, this.getUpgradeTag(), 3, 4));
        this.addSlot(new UpgradeSlot(container, 5, 152, 44, this.getUpgradeTag(), 3, 4));
        this.addSlot(new UpgradeSlot(container, 6, 152, 62, this.getUpgradeTag(), 3, 4));
        this.addStandardInventorySlots(inventory, 8, 84);
    }

    protected abstract TagKey<Item> getUpgradeTag();

    protected abstract RecipeType<? extends Recipe<SingleRecipeInput>> getRecipeType();

    @Override
    protected boolean handleQuickMoveFromInventory(ItemStack stack, Player player, int index) {
        if (stack.is(this.getUpgradeTag())) {
            return this.moveItemStackTo(stack, 3, 7, false);
        }
        if (player.level()
                .recipeAccess()
                .getSynchronizedRecipes()
                .getFirstMatch(this.getRecipeType(), new SingleRecipeInput(stack), player.level())
                .isPresent()) {
            return this.moveItemStackTo(stack, 0, 1, false);
        }
        if (EnergyComponents.chargesBlocks(stack)) {
            return this.moveItemStackTo(stack, 1, 2, false);
        }
        return false;
    }

    @Override
    public boolean clickMenuButton(Player player, int buttonId) {
        if (buttonId >= 0 && buttonId < 12) {
            var side = Side.values()[buttonId % 6];
            boolean previous = buttonId >= 6;

            for (int slot = 3; slot < 7; slot++) {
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
