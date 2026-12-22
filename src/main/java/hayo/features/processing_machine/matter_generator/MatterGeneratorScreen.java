package hayo.features.processing_machine.matter_generator;

import com.google.common.collect.Lists;
import hayo.Hayo;
import hayo.energy.EnergyTexts;
import hayo.energy.client.HayoEnergySprites;
import hayo.features.processing_machine.UpgradeTooltips;
import hayo.shared.HayoSprites;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MatterGeneratorScreen extends AbstractContainerScreen<MatterGeneratorMenu> {
    public static final int RECIPE_COLUMNS = 8;
    public static final int RECIPE_ROWS = 2;
    public static final Identifier RECIPE_BACKGROUND = Hayo.id("recipe_button/background");
    public static final Identifier RECIPE = Hayo.id("recipe_button/default");
    public static final Identifier RECIPE_SELECTED = Hayo.id("recipe_button/selected");
    public static final Identifier RECIPE_HIGHLIGHTED = Hayo.id("recipe_button/highlighted");
    public static final Identifier RECIPE_DISABLED = Hayo.id("recipe_button/disabled");
    public static final Identifier SCROLLER_BACKGROUND = Hayo.id("scroller/background");
    public static final Identifier SCROLLER = Hayo.id("scroller/default");
    public static final Identifier SCROLLER_DISABLED = Hayo.id("scroller/disabled");

    private int startIndex = 0;
    private float scrollOffset = 0;
    private boolean scrolling = false;

    public MatterGeneratorScreen(MatterGeneratorMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 176, 192);
    }

    private boolean isScrollBarActive() {
        return this.menu.recipes.size() > RECIPE_COLUMNS * RECIPE_ROWS;
    }

    protected int getOffscreenRows() {
        return (this.menu.recipes.size() + RECIPE_COLUMNS - 1) / RECIPE_COLUMNS - RECIPE_ROWS;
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

        HayoSprites.blitSlot(graphics, this.leftPos + 55, this.topPos + 33);
        HayoSprites.blitOutputSlot(graphics, this.leftPos + 112, this.topPos + 22);
        HayoSprites.blitUpgradeSlots(graphics, this.leftPos + 7, this.topPos + 15, 2);
        HayoSprites.blitStandardPlayerSlots(graphics, this.leftPos + 7, this.topPos + 109);

        HayoEnergySprites.blitZap(graphics, this.leftPos + 57, this.topPos + 17, this.menu.machineData.energy(), this.menu.machineData.capacity());
        HayoSprites.blitRecipeArrow(graphics, this.leftPos + 80, this.topPos + 25, HayoSprites.DEFAULT_ARROW, HayoSprites.DEFAULT_ARROW_OVERLAY, this.menu.machineData.recipeProgress(), this.menu.machineData.recipeCost());

        this.extractRecipeButtons(graphics, graphics.mouseX(), graphics.mouseY());
        this.extractScrollbar(graphics, graphics.mouseX(), graphics.mouseY());
    }

    protected void extractRecipeButtons(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        graphics.blitSprite(GuiPipeline.TEXTURED, RECIPE_BACKGROUND, this.leftPos + 8, this.topPos + 58, 2 + 18 * RECIPE_COLUMNS, 2 + 18 * RECIPE_ROWS);

        var input = this.menu.createInput();
        for (int i = this.startIndex; i < this.startIndex + 16 && i < this.menu.recipes.size(); i++) {
            int pos = i - this.startIndex;

            int x = this.leftPos + 9 + (pos % RECIPE_COLUMNS) * 18;
            int y = this.topPos + 59 + (pos / RECIPE_COLUMNS) * 18;

            var sprite = RECIPE;
            if (!this.menu.recipes.get(i).value().matches(input, this.minecraft.level)) {
                sprite = RECIPE_DISABLED;
            } else if (i == this.menu.getSelectedRecipe()) {
                sprite = RECIPE_SELECTED;
            } else if (mouseX >= x && mouseY >= y && mouseX < x + 18 && mouseY < y + 18) {
                sprite = RECIPE_HIGHLIGHTED;
            }
            graphics.blitSprite(GuiPipeline.TEXTURED, sprite, x, y, 18, 18);

            var item = this.menu.recipes.get(i).value().result().create();
            graphics.fakeItem(item, x + 1, y + 1);
        }
    }

    protected void extractScrollbar(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        graphics.blitSprite(GuiPipeline.TEXTURED, SCROLLER_BACKGROUND, this.leftPos + 155, this.topPos + 58, 14, 38);
        if (this.menu.recipes.size() > RECIPE_ROWS * RECIPE_COLUMNS) {
            int scrollerY = 59 + (int) (this.scrollOffset * (36 - 15));
            graphics.blitSprite(GuiPipeline.TEXTURED, SCROLLER, this.leftPos + 156, this.topPos + scrollerY, 12, 15);
        } else {
            graphics.blitSprite(GuiPipeline.TEXTURED, SCROLLER_DISABLED, this.leftPos + 156, this.topPos + 59, 12, 15);
        }

        if (this.isHovering(57, 17, 14, 14, mouseX, mouseY)) {
            graphics.setTooltipForNextFrame(this.font, List.of(EnergyTexts.amountAndCapacity(this.menu.machineData.energy(), this.menu.machineData.capacity())), Optional.empty(), mouseX, mouseY);
            return;
        }
        if (this.isHovering(80, 25, 24, 16, mouseX, mouseY) && this.menu.machineData.recipeCost() > 0) {
            var tooltip = List.<Component>of(
                    EnergyTexts.amountWithCapacityAndPercentage(this.menu.machineData.recipeProgress(), this.menu.machineData.recipeCost()),
                    EnergyTexts.durationAtAmountPerTick(this.menu.machineData.recipeDuration(), MatterGeneratorBlockEntity.ENERGY_USE_RATE).withStyle(ChatFormatting.GRAY)
            );
            graphics.setTooltipForNextFrame(this.font, tooltip, Optional.empty(), mouseX, mouseY);
            return;
        }

        if (this.isHovering(9, 59, 18 * RECIPE_COLUMNS, 18 * RECIPE_ROWS, mouseX, mouseY)) {
            int column = (mouseX - this.leftPos - 9) / 18;
            int row = (mouseY - this.topPos - 59) / 18;
            int idx = this.startIndex + RECIPE_COLUMNS * row + column;

            if (idx >= 0 && idx < this.menu.recipes.size()) {
                var recipe = this.menu.recipes.get(idx).value();
                var tooltip = Lists.<Component>newArrayList(
                        recipe.result().create().getStyledHoverName(),
                        EnergyTexts.amount(recipe.energyCost()).withStyle(ChatFormatting.GRAY)
                );

                var upgrade = recipe.requiredUpgrade().value();
                if (upgrade != Items.AIR) {
                    tooltip.add(Component.empty());

                    boolean matches = recipe.matches(this.menu.createInput(), this.minecraft.level);
                    tooltip.add(Component.translatable("hayo.gui.upgrade_required_name", upgrade.getName(upgrade.getDefaultInstance())).withStyle(matches ? ChatFormatting.GREEN : ChatFormatting.RED));
                }

                graphics.setTooltipForNextFrame(this.font, tooltip, Optional.empty(), mouseX, mouseY);
            }
        }
    }


    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (this.isHovering(9, 59, 18 * RECIPE_COLUMNS, 18 * RECIPE_ROWS, event.x(), event.y())) {
            int column = Mth.floor(event.x() - this.leftPos - 9) / 18;
            int row = Mth.floor(event.y() - this.topPos - 59) / 18;
            int idx = this.startIndex + RECIPE_COLUMNS * row + column;

            if (idx >= 0 && idx < this.menu.recipes.size()) {
                this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, idx);
                return true;
            }
        }

        if (this.isScrollBarActive()) {
            if (event.x() >= this.leftPos + 156 && event.x() < this.leftPos + 156 + 12
                    && event.y() >= this.topPos + 59 && event.y() < this.topPos + 59 + 36) {
                this.scrolling = true;
            }
        }

        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        if (this.scrolling && this.isScrollBarActive()) {
            int yscr = this.topPos + 59;
            int yscr2 = yscr + 36;
            this.scrollOffset = ((float) event.y() - yscr - 7.5F) / (yscr2 - yscr - 15.0F);
            this.scrollOffset = Math.clamp(this.scrollOffset, 0.0F, 1.0F);
            this.startIndex = (int) (this.scrollOffset * this.getOffscreenRows() + 0.5) * RECIPE_COLUMNS;
            return true;
        } else {
            return super.mouseDragged(event, dx, dy);
        }
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        this.scrolling = false;
        return super.mouseReleased(event);
    }

    @Override
    public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
        if (super.mouseScrolled(x, y, scrollX, scrollY)) {
            return true;
        }
        if (this.isScrollBarActive()) {
            int offscreenRows = this.getOffscreenRows();
            float scrolledDelta = (float) scrollY / offscreenRows;
            this.scrollOffset = Math.clamp(this.scrollOffset - scrolledDelta, 0.0F, 1.0F);
            this.startIndex = (int) (this.scrollOffset * offscreenRows + 0.5) * RECIPE_COLUMNS;
        }

        return true;
    }

    @Override
    protected void updateSlotWidgets() {
        var widgets = new ArrayList<SlotWidget>();

        for (var slot : this.menu.slots) {
            widgets.add(new SlotWidget(slot, this.minecraft, this.imageWidth, this.leftPos, this.topPos, (_, stack) -> {
                var lines = getTooltipFromItem(this.minecraft, stack);
                if (stack.is(Hayo.ItemTags.UPGRADES)) {
                    UpgradeTooltips.addUpgradeContext(
                            stack,
                            lines,
                            this.menu, Hayo.ItemTags.MATTER_GENERATOR_UPGRADES,
                            MatterGeneratorBlockEntity.UPGRADE_1,
                            MatterGeneratorBlockEntity.UPGRADE_1 + MatterGeneratorBlockEntity.UPGRADES
                    );
                }
                return Tooltip.createForItem(lines, stack);
            }));
        }

        this.setSlotWidgets(widgets);
    }
}
