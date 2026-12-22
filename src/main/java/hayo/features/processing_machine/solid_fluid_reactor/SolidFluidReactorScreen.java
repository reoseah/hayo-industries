package hayo.features.processing_machine.solid_fluid_reactor;

import hayo.Hayo;
import hayo.energy.client.HayoEnergySprites;
import hayo.features.fluid_stack.HayoFluidRendering;
import hayo.features.processing_machine.SlotConfigurationPanel;
import hayo.features.processing_machine.UpgradeTooltips;
import hayo.shared.HayoSprites;
import hayo.shared.IntRange;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

import java.util.ArrayList;
import java.util.Optional;

import static hayo.Hayo.ItemTags.SOLID_FLUID_REACTOR_UPGRADES;
import static hayo.features.processing_machine.solid_fluid_reactor.SolidFluidReactorBlockEntity.*;
import static hayo.shared.HayoSprites.REACTING_ARROW;
import static hayo.shared.HayoSprites.REACTING_ARROW_OVERLAY;

public class SolidFluidReactorScreen extends AbstractContainerScreen<SolidFluidReactorMenu> {
    public static final Identifier BACKGROUND = Hayo.id("textures/gui/container/solid_fluid_reactor.png");

    protected SlotConfigurationPanel slotAccess;

    public SolidFluidReactorScreen(SolidFluidReactorMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 230, 166);

        this.slotAccess = new SlotConfigurationPanel(this, new IntRange(SolidFluidReactorBlockEntity.UPGRADE_1, SolidFluidReactorBlockEntity.UPGRADE_1 + SolidFluidReactorBlockEntity.UPGRADES), 1);
    }

    @Override
    public void init() {
        super.init();

        this.titleLabelX = (this.imageWidth - this.font.width(this.title)) / 2;
        this.titleLabelY = 5;
        this.inventoryLabelX = 35;
        this.inventoryLabelY = this.imageHeight - 93;

        this.slotAccess.init(this.leftPos + this.imageWidth, this.topPos + 5);
        this.addRenderableWidget(this.slotAccess);
    }

    @Override
    public void containerTick() {
        super.containerTick();
        this.slotAccess.tick();
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics) {
        super.extractBackground(graphics);

        graphics.blit(GuiPipeline.TEXTURED, BACKGROUND, this.leftPos, this.topPos, 0.0F, 0.0F, this.imageWidth, this.imageHeight, 256, 256);

        HayoEnergySprites.blitZap(graphics, this.leftPos + 63, this.topPos + 36, this.menu.data.energy(), this.menu.data.capacity());

        HayoFluidRendering.extractFluidTank(graphics, this.menu.reactorData.inputFluid(), FLUID_CAPACITY, this.leftPos + 34, this.topPos + 15);
        HayoSprites.blitDrainingArrow(graphics, this.leftPos + 13, this.topPos + 36, this.menu.reactorData.inputDrainingProgress(), this.menu.reactorData.inputDrainingMaxProgress());

        HayoFluidRendering.extractFluidTank(graphics, this.menu.reactorData.resultFluid(), FLUID_CAPACITY, this.leftPos + 142, this.topPos + 15);
        HayoSprites.blitFillingArrow(graphics, this.leftPos + 164, this.topPos + 36, this.menu.reactorData.resultFillingProgress(), this.menu.reactorData.resultFillingMaxProgress());

        HayoSprites.blitRecipeArrow(graphics, this.leftPos + 85, this.topPos + 34, REACTING_ARROW, REACTING_ARROW_OVERLAY, this.menu.data.recipeProgress(), this.menu.data.recipeCost());

        int mouseX = graphics.mouseX();
        int mouseY = graphics.mouseY();
        if (this.isHovering(88, 53, 16, 16, mouseX, mouseY)) {
            graphics.blitSprite(GuiPipeline.TEXTURED, HayoSprites.SWAP_OVERLAY, this.leftPos + 88, this.topPos + 53, 16, 16);
        } else {
            graphics.blitSprite(GuiPipeline.TEXTURED, HayoSprites.SWAP, this.leftPos + 88, this.topPos + 53, 16, 16);
        }

        if (this.isHovering(34, 15, 18, 56, mouseX, mouseY)) {
            graphics.setTooltipForNextFrame(this.font, HayoFluidRendering.createTooltip(this.menu.reactorData.inputFluid(), FLUID_CAPACITY), Optional.empty(), mouseX, mouseY);
        } else if (this.isHovering(142, 15, 18, 56, mouseX, mouseY)) {
            graphics.setTooltipForNextFrame(this.font, HayoFluidRendering.createTooltip(this.menu.reactorData.resultFluid(), FLUID_CAPACITY), Optional.empty(), mouseX, mouseY);
        } else if (this.isHovering(63, 36, 14, 14, mouseX, mouseY)) {
            graphics.setTooltipForNextFrame(this.font, UpgradeTooltips.createUpgradableMachineStats(this.menu.data, 600, REACTING_ENERGY_RATE), Optional.empty(), mouseX, mouseY);
        } else if (this.isHovering(88, 53, 16, 16, mouseX, mouseY)) {
            graphics.setTooltipForNextFrame(this.font, Component.translatable("hayo.gui.swap_tanks"), mouseX, mouseY);
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (this.isHovering(88, 53, 16, 16, event.x(), event.y())) {
            Minecraft.getInstance().gameMode.handleInventoryButtonClick(this.menu.containerId, 0);
        }

        return super.mouseClicked(event, doubleClick);
    }

    @Override
    protected void updateSlotWidgets() {
        var widgets = new ArrayList<SlotWidget>();

        for (var slot : this.menu.slots) {
            widgets.add(new SlotWidget(slot, this.minecraft, this.imageWidth, this.leftPos, this.topPos, (_, stack) -> {
                var lines = getTooltipFromItem(this.minecraft, stack);
                if (stack.is(Hayo.ItemTags.UPGRADES)) {
                    UpgradeTooltips.addUpgradeContext(stack, lines, this.menu, SOLID_FLUID_REACTOR_UPGRADES, UPGRADE_1, UPGRADE_1 + UPGRADES);
                }
                return Tooltip.createForItem(lines, stack);
            }));
        }

        this.setSlotWidgets(widgets);
    }
}
