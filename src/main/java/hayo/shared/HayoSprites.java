package hayo.shared;

import hayo.Hayo;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

public class HayoSprites {
    public static final Identifier BACKGROUND = Hayo.id("background");
    public static final Identifier RECIPE_VIEW_BACKGROUND = Hayo.id("recipe_view_background");

    public static void blitBackground(GuiGraphicsExtractor graphics, int x, int y, int width, int height) {
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, BACKGROUND, x, y, width, height);
    }

    public static void blitRecipeViewBackground(GuiGraphicsExtractor graphics, int x, int y, int width, int height) {
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, RECIPE_VIEW_BACKGROUND, x, y, width, height);
    }

    public static final Identifier FUEL = Hayo.id("fuel");
    public static final Identifier FUEL_OVERLAY = Hayo.id("fuel_overlay");

    public static void blitFuel(GuiGraphicsExtractor graphics, int x, int y, int fuelLeft, int fuelTotal) {
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, FUEL, x, y, 14, 14);

        if (fuelLeft > 0 && fuelTotal > 0) {
            var level = Math.clamp(1 + (14 - 1) * fuelLeft / fuelTotal, 1, 14);
            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, FUEL_OVERLAY, 14, 14, 0, 14 - level, x, y + 14 - level, 14, level);
        }
    }

    public static final Identifier SLOT = Hayo.id("slot/default");

    public static void blitSlot(GuiGraphicsExtractor graphics, int x, int y) {
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, SLOT, x, y, 18, 18);
    }

    public static void blitSlots(GuiGraphicsExtractor graphics, int x, int y, int columns, int rows) {
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, SLOT, x, y, 18 * columns, 18 * rows);
    }

    public static void blitStandardPlayerSlots(GuiGraphicsExtractor graphics, int left, int top) {
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, SLOT, left, top, 18 * 9, 18 * 3);
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, SLOT, left, top + 18 * 3 + 4, 18 * 9, 18);
    }

    public static final Identifier OUTPUT_SLOT = Hayo.id("slot/output");

    public static void blitOutputSlot(GuiGraphicsExtractor graphics, int x, int y) {
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, OUTPUT_SLOT, x, y, 24, 24);
    }

    public static final Identifier UPGRADE_SLOT = Hayo.id("slot/upgrade");

    public static void blitUpgradeSlots(GuiGraphicsExtractor graphics, int left, int top, int count) {
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, UPGRADE_SLOT, left, top, 18, 18 * count);
    }

    public static final Identifier SLOT_CONNECTION_9_WIDE = Hayo.id("slot_connection_9_wide");

    public static void blitSlotConnection9Wide(GuiGraphicsExtractor graphics, int x, int y) {
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, SLOT_CONNECTION_9_WIDE, x, y, 11, 2);
    }

    public static final Identifier DEFAULT_ARROW = Hayo.id("recipe_arrow/default");
    public static final Identifier DEFAULT_ARROW_OVERLAY = Hayo.id("recipe_arrow/default_overlay");
    public static final Identifier MACERATING_ARROW = Hayo.id("recipe_arrow/macerating");
    public static final Identifier MACERATING_ARROW_OVERLAY = Hayo.id("recipe_arrow/macerating_overlay");
    public static final Identifier COMPRESSING_ARROW = Hayo.id("recipe_arrow/compressing");
    public static final Identifier COMPRESSING_ARROW_OVERLAY = Hayo.id("recipe_arrow/compressing_overlay");
    public static final Identifier EXTRACTING_ARROW = Hayo.id("recipe_arrow/extracting");
    public static final Identifier EXTRACTING_ARROW_OVERLAY = Hayo.id("recipe_arrow/extracting_overlay");
    public static final Identifier REACTING_ARROW = Hayo.id("recipe_arrow/reacting");
    public static final Identifier REACTING_ARROW_OVERLAY = Hayo.id("recipe_arrow/reacting_overlay");

    public static void blitRecipeArrow(GuiGraphicsExtractor graphics, int x, int y, Identifier arrow, Identifier arrowOverlay, int progress, int maxProgress) {
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, arrow, x, y, 24, 16);

        if (progress > 0 && maxProgress > 0) {
            int length = Mth.clamp(1 + 24 * progress / maxProgress, 0, 24);
            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, arrowOverlay, 24, 16, 0, 0, x, y, length, 16);
        }
    }

    public static void blitAnimatedRecipeArrow(GuiGraphicsExtractor graphics, int x, int y, Identifier arrow, Identifier arrowOverlay, long durationMillis) {
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, arrow, x, y, 24, 16);

        int length = (int) Math.floorDiv(System.currentTimeMillis() % durationMillis * (24 + 1), durationMillis);
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, arrowOverlay, 24, 16, 0, 0, x, y, length, 16);
    }

    public static final Identifier SMALL_ARROW_RIGHT = Hayo.id("small_arrow_right");
    public static final Identifier SMALL_ARROW_LEFT = Hayo.id("small_arrow_left");

    public static void blitSmallArrowRight(GuiGraphicsExtractor graphics, int x, int y) {
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, SMALL_ARROW_RIGHT, x, y, 9, 18);
    }

    public static void blitSmallArrowLeft(GuiGraphicsExtractor graphics, int x, int y) {
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, SMALL_ARROW_LEFT, x, y, 9, 18);
    }

    public static final Identifier FLUID_TANK = Hayo.id("fluid_tank");
    public static final Identifier FLUID_TANK_OVERLAY = Hayo.id("fluid_tank_overlay");

    public static void blitFluidTank(GuiGraphicsExtractor graphics, int x, int y) {
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, FLUID_TANK, x, y, 18, 56);
    }

    public static void blitFluidTankOverlay(GuiGraphicsExtractor graphics, int x, int y) {
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, FLUID_TANK_OVERLAY, x, y, 18, 56);
    }

    public static final Identifier DRAINING_ARROW = Hayo.id("draining_arrow");
    public static final Identifier DRAINING_ARROW_OVERLAY = Hayo.id("draining_arrow_overlay");
    public static final Identifier FILLING_ARROW = Hayo.id("filling_arrow");
    public static final Identifier FILLING_ARROW_OVERLAY = Hayo.id("filling_arrow_overlay");

    public static void blitDrainingArrow(GuiGraphicsExtractor graphics, int x, int y, int progress, int maxProgress) {
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, DRAINING_ARROW, x, y, 18, 14);

        if (progress > 0 && maxProgress > 0) {
            int length = Mth.clamp(1 + 18 * progress / maxProgress, 0, 18);
            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, DRAINING_ARROW_OVERLAY, 18, 14, 0, 0, x, y, length, 14);
        }
    }

    public static void blitFillingArrow(GuiGraphicsExtractor graphics, int x, int y, int progress, int maxProgress) {
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, FILLING_ARROW, x, y, 18, 14);

        if (progress > 0 && maxProgress > 0) {
            int length = Mth.clamp(1 + 18 * progress / maxProgress, 0, 18);
            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, FILLING_ARROW_OVERLAY, 18, 14, 0, 0, x, y, length, 14);
        }
    }

    public static final Identifier SWAP = Hayo.id("swap");
    public static final Identifier SWAP_OVERLAY = Hayo.id("swap_overlay");

    public static final Identifier PANEL_RIGHT_BACKGROUND = Hayo.id("panel_right_background");
    public static final Identifier PANEL_INSET = Hayo.id("panel_inset");
    public static final Identifier SLOT_ACCESS_INPUT = Hayo.id("slot_access/input");
    public static final Identifier SLOT_ACCESS_OUTPUT = Hayo.id("slot_access/output");
    public static final Identifier SLOT_ACCESS_OTHER = Hayo.id("slot_access/other");
    public static final Identifier SLOT_ACCESS_INPUT_OUTPUT = Hayo.id("slot_access/input_output");
    public static final Identifier SLOT_ACCESS_ALL = Hayo.id("slot_access/all");

    public static final Identifier RECIPE_TOOLTIP_BORDER = Hayo.id("recipe_tooltip/border");
    public static final Identifier RECIPE_TOOLTIP_SLOT = Hayo.id("recipe_tooltip/slot");
    public static final Identifier RECIPE_TOOLTIP_LARGE_SLOT = Hayo.id("recipe_tooltip/slot");
    public static final Identifier RECIPE_TOOLTIP_DEFAULT_ARROW = Hayo.id("recipe_tooltip/default_arrow");
    public static final Identifier RECIPE_TOOLTIP_REACTING_ARROW = Hayo.id("recipe_tooltip/reacting_arrow");
    public static final Identifier RECIPE_TOOLTIP_FUEL = Hayo.id("recipe_tooltip/fuel");
}
