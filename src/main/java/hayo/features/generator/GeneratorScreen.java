package hayo.features.generator;

import hayo.Hayo;
import hayo.energy.EnergyTexts;
import hayo.energy.client.HayoEnergySprites;
import hayo.shared.HayoSprites;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class GeneratorScreen extends AbstractContainerScreen<GeneratorMenu> {
    public GeneratorScreen(GeneratorMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override
    public void init() {
        super.init();
        this.titleLabelX = (this.imageWidth - this.font.width(this.title)) / 2;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics) {
        super.extractBackground(graphics);

        HayoSprites.blitBackground(graphics, this.leftPos, this.topPos, this.imageWidth, this.imageHeight);
        HayoSprites.blitSmallArrowRight(graphics, this.leftPos + 79, this.topPos + 44);

        HayoSprites.blitSlot(graphics, this.leftPos + 61, this.topPos + 53);
        HayoSprites.blitStandardPlayerSlots(graphics, this.leftPos + 7, this.topPos + 83);

        HayoSprites.blitFuel(graphics, this.leftPos + 62, this.topPos + 37, this.menu.generatorData.fuelLeft(), this.menu.generatorData.fuelTotal());
        HayoEnergySprites.extractVerticalBar(graphics, this.leftPos + 88, this.topPos + 16, this.menu.generatorData.energy(), GeneratorBlockEntity.CAPACITY);

        if (this.isHovering(88, 16, 18, 56, graphics.mouseX(), graphics.mouseY())) {
            int energy = this.menu.generatorData.energy();
            int capacity = GeneratorBlockEntity.CAPACITY;
            float averageOutput = this.menu.generatorData.averageOutput();

            graphics.setTooltipForNextFrame(this.font, List.of(
                    EnergyTexts.amountAndPercentage(energy, capacity),
                    EnergyTexts.maxAmount(capacity).withStyle(ChatFormatting.GRAY),
                    EnergyTexts.averageOutput(averageOutput).withStyle(ChatFormatting.GRAY)
            ), Optional.empty(), graphics.mouseX(), graphics.mouseY());
        }
    }

    @Override
    protected void updateSlotWidgets() {
        var widgets = new ArrayList<SlotWidget>();

        for (var slot : this.menu.slots) {
            widgets.add(new SlotWidget(slot, this.minecraft, this.imageWidth, this.leftPos, this.topPos, (_, stack) -> {
                var lines = getTooltipFromItem(this.minecraft, stack);
                if (stack.has(DataComponents.COOKING_FUEL)) {
                    if (stack.is(Hayo.ItemTags.DISABLED_GENERATOR_FUELS)) {
                        lines.add(Component.empty());
                        lines.add(Component.translatable("hayo.gui.generator.disabled_fuel").withStyle(ChatFormatting.RED));
                    }
                }
                return Tooltip.createForItem(lines, stack);
            }));
        }

        this.setSlotWidgets(widgets);
    }
}
